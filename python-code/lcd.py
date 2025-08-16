import time

import adafruit_ssd1306
import board
import busio
from PIL import Image, ImageDraw, ImageFont


class OLEDDisplay:
    def __init__(self, width=128, height=64, i2c_addr=0x3C):
        """Initialize OLED display."""
        self.i2c = busio.I2C(board.SCL, board.SDA)
        self.oled = adafruit_ssd1306.SSD1306_I2C(width, height, self.i2c, addr=i2c_addr)

        # Create image buffer
        self.image = Image.new("1", (width, height))
        self.draw = ImageDraw.Draw(self.image)
        self.font = ImageFont.load_default()

        self.clear()

    def clear(self):
        """Clear the display."""
        self.oled.fill(0)
        self.oled.show()
        self.draw.rectangle((0, 0, self.oled.width, self.oled.height), outline=0, fill=0)

    def set_data(self, x, y, text, font=None):
        """Draw text at given coordinates."""
        if font is None:
            font = self.font
        self.draw.text((x, y), text, font=font, fill=255)

    def show(self):
        """Update the OLED with the current buffer."""
        self.oled.image(self.image)
        self.oled.show()


# Example usage
if __name__ == "__main__":
    oled_display = OLEDDisplay()

    oled_display.set_data(0, 0, "Hello, Navjot!")
    oled_display.set_data(0, 16, "Temp: 25°C")
    oled_display.set_data(0, 32, "Heart: 75 bpm")
    oled_display.show()

    time.sleep(5)
    oled_display.clear()
    oled_display.show()
