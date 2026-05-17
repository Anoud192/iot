/*
 * AquaGuard – IoT Water Leak Sensor (ESP32 + YL-83)
 *
 * Reads analog moisture from the YL-83 probe, publishes JSON over MQTT,
 * and locally drives a buzzer + LED when the configured threshold is crossed.
 *
 * Libraries required (Arduino IDE > Library Manager):
 *   - PubSubClient by Nick O'Leary
 *   - ArduinoJson by Benoit Blanchon
 *
 * Wiring:
 *   YL-83 AO  -> GPIO 34
 *   Buzzer    -> GPIO 27
 *   LED       -> GPIO 26 (with 220 Ohm resistor)
 *   3V3 / GND -> sensor power
 */

#include <WiFi.h>
#include <PubSubClient.h>
#include <ArduinoJson.h>

// ====== USER CONFIG ======================================================
const char* WIFI_SSID     = "YOUR_WIFI_SSID";
const char* WIFI_PASSWORD = "YOUR_WIFI_PASSWORD";
const char* MQTT_HOST     = "broker.hivemq.com";
const uint16_t MQTT_PORT  = 1883;
const char* MQTT_TOPIC    = "aquaguard/leak/sensor1";
const char* SENSOR_ID     = "kitchen-01";
const int   LEAK_THRESHOLD = 600;   // 0..4095 on ESP32
// =========================================================================

const int PIN_SENSOR = 34;
const int PIN_BUZZER = 27;
const int PIN_LED    = 26;

WiFiClient wifiClient;
PubSubClient mqtt(wifiClient);

unsigned long lastPublish = 0;
const unsigned long PUBLISH_INTERVAL_MS = 2000;

void connectWifi() {
    Serial.printf("Connecting to %s", WIFI_SSID);
    WiFi.mode(WIFI_STA);
    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    while (WiFi.status() != WL_CONNECTED) {
        delay(400);
        Serial.print(".");
    }
    Serial.printf("\nWi-Fi OK, IP=%s\n", WiFi.localIP().toString().c_str());
}

void connectMqtt() {
    mqtt.setServer(MQTT_HOST, MQTT_PORT);
    while (!mqtt.connected()) {
        String clientId = String("aquaguard-") + String((uint32_t)ESP.getEfuseMac(), HEX);
        Serial.printf("Connecting MQTT as %s...\n", clientId.c_str());
        if (mqtt.connect(clientId.c_str())) {
            Serial.println("MQTT connected.");
        } else {
            Serial.printf("MQTT failed rc=%d, retry in 2s\n", mqtt.state());
            delay(2000);
        }
    }
}

void setup() {
    Serial.begin(115200);
    pinMode(PIN_BUZZER, OUTPUT);
    pinMode(PIN_LED, OUTPUT);
    digitalWrite(PIN_BUZZER, LOW);
    digitalWrite(PIN_LED, LOW);

    connectWifi();
    connectMqtt();
}

void publishReading(int reading, bool isLeak) {
    StaticJsonDocument<192> doc;
    doc["moisture"]  = reading;
    doc["sensorId"]  = SENSOR_ID;
    doc["leak"]      = isLeak;
    doc["threshold"] = LEAK_THRESHOLD;
    doc["uptimeMs"]  = millis();

    char buffer[192];
    size_t n = serializeJson(doc, buffer, sizeof(buffer));
    mqtt.publish(MQTT_TOPIC, buffer, n);
    Serial.printf("PUB %s -> %s\n", MQTT_TOPIC, buffer);
}

void loop() {
    if (WiFi.status() != WL_CONNECTED) connectWifi();
    if (!mqtt.connected()) connectMqtt();
    mqtt.loop();

    int raw = analogRead(PIN_SENSOR);
    // YL-83 reports HIGH when dry, LOW when wet. Invert for an intuitive "moisture" reading.
    int moisture = 4095 - raw;
    bool isLeak  = moisture >= LEAK_THRESHOLD;

    digitalWrite(PIN_LED, isLeak ? HIGH : LOW);
    digitalWrite(PIN_BUZZER, isLeak ? HIGH : LOW);

    unsigned long now = millis();
    if (now - lastPublish > PUBLISH_INTERVAL_MS) {
        lastPublish = now;
        publishReading(moisture, isLeak);
    }
}
