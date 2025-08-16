import json
import time

import requests

from buzzer import Buzzer
from generic import OneSignalNotifier
from heart_rate import FakeHealthSensor
from lcd import OLEDDisplay
from temperature import TemperatureSensor

# API details
HOSTNAME = "projectmakerschn.in"
GET_FIELDS_URL = f"https://{HOSTNAME}/api/channel/get_fields.php"
WRITE_FIELDS_URL = f"https://{HOSTNAME}/api/channel/set_fields.php"
WRITE_CHANNEL_ID = "bc7f9aaf-4f08-4ffc-8942-e3a8f9622f9a"
READ_CHANNEL_ID = "0633052d-3245-4175-a150-a356b0e1d8bf"

# OneSignal details
ONESIGNAL_APP_ID = "8ee49036-7ddd-49f5-93e7-f78a6f9c33c2"
ONESIGNAL_API_KEY = "os_v2_app_r3sjant53ve7le7h66fg7hbtykayvizob53uuufuv3zaxmcfta75vpgzjtuvelh6i5xmx5kva2nx3mqguaou65rw5hhwuuo5iwiqdhq"


def get_all_fields():
    """Fetch all fields from API"""
    params = {
        "id": READ_CHANNEL_ID,
        "os": 1,  # include timestamps
        "limit": 1
    }
    response = requests.get(GET_FIELDS_URL, params=params)
    response.raise_for_status()
    return response.json()


def get_thresholds():
    """Extract thresholds from API data."""
    data = get_all_fields()
    try:
        return {
            "Blood Oxygen": int(data["fields"]["th_blood_oxygen"][0]["value"]),
            "Heart Rate": int(data["fields"]["th_heart_rate"][0]["value"]),
            "Temperature": int(data["fields"]["th_temperature"][0]["value"])
        }
    except (KeyError, IndexError, ValueError) as e:
        print("Error parsing thresholds:", e)
        return {}


def get_sensor_values():
    """Extract sensor values from API data."""
    # read from sensors
    values = fake_health_sensor.get_all()
    try:
        return {
            "Blood Oxygen": int(values['SpO2']),
            "Heart Rate": int(values['HeartRate']),
            "Temperature": float(temp_sensor.get_temperature())
        }
    except (KeyError, IndexError, ValueError) as e:
        print("Error parsing sensor values:", e)
        return {}


def print_display(sensor_data):
    """Display sensor readings."""
    oled_display.clear()
    oled_display.show()
    oled_display.set_data(0, 0, "LifeLine Monitor")
    i = 16
    for k, v in sensor_data.items():
        print(f"{k}: {v}")
        oled_display.set_data(0, i, f"{k}: {v}")
        i += 16
    oled_display.show()


def breached_field(sensor_data, threshold_data):
    """Check which fields breached thresholds."""
    notifications = []
    for k, val in threshold_data.items():
        if k in sensor_data and sensor_data[k] > val:
            notifications.append(f"{k} is breached. Value: {sensor_data[k]} > {val}")
    return {"notification": notifications} if notifications else None


def write_fields(sensor_data):
    """
    Write all sensor values to the server in one request.
    Example sensor_data:
    {
        "Blood Oxygen": 98,
        "Heart Rate": 75,
        "Temperature": 36.7
    }
    """
    # Map human-readable names to your API field names
    field_map = {
        "Blood Oxygen": "blood_oxygen",
        "Heart Rate": "heart_rate",
        "Temperature": "temperature"
    }

    payload = {"id": WRITE_CHANNEL_ID, "fields": {}}
    for name, api_field in field_map.items():
        if name in sensor_data:
            payload["fields"][api_field] = str(sensor_data[name])
    payload = json.dumps(payload)
    try:
        r = requests.post(WRITE_FIELDS_URL, data=payload, headers={"Content-Type": "application/json"})
        r.raise_for_status()
        print(f"✅ Successfully wrote sensor values: {payload}")
        return True
    except requests.RequestException as e:
        print(f"❌ Failed to write sensor values: {e}")
        return False


if __name__ == "__main__":
    fake_health_sensor = FakeHealthSensor()
    one_signal_notifier = OneSignalNotifier(app_id=ONESIGNAL_APP_ID,
                                            api_key=ONESIGNAL_API_KEY)
    temp_sensor = TemperatureSensor()
    buzzer = Buzzer(pin=18, active_high=True)
    oled_display = OLEDDisplay()
    oled_display.set_data(0, 0, "LifeLine Monitor")
    buzzer.tick(times=5, on_time=0.2, off_time=0.3)
    while True:
        thresholds = get_thresholds()
        print(f"thresholds = {thresholds}")

        sensors = get_sensor_values()
        print(f"sensors = {sensors}")

        print_display(sensors)

        write_fields(sensors)

        breaches = breached_field(sensors, thresholds)
        if breaches:
            message_text = "\n".join(breaches["notification"])
            one_signal_notifier.send_notification("Latest Health Readings", message_text)
            buzzer.tick(times=2, on_time=0.2, off_time=0.3)

        time.sleep(10)  # avoid hammering the API
