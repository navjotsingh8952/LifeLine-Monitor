#include <WiFi.h>
#include <HTTPClient.h>

// WiFi credentials
const char* ssid = "ADMIN12345";
const char* password = "ADMIN12345";

// API URL
const char* serverName = "https://projectmakerschn.in/api/channel/set_fields.php";
String channelId = "bc7f9aaf-4f08-4ffc-8942-e3a8f9622f9a";

// ECG sensor pins
#define ECG_PIN 34      // Analog pin connected to AD8232 OUT
#define LO_PLUS_PIN 32  // Lead-off detection
#define LO_MINUS_PIN 33 // Lead-off detection

void setup() {
  Serial.begin(115200);
  pinMode(LO_PLUS_PIN, INPUT);
  pinMode(LO_MINUS_PIN, INPUT);

  // Connect to WiFi
  WiFi.begin(ssid, password);
  Serial.print("Connecting to WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\n✅ Connected to WiFi!");
}

void loop() {
  int ecgValue = 0;

  // Check lead-off detection
  if ((digitalRead(LO_PLUS_PIN) == 1) || (digitalRead(LO_MINUS_PIN) == 1)) {
    ecgValue = 0; // Electrodes not connected
  } else {
    ecgValue = analogRead(ECG_PIN); // Read ECG signal
  }

  // Send value to API
  if (WiFi.status() == WL_CONNECTED) {
    HTTPClient http;
    http.begin(serverName);
    http.addHeader("Content-Type", "application/json");

    // Build JSON dynamically
    String payload = "{\"id\":\"" + channelId + "\",\"fields\":{\"ecg\":\"" + String(ecgValue) + "\"}}";

    int httpResponseCode = http.POST(payload);
    if (httpResponseCode > 0) {
      Serial.print("📡 Sent ECG value: ");
      Serial.println(ecgValue);
      Serial.print("HTTP Response: ");
      Serial.println(httpResponseCode);
      Serial.println(http.getString());
    } else {
      Serial.print("❌ Error: ");
      Serial.println(httpResponseCode);
    }
    http.end();
  } else {
    Serial.println("⚠️ WiFi Disconnected");
  }

  delay(100); // Adjust rate for API speed
}
