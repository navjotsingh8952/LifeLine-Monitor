import requests
import json
import random
import time

URL = "https://projectmakerschn.in//api/channel/set_fields.php"
CHANNEL_ID = "bc7f9aaf-4f08-4ffc-8942-e3a8f9622f9a"

def send_ecg(value):
    """Send ECG value to the server."""
    payload = json.dumps({
        "id": CHANNEL_ID,
        "fields": {
            "ecg": str(value)
        }
    })
    headers = {
        'Content-Type': 'application/json'
    }
    try:
        response = requests.post(URL, headers=headers, data=payload)
        response.raise_for_status()
        print(f"✅ Sent ECG value {value} | Response: {response.text}")
    except requests.RequestException as e:
        print(f"❌ Failed to send ECG value {value}: {e}")

if __name__ == "__main__":
    try:
        while True:
            # Generate ECG random value in a realistic range (e.g., 200–400 for demo)
            ecg_value = random.randint(200, 400)
            send_ecg(ecg_value)
            time.sleep(2)  # send every 2 seconds
    except KeyboardInterrupt:
        print("\n⏹ Stopped sending ECG values.")
