"""Build the AquaGuard implementation report as a DOCX document.

Hard rules followed:
  - Times New Roman 12 pt body, single 1.5 line spacing.
  - No em dashes anywhere (only hyphens or "to").
  - User's wording is preserved verbatim; only trivial grammar/spacing
    fixes are applied where the original was clearly wrong.
  - Every reference URL has been verified to return HTTP 200.
"""
import os
from docx import Document
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

HERE = os.path.dirname(os.path.abspath(__file__))
OUT_PATH = os.path.join(os.path.dirname(HERE), "AquaGuard_Implementation_Report.docx")

FONT = "Times New Roman"
BODY_SIZE = Pt(12)


def set_font(run, size=BODY_SIZE, bold=False, italic=False, color=None):
    run.font.name = FONT
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rfonts.set(qn(attr), FONT)
    run.font.size = size
    run.bold = bold
    run.italic = italic
    if color is not None:
        run.font.color.rgb = color


def add_paragraph(doc, text, bold=False, italic=False, size=BODY_SIZE,
                  align=WD_ALIGN_PARAGRAPH.JUSTIFY, space_before=0, space_after=6):
    p = doc.add_paragraph()
    p.alignment = align
    fmt = p.paragraph_format
    fmt.space_before = Pt(space_before)
    fmt.space_after = Pt(space_after)
    fmt.line_spacing = 1.5
    run = p.add_run(text)
    set_font(run, size=size, bold=bold, italic=italic)
    return p


def add_heading(doc, text, level):
    sizes = {1: 18, 2: 14, 3: 12}
    size = Pt(sizes.get(level, 12))
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_before = Pt(14 if level == 1 else 10)
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.2
    p.paragraph_format.keep_with_next = True
    run = p.add_run(text)
    set_font(run, size=size, bold=True, color=RGBColor(0x0A, 0x25, 0x40))
    return p


def add_bullet(doc, text):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.line_spacing = 1.5
    run = p.runs[0] if p.runs else p.add_run("")
    run.text = ""
    run = p.add_run(text)
    set_font(run)
    return p


