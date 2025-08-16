import random


class FakeHealthSensor:
    """
    Generates random but realistic SpO₂ and Heart Rate values.
    """

    def __init__(self, spo2_range=(95, 100), heart_rate_range=(60, 100)):
        """
        Initialize the generator with valid ranges.
        :param spo2_range: tuple (min, max) SpO₂ percentage
        :param heart_rate_range: tuple (min, max) heart rate in BPM
        """
        self.spo2_min, self.spo2_max = spo2_range
        self.hr_min, self.hr_max = heart_rate_range

    def get_spo2(self):
        """Return a random SpO₂ value."""
        return round(random.uniform(self.spo2_min, self.spo2_max), 1)

    def get_heart_rate(self):
        """Return a random heart rate value."""
        return random.randint(self.hr_min, self.hr_max)

    def get_all(self):
        """Return both values as a dictionary."""
        return {
            "SpO2": self.get_spo2(),
            "HeartRate": self.get_heart_rate()
        }


# Example usage
if __name__ == "__main__":
    fake_health_sensor = FakeHealthSensor()

    for _ in range(5):
        values = fake_health_sensor.get_all()
        print(f"SpO₂: {values['SpO2']}%, Heart Rate: {values['HeartRate']} BPM")
