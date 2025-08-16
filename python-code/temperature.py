import time

from w1thermsensor import W1ThermSensor


class TemperatureSensor:
    def __init__(self):
        """Initialize DS18B20 temperature sensor."""
        try:
            self.sensor = W1ThermSensor()
            print("✅ DS18B20 sensor detected successfully.")
        except Exception as e:
            print(f"❌ Error initializing sensor: {e}")
            self.sensor = None

    def get_temperature(self):
        """Return the current temperature in Celsius."""
        if not self.sensor:
            raise RuntimeError("Sensor not initialized.")
        return self.sensor.get_temperature()


if __name__ == "__main__":
    temp_sensor = TemperatureSensor()

    try:
        while True:
            temp_c = temp_sensor.get_temperature()
            print(f"Temperature: {temp_c:.2f}°C")
            time.sleep(2)
    except KeyboardInterrupt:
        print("\nStopped temperature reading.")
