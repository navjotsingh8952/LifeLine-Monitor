import requests


class OneSignalNotifier:
    def __init__(self, app_id, api_key):
        self.app_id = app_id
        self.api_key = api_key
        self.url = "https://onesignal.com/api/v1/notifications"

    def send_notification(self, title, message, segments=None):
        """Send push notification via OneSignal."""
        if segments is None:
            segments = ["All"]  # Default: send to all users

        headers = {
            "Content-Type": "application/json; charset=utf-8",
            "Authorization": f"Basic {self.api_key}"
        }

        payload = {
            "app_id": self.app_id,
            "included_segments": segments,
            "headings": {"en": title},
            "contents": {"en": message}
        }

        response = requests.post(self.url, json=payload, headers=headers)
        print("Notification response:", response.status_code, response.text)
        return response

# Example usage:
# notifier = OneSignalNotifier(ONESIGNAL_APP_ID, ONESIGNAL_API_KEY)
# notifier.send_notification("Test Title", "This is a test message")
