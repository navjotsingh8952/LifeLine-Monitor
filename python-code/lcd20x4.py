import time

from RPLCD.i2c import CharLCD


class LCD20x4:
    def __init__(self, i2c_expander='PCF8574', address=0x27, port=1, cols=20, rows=4):
        """Initialize 20x4 I2C LCD display."""
        self.lcd = CharLCD(
            i2c_expander=i2c_expander,
            address=address,
            port=port,
            cols=cols,
            rows=rows,
            dotsize=8,
            charmap='A00',
            auto_linebreaks=True
        )

    def clear(self):
        """Clear the display."""
        self.lcd.clear()

    def set_data(self, row, col, text):
        """
        Print text at given row & column.
        Rows: 0–3
        Cols: 0–19
        """
        self.lcd.cursor_pos = (row, col)
        self.lcd.write_string(text)

    def show_message(self, text):
        """Print text on whole screen starting from top-left."""
        self.lcd.write_string(text)


# Example usage
if __name__ == "__main__":
    lcd_display = LCD20x4()

    lcd_display.clear()
    lcd_display.set_data(0, 0, "Hello, Navjot!")
    lcd_display.set_data(1, 0, "Temp: 25C")
    lcd_display.set_data(2, 0, "Heart: 75 bpm")
    lcd_display.set_data(3, 0, "BP: 120/80")

    time.sleep(5)
    lcd_display.clear()