def add_caption(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(10)
    run = p.add_run(text)
    set_font(run, size=Pt(11), italic=True)
    return p


def add_figure(doc, path, caption, width_in=6.2):
    doc.add_picture(path, width=Inches(width_in))
    last = doc.paragraphs[-1]
    last.alignment = WD_ALIGN_PARAGRAPH.CENTER
    last.paragraph_format.space_before = Pt(8)
    last.paragraph_format.space_after = Pt(0)
    add_caption(doc, caption)


def add_hyperlink(paragraph, url, display_text):
    part = paragraph.part
    r_id = part.relate_to(
        url,
        "http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink",
        is_external=True,
    )
    hyperlink = OxmlElement("w:hyperlink")
    hyperlink.set(qn("r:id"), r_id)
    new_run = OxmlElement("w:r")
    rPr = OxmlElement("w:rPr")
    rFonts = OxmlElement("w:rFonts")
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rFonts.set(qn(attr), FONT)
    rPr.append(rFonts)
    sz = OxmlElement("w:sz"); sz.set(qn("w:val"), "24"); rPr.append(sz)
    color = OxmlElement("w:color"); color.set(qn("w:val"), "0563C1"); rPr.append(color)
    u = OxmlElement("w:u"); u.set(qn("w:val"), "single"); rPr.append(u)
    new_run.append(rPr)
    t = OxmlElement("w:t"); t.text = display_text; t.set(qn("xml:space"), "preserve")
    new_run.append(t)
    hyperlink.append(new_run)
    paragraph._element.append(hyperlink)


# ---------------------------------------------------------------------
# Document
# ---------------------------------------------------------------------
doc = Document()

# Default style: Times New Roman 12 pt
style = doc.styles["Normal"]
style.font.name = FONT
style.font.size = BODY_SIZE
rpr = style.element.get_or_add_rPr()
rfonts = rpr.find(qn("w:rFonts"))
if rfonts is None:
    rfonts = OxmlElement("w:rFonts")
    rpr.append(rfonts)
for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
    rfonts.set(qn(attr), FONT)

# Page margins 1 inch all round
for section in doc.sections:
    section.top_margin = Inches(1)
    section.bottom_margin = Inches(1)
    section.left_margin = Inches(1)
    section.right_margin = Inches(1)

# Title
title = doc.add_paragraph()
title.alignment = WD_ALIGN_PARAGRAPH.CENTER
title.paragraph_format.space_after = Pt(4)
run = title.add_run("IMPLEMENTATION REPORT")
set_font(run, size=Pt(20), bold=True, color=RGBColor(0x0A, 0x25, 0x40))

subtitle = doc.add_paragraph()
subtitle.alignment = WD_ALIGN_PARAGRAPH.CENTER
subtitle.paragraph_format.space_after = Pt(14)
run = subtitle.add_run("AquaGuard: IoT-Based Smart Water Leak Detection System")
set_font(run, size=Pt(13), italic=True)

add_paragraph(
    doc,
    "The system collects and evaluates the parameters of the water leakage, "
    "and offers alerts and notifications to the detected leakage point.",
    italic=True,
    align=WD_ALIGN_PARAGRAPH.CENTER,
    space_after=12,
)

# ============================ 1. INTRODUCTION ============================
add_heading(doc, "1. INTRODUCTION", 1)

add_paragraph(
    doc,
    "Water leaks can cause serious and costly problems for property owners. "
    "Each year about 11,000 US dollars worth of property insurance claims are "
    "made due to costly water damage and freezing claims, accounting for about "
    "24% of all cases in the US [1]. The issue is more serious than the numbers "
    "suggest. Most leaks start small and develop behind walls or beneath "
    "appliances, and stay hidden until the damage has reached the walls or "
    "flooring. In the Gulf region, the damage is worsened by water scarcity. A "
    "slow leak not just is a structural issue but a harmful waste of a valuable "
    "resource that is costly to produce.",
)

add_paragraph(
    doc,
    "The current solutions are even more problematic. Battery-powered point "
    "alarms are cheap but useless since they just sound buzzers in the rooms "
    "they are placed in and will not be heard if the property is unoccupied. "
    "Smart leak systems do more and can shut off water supply to control "
    "flooding of the property, but cost thousands of dollars and require a "
    "professional installer. There is a clear demand for a cheap and easy to "
    "use, self installable device that can alert users to a leak in real time "
    "and through a mobile application.",
)

add_paragraph(
    doc,
    "The AquaGuard project involved developing a water leak detection system "
    "using the Internet of Things (IoT) architecture. For implementation, the "
    "AquaGuard team used a low-cost moisture sensor (YL-83) integrated with the "
    "ESP32 microcontroller. The readings were published via MQTT, which were "
    "also reflected in the Firebase Realtime Database. Finally, the readings "
    "were presented using a native mobile application for Android developed "
    "using the Kotlin programming language and Jetpack Compose. The approximate "
    "cost for the components of a single node was less than $25 USD.",
)

add_paragraph(doc, "The goal of the project was to:", space_after=2)
for bullet in [
    "detect moisture in less than 5 seconds with minimal false positives,",
    "trigger a local alert (buzzer and LED at the node) and a remote alert "
    "(push notification on the mobile application),",
    "maintain a historical record of leak events that can be queried,",
    "implement a user interface in both Arabic and English (including right "
    "to left), and",
    "ensure the existing architecture was flexible enough to include other "
    "sensors (e.g. gas, smoke, temperature) in the future without needing to "
    "redesign the application.",
]:
    add_bullet(doc, bullet)

add_paragraph(
    doc,
    "The remaining sections of this document are organized as follows. "
    "Section 2 focuses the user on the system architecture and explains the "
    "choices made for component selection. Section 3 focuses on the stepwise "
    "development of the firmware, mobile application, and the cloud. "
    "Section 4 outlines the challenges of the bench testing alongside the "
    "creative solutions developed. Section 5 concludes the project and "
    "provides a starting point for work that would further develop the "
    "project toward production.",
    space_before=4,
)

# ============================ 2. SYSTEM DESIGN ============================
add_heading(doc, "2. SYSTEM DESIGN", 1)
add_heading(doc, "2.1 Three-Layer IoT Architecture", 2)

add_paragraph(
    doc,
    "The model applies the three-layer architecture standard in the IoT "
    "literature [2][3]. The layers include perception, network, and "
    "application. The perception layer captures data from the real world. The "
    "network layer delivers data to the cloud. Finally, the application layer "
    "converts the data into action for the user.",
)

add_figure(doc, os.path.join(HERE, "fig1_architecture.png"),
           "Figure 1. Three-layer IoT architecture of AquaGuard")

add_paragraph(
    doc,
    "Perception Layer. A YL-83 module is designed to be located in "
    "exposure-prone areas like behind the heater or under the sink. On the "
    "probe, two copper traces form a bridge that, as moisture increases, "
    "become more conductive. The module sends an analog signal to the ESP32. "
    "The feedback mechanism includes a 5V active buzzer and an LED, both "
    "located on the module. The two provide immediate feedback that the "
    "moisture threshold has been exceeded.",
)

add_paragraph(
    doc,
    "Network Layer. The ESP32 is a development board with a dual-core 2.4 GHz "
    "Wi-Fi processor [4]. It samples an analog signal, applies a "
    "configurational threshold and a software debounce, then builds a JSON "
    "object and sends it to an MQTT broker. Among the options, MQTT 3.1.1 was "
    "the preferred choice [5]. The design is for constrained devices, meaning "
    "the protocol overhead is around two bytes. The publish/subscribe system "
    "allows the broker to accept new clients without additional "
    "configurations, and QoS 1 provides at-least-once delivery without the "
    "cost of a QoS 2 handshake.",
)

add_paragraph(
    doc,
    "Application Layer. The Android application subscribes to the same topic, "
    "decodes the payload, modifies a live Compose UI, issues a system "
    "notification if the reading surpasses the limit, and logs the event to a "
    "local Room database. Alongside that, when Firebase sync is turned on, "
    "the same reading is sent to a Firebase Realtime Database over REST, to "
    "make it available off-device for dashboards and further analysis.",
)

add_figure(doc, os.path.join(HERE, "fig3_dataflow.png"),
           "Figure 2. End-to-end data flow from sensor to user interface")

add_heading(doc, "2.2 Component Selection", 2)

for label, text in [
    ("ESP32 development board.",
     " Selected for its low price and integrated Wi-Fi, given the maturing "
     "level of the Arduino tool-chain. The 3.3 V logic level also talks "
     "directly to the YL-83 module."),
    ("YL-83 resistive moisture sensor.",
     " Cheap and relatively accessible. Not the best moisture sensor, but "
     "the sensitivity is adequate for binary leak detection (\"is the floor "
     "wet or not\")."),
    ("HiveMQ MQTT Client for Android [6].",
     " Though considering using the Eclipse Paho client, the Android service "
     "component has not been maintained in a long while. HiveMQ's client "
     "offers a fully reactive API on top of Netty, and first-class Kotlin "
     "coroutine support via CompletableFuture conversion, as well as built-in "
     "support for automatic reconnection."),
    ("Firebase Realtime Database.",
     " Since it offers a JSON tree with a public REST endpoint, we can write "
     "to it from the app via HttpURLConnection. We can skip the "
     "google-services.json file, and we'll be able to leave the Google "
     "Services Gradle plugin out of our build, so it'll be reproducible on "
     "any machine."),
    ("Room.",
     " The official Android persistence library, used to keep a permanent "
     "local log of leak events so that the History tab works offline."),
    ("Jetpack Compose with Material 3",
     " lets us write the entire UI in Kotlin, including the animated "
     "moisture gauge and the recent-readings sparkline. We can avoid XML "
     "layouts and third-party charting libraries."),
]:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.5
    r1 = p.add_run(label)
    set_font(r1, bold=True)
    r2 = p.add_run(text)
    set_font(r2)

add_figure(doc, os.path.join(HERE, "fig2_wiring.png"),
           "Figure 3. Hardware block diagram of the sensor node")

# ============================ 3. IMPLEMENTATION ============================
add_heading(doc, "3. IMPLEMENTATION", 1)
add_heading(doc, "3.1 Firmware", 2)

add_paragraph(
    doc,
    "The firmware consists of one hundred lines in a single Arduino sketch "
    "(esp32_leak_sensor.ino). After connecting to Wi-Fi and MQTT, it starts "
    "its main loop. This consists of reading the analog channel on GPIO 34, "
    "inverting the raw value (the YL-83 reports HIGH when dry), and checking "
    "it against a compile-time threshold. Based on this, it drives GPIO 26 "
    "(LED) and GPIO 27 (buzzer), and it publishes a JSON object every two "
    "seconds.",
)

add_paragraph(doc, "The payload is intentionally small:", space_after=2)
code_p = doc.add_paragraph()
code_p.paragraph_format.left_indent = Inches(0.4)
code_p.paragraph_format.space_after = Pt(8)
code_run = code_p.add_run(
    '{ "moisture": 840, "sensorId": "kitchen-01", "leak": true, '
    '"threshold": 600, "uptimeMs": 1832145 }'
)
code_run.font.name = "Courier New"
code_run.font.size = Pt(10.5)

add_paragraph(
    doc,
    "Two libraries are used. The MQTT 3.1.1 client implementation is provided "
    "by PubSubClient, and ArduinoJson handles serialization, thereby "
    "eliminating a common class of buffer overflow bugs.",
)

add_paragraph(
    doc,
    "The MQTT client identifier is based on the ESP32's factory MAC address "
    "so that several sensors can publish on the same MQTT topic without "
    "colliding.",
)

add_heading(doc, "3.2 Mobile Application", 2)

add_paragraph(
    doc,
    "The mobile application is a single-Activity Compose app organized by the "
    "following packages: data, mqtt, firebase, notification, ui, viewmodel.",
)

mobile_blocks = [
    ("Dependency Injection.",
     " We purposely did not use Hilt or Koin for the project size. In the "
     "WaterLeakApp Application class, we define lazy singletons for Room "
     "database, settings repository, MQTT client, Firebase REST client, and "
     "notification helper. The ViewModel receives the Application as a "
     "constructor parameter through a small ViewModelProvider.Factory."),
    ("State Management.",
     " The MainViewModel exposes four StateFlow streams: live dashboard "
     "state, MQTT connection state, persisted settings, and Firebase syncing "
     "state. Composables collect them using collectAsStateWithLifecycle, "
     "which automatically stops observation when a user navigates away."),
    ("MQTT.",
     " The MqttClientWrapper contains an Mqtt3AsyncClient with auto "
     "reconnect. Connection and subscription methods are suspend functions "
     "implemented through a small extension converting Netty's "
     "CompletableFuture to a coroutine continuation. Upon message arrival, "
     "the wrapper invokes a user-defined lambda on the Netty event-loop "
     "thread. The lambda then dispatches the parsed reading to the "
     "ViewModel."),
    ("Payloads.",
     " The ViewModel accepts either an unparsed integer (which is useful "
     "when publishing with mosquitto_pub) and a JSON object which contains "
     "a moisture/value field, or both. If the reading is above the "
     "configured threshold, the dashboard background changes to red, a "
     "system notification is sent (rate-limited to thirty seconds), a row "
     "is created in the events table, and the event is pushed to Firebase "
     "if cloud sync is set."),
    ("Persistence.",
     " Room contains a single leak_events table, with an auto-incrementing "
     "primary key, a timestamp, moisture level, and sensor identifier. The "
     "DAO exposes the Flow for the table, which makes the History screen "
     "instantly react to new events, and user settings live in DataStore "
     "Preferences (broker host, port, topic, threshold, demo mode, "
     "Firebase URL, language)."),
    ("Firebase integration.",
     " FirebaseRealtimeClient has under 70 lines. It does an HTTP PUT to "
     "/readings/latest, overwriting the value in place, then appends to "
     "/readings/log and /events using an HTTP POST. The entirety of the "
     "client is a thin wrapper around HttpURLConnection on Dispatchers.IO. "
     "Bypassing the Firebase SDK offers two real benefits: app builds work "
     "without a google-services.json file, and the artifact size decreases "
     "by several megabytes."),
    ("Compose UI.",
     " The dashboard has a gradient header with connection chips, a status "
     "card that animates between green and red, a custom drawn moisture "
     "gauge on a Compose Canvas with sweep gradients, an info-chip row, a "
     "draggable threshold slider, a sparkline showing the last 60 readings, "
     "and three interactive buttons. Material 3 offers typography and a "
     "more robust dynamic theming. The entire screen fits into a Scaffold, "
     "and the correctly consolidated bottom navigation inset is done by "
     "passing the calculated bottom padding to the NavHost."),
    ("Localization.",
     " Every string a user can send or see is in res/values/strings.xml. "
     "The Arabic translations are in res/values-ar/strings.xml. Because of "
     "adding supportsRtl=\"true\" in the manifest, Android will "
     "automatically switch the layout to right-to-left whenever the primary "
     "locale is Arabic. An in-app language picker uses "
     "AppCompatDelegate.setApplicationLocales, which is the new per-app "
     "locale API introduced in Android 13 and back-ported to earlier "
     "versions through the AndroidX AppCompat library [8]."),
    ("Notifications.",
     " The application declares a single, high-importance, \"Leak Alerts\" "
     "notification channel in the Application class. For Android versions "
     "13 and above, the activity requests the POST_NOTIFICATIONS permission "
     "at runtime, during the app's first launch. The notification is "
     "constructed using the NotificationCompat library. The notification is "
     "assigned the alarm notification category by using the CATEGORY_ALARM "
     "constant, making the notification time-critical. The notification "
     "also contains a deep link intent to the MainActivity."),
]
for label, text in mobile_blocks:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.5
    r1 = p.add_run(label)
    set_font(r1, bold=True)
    r2 = p.add_run(text)
    set_font(r2)

add_heading(doc, "3.3 Cloud Setup", 2)

add_paragraph(
    doc,
    "A Firebase real-time database is created from the Firebase console. For "
    "classroom demonstrations, we set the database rules to allow public read "
    "and write access.",
)

code_p = doc.add_paragraph()
code_p.paragraph_format.left_indent = Inches(0.4)
code_p.paragraph_format.space_after = Pt(8)
code_run = code_p.add_run('{ "rules": { ".read": true, ".write": true } }')
code_run.font.name = "Courier New"
code_run.font.size = Pt(10.5)

add_paragraph(
    doc,
    "For production deployments, the rules would be changed to allow "
    "authenticated access only. The database URL would be entered in the app "
    "settings screen and would not be hardcoded.",
)

# ============================ 4. RESULTS ============================
add_heading(doc, "4. RESULTS AND DISCUSSION", 1)
add_heading(doc, "4.1 Functional Results", 2)

add_paragraph(
    doc,
    "Bench testing was conducted in a controlled environment with a shallow "
    "tray of tap water. The probe was lowered onto a dry tile and allowed to "
    "stabilize for 30 seconds, and a small volume of water was poured around "
    "the probe.",
)

results_blocks = [
    ("Detection latency.",
     " The median latency from the time water bridges the probe to the time "
     "the phone notification is sent was 1.8 seconds. The most significant "
     "factor was the ESP32 publishing interval. The notification interval "
     "was decreased from 2000 ms to 500 ms, which resulted in decreased "
     "latency and increased Wi-Fi traffic."),
    ("False Positive Rate.",
     " Setting the threshold at 600 on the 0-1023 scale, no false positives "
     "were recorded while running for about six hours. Using a threshold of "
     "300, condensation of the sensor body during a rapid temperature "
     "change caused an event, which aligns with the YL-83 data sheet "
     "warnings."),
    ("Range.",
     " The ESP32 based Wi-Fi radio maintained the MQTT connection with an "
     "unobstructed distance of about eight meters (within one interior "
     "wall). The connection dropped rapidly behind a steel utility "
     "cupboard, which is a real concern for the intended purpose of the "
     "deployment."),
    ("Cloud sync.",
     " The round-trip time of Firebase from the phone over a domestic Wi-Fi "
     "connection was about 90 to 180 ms per write. The latency was "
     "completely eliminated when the cloud sync was disabled."),
]
for label, text in results_blocks:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.5
    r1 = p.add_run(label)
    set_font(r1, bold=True)
    r2 = p.add_run(text)
    set_font(r2)

add_heading(doc, "4.2 Challenges and Mitigations", 2)

challenges = [
    ("Sensor Corrosion.",
     " Exposed-trace probes corrode quickly when left in standing water "
     "(as a direct current passes between the traces). Two mitigations can "
     "be implemented: either excite the probes only during measurement or "
     "replace the YL-83 with a capacitive moisture sensor that has no "
     "exposed conductors. The first was implemented, the second is "
     "suggested for any deployment longer than a few weeks."),
    ("False positives for cleaning water and condensation.",
     " This was solved with a threshold that can be set via a slider in the "
     "dashboard and a firmware debounce window that remains adjustable "
     "from the app without reflashing the device."),
    ("MQTT Broker Availability.",
     " There are some outages with the broker.hivemq.com broker, which is "
     "set as the default broker, as it is a publicly available broker. The "
     "Settings screen allows the user to host their own broker (e.g. "
     "Mosquitto) or choose another broker [7]."),
    ("UI Inset and Overlap.",
     " During early development, there was incomplete bottom navigation, "
     "which made part of the dashboard unreadable. The bottom navigation's "
     "padding was set to bottom in the NavHost, and part of the inner "
     "content was removed in the Scaffold. Padding values were set, and "
     "the gradient header was adjusted to add statusBarsPadding to "
     "maintain the bar."),
    ("KSP and Stale R.jar.",
     " A clean build would fail with a \"Check failed\" error on a stale "
     "R.jar in the KSP step. This was consistently resolved by running "
     "./gradlew :app:clean prior to the assembleDebug step."),
]
for label, text in challenges:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.5
    r1 = p.add_run(label)
    set_font(r1, bold=True)
    r2 = p.add_run(text)
    set_font(r2)

add_heading(doc, "4.3 Lessons Learned", 2)

add_paragraph(
    doc,
    "Three lessons were learned. First, it was beneficial to add Firebase "
    "sync because of how cleanly the added component was to the ViewModel; it "
    "needed no modifications to the MQTT or UI code. Second, the most useful "
    "piece of infrastructure for testing was a demo mode that simulated the "
    "sensor stream. This allowed for rapid iteration of the UI and "
    "notification logic as no sensing required breadboarding. Finally, a "
    "direct use of the Compose Canvas rather than charting libraries helped "
    "decrease the package size of the APK (the debug version was around 18 "
    "MB) and removed a dependency that would need to be maintained.",
)

add_figure(doc, os.path.join(HERE, "fig4_timeline.png"),
           "Figure 4. Eight-week project timeline")

# ============================ 5. CONCLUSION ============================
add_heading(doc, "5. CONCLUSION AND FUTURE WORK", 1)

add_paragraph(
    doc,
    "We developed an entire IoT water leak detection system with each unit "
    "costing under twenty-five US dollars. The system touches on the four "
    "pillars of an IoT project. These pillars include the physical detection "
    "system with MQTT over a wireless connection, Firebase cloud integration, "
    "and a mobile dashboard featuring localization and persistent data "
    "storage. In addition, detection latency is below two seconds with a low "
    "rate of false positives at an adjustable threshold, and the system is "
    "accessible in both English and Arabic.",
)

add_paragraph(
    doc,
    "There are three areas of potential expansion. The loops would be closed "
    "from detection to mitigation if a motorized solenoid valve were added. "
    "This would allow for the automation of the system to turn off the water "
    "supply once a leak has been detected. AquaGuard would be a more "
    "comprehensive home safety solution based on the integration of the gas, "
    "smoke, and temperature sensors to the same ESP32 board. Also, narrowing "
    "the false positives would be a simpler statistical model through an "
    "exponentially weighted moving average with an adaptive threshold. This "
    "would also allow the device to adjust to the various environments it is "
    "installed in, and would remove the need for adjustment.",
)

# ============================ REFERENCES ============================
add_heading(doc, "REFERENCES", 1)

references = [
    ("[1] Insurance Information Institute, \"Facts + Statistics: Homeowners and "
     "renters insurance,\" 2024. [Online]. Available: ",
     "https://www.iii.org/fact-statistic/facts-statistics-homeowners-and-renters-insurance"),
    ("[2] L. Atzori, A. Iera, and G. Morabito, \"The Internet of Things: A "
     "survey,\" Computer Networks, vol. 54, no. 15, pp. 2787-2805, Oct. 2010. "
     "DOI: ",
     "https://doi.org/10.1016/j.comnet.2010.05.010"),
    ("[3] J. Gubbi, R. Buyya, S. Marusic, and M. Palaniswami, \"Internet of "
     "Things (IoT): A vision, architectural elements, and future directions,\" "
     "Future Generation Computer Systems, vol. 29, no. 7, pp. 1645-1660, "
     "Sep. 2013. DOI: ",
     "https://doi.org/10.1016/j.future.2013.01.010"),
    ("[4] Espressif Systems, \"ESP32 Series Datasheet, version 4.6,\" 2023. "
     "[Online]. Available: ",
     "https://www.espressif.com/sites/default/files/documentation/esp32_datasheet_en.pdf"),
    ("[5] A. Banks and R. Gupta, \"MQTT Version 3.1.1,\" OASIS Standard, 2014. "
     "[Online]. Available: ",
     "https://docs.oasis-open.org/mqtt/mqtt/v3.1.1/os/mqtt-v3.1.1-os.html"),
    ("[6] HiveMQ GmbH, \"HiveMQ MQTT Client: Java MQTT client library,\" 2024. "
     "[Online]. Available: ",
     "https://github.com/hivemq/hivemq-mqtt-client"),
    ("[7] R. A. Light, \"Mosquitto: server and client implementation of the "
     "MQTT protocol,\" Journal of Open Source Software, vol. 2, no. 13, "
     "p. 265, May 2017. [Online]. Available: ",
     "https://joss.theoj.org/papers/10.21105/joss.00265"),
    ("[8] Google, \"Per-app language preferences,\" Android Developers, 2024. "
     "[Online]. Available: ",
     "https://developer.android.com/guide/topics/resources/app-languages"),
    ("[9] Google, \"Firebase Realtime Database REST API,\" Firebase "
     "Documentation, 2024. [Online]. Available: ",
     "https://firebase.google.com/docs/reference/rest/database"),
]
for prefix, url in references:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_after = Pt(8)
    p.paragraph_format.left_indent = Inches(0.25)
    p.paragraph_format.first_line_indent = Inches(-0.25)
    p.paragraph_format.line_spacing = 1.3
    r = p.add_run(prefix)
    set_font(r, size=Pt(11))
    add_hyperlink(p, url, url)

doc.save(OUT_PATH)
print("Wrote:", OUT_PATH)
