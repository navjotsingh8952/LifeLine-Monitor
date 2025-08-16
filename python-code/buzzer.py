import time
import RPi.GPIO as GPIO

class Buzzer:
    """
    Controls a buzzer with tick-like sounds.
    """

    def __init__(self, pin, active_high=True):
        """
        :param pin: GPIO pin number for the buzzer
        :param active_high: True if buzzer is active when pin is HIGH
        """
        self.pin = pin
        self.active_high = active_high
        self.on_state = GPIO.HIGH if active_high else GPIO.LOW
        self.off_state = GPIO.LOW if active_high else GPIO.HIGH

        GPIO.setmode(GPIO.BCM)
        GPIO.setup(self.pin, GPIO.OUT, initial=self.off_state)

    def tick(self, times=1, on_time=0.1, off_time=0.1):
        """
        Make the buzzer tick a given number of times.
        :param times: number of ticks
        :param on_time: seconds buzzer stays on per tick
        :param off_time: seconds between ticks
        """
        for _ in range(times):
            GPIO.output(self.pin, self.on_state)
            time.sleep(on_time)
            GPIO.output(self.pin, self.off_state)
            time.sleep(off_time)

    def cleanup(self):
        """Release GPIO resources."""
        GPIO.cleanup(self.pin)


# Example usage
if __name__ == "__main__":
    buzzer = Buzzer(pin=18, active_high=True)
    try:
        print("Buzzing 5 times...")
        buzzer.tick(times=5, on_time=0.2, off_time=0.3)
    finally:
        buzzer.cleanup()
