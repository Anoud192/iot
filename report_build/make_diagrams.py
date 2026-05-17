"""Generate diagrams used in the implementation report."""
import os
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch
from matplotlib.lines import Line2D

OUT = os.path.dirname(os.path.abspath(__file__))


# =====================================================================
# Figure 1: Three-layer IoT architecture
# =====================================================================
def three_layer_architecture():
    fig, ax = plt.subplots(figsize=(8, 5.4))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 8)
    ax.axis("off")

    layers = [
        dict(y=5.6, color="#CFE8FF", border="#0077B6", title="Application Layer",
             items="Android App  .  Compose UI  .  Local SQL (Room)  .  Notifications"),
        dict(y=3.1, color="#D5EAD3", border="#2E7D32", title="Network Layer",
             items="ESP32 Wi-Fi  .  MQTT 3.1.1 Pub/Sub  .  JSON Payloads"),
        dict(y=0.6, color="#FFE0B2", border="#E65100", title="Perception Layer",
             items="YL-83 Moisture Sensor  .  Buzzer + LED  .  5 V Power"),
    ]
    for L in layers:
        box = FancyBboxPatch(
            (0.6, L["y"]), 8.8, 1.8,
            boxstyle="round,pad=0.04,rounding_size=0.18",
            linewidth=2, edgecolor=L["border"], facecolor=L["color"]
        )
        ax.add_patch(box)
        ax.text(1, L["y"] + 1.32, L["title"], fontsize=13, fontweight="bold",
                color=L["border"], family="serif")
        ax.text(1, L["y"] + 0.55, L["items"], fontsize=10.5, color="#222",
                family="serif")

    for y_arrow in [2.5, 5.0]:
        ax.annotate("", xy=(5, y_arrow + 0.45), xytext=(5, y_arrow),
                    arrowprops=dict(arrowstyle="->", lw=2, color="#555"))

    ax.text(5, 7.4, "Figure 1. Three-layer IoT architecture of AquaGuard",
            ha="center", fontsize=11, style="italic", family="serif")

    fig.tight_layout()
    path = os.path.join(OUT, "fig1_architecture.png")
    fig.savefig(path, dpi=220, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    return path


# =====================================================================
# Figure 2: Hardware wiring / block diagram
# =====================================================================
def wiring_diagram():
    fig, ax = plt.subplots(figsize=(8, 4.6))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 6)
    ax.axis("off")

    def block(x, y, w, h, label, sub, fill, edge):
        box = FancyBboxPatch(
            (x, y), w, h,
            boxstyle="round,pad=0.03,rounding_size=0.12",
            linewidth=1.8, edgecolor=edge, facecolor=fill
        )
        ax.add_patch(box)
        ax.text(x + w / 2, y + h - 0.35, label, ha="center", va="top",
                fontsize=11, fontweight="bold", family="serif", color=edge)
        ax.text(x + w / 2, y + 0.32, sub, ha="center", va="bottom",
                fontsize=9.5, family="serif", color="#333")

    block(0.4, 2.4, 2.0, 1.4, "YL-83", "Moisture sensor", "#FFE0B2", "#E65100")
    block(3.6, 1.6, 2.8, 2.8, "ESP32", "Wi-Fi MCU\nGPIO 34, 26, 27", "#CFE8FF", "#0077B6")
    block(7.6, 3.4, 2.0, 1.4, "LED", "GPIO 26", "#FFF59D", "#F9A825")
    block(7.6, 1.4, 2.0, 1.4, "Buzzer", "GPIO 27", "#F8BBD0", "#AD1457")

    def arrow(x1, y1, x2, y2, label):
        ax.annotate("", xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle="->", lw=1.6, color="#555"))
        ax.text((x1 + x2) / 2, (y1 + y2) / 2 + 0.18, label,
                ha="center", fontsize=9, family="serif", color="#444")

    arrow(2.4, 3.1, 3.6, 3.1, "AO  ->  GPIO34")
    arrow(6.4, 3.4, 7.6, 4.1, "digital")
    arrow(6.4, 2.6, 7.6, 2.1, "digital")

    ax.text(5, 0.6, "Wi-Fi  ->  MQTT broker  ->  Android dashboard",
            ha="center", fontsize=10, style="italic", family="serif", color="#0077B6")
    ax.text(5, 5.55, "Figure 2. Hardware block diagram of the sensor node",
            ha="center", fontsize=11, style="italic", family="serif")

    fig.tight_layout()
    path = os.path.join(OUT, "fig2_wiring.png")
    fig.savefig(path, dpi=220, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    return path


# =====================================================================
# Figure 3: End-to-end data flow
# =====================================================================
def data_flow():
    fig, ax = plt.subplots(figsize=(8, 3.6))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 4)
    ax.axis("off")

    stages = [
        ("Sensor\n(YL-83)",     "#FFE0B2", "#E65100"),
        ("ESP32\n(threshold)",  "#CFE8FF", "#0077B6"),
        ("MQTT\n(QoS 1)",       "#D5EAD3", "#2E7D32"),
        ("Android App\n(Compose)", "#E1BEE7", "#6A1B9A"),
        ("Local SQL\n(Room)",   "#FFF59D", "#F9A825"),
    ]
    n = len(stages)
    pad = 0.6
    box_w = (12 - pad * (n + 1)) / n
    box_h = 1.6
    y = 1.6

    centers = []
    for i, (label, fill, edge) in enumerate(stages):
        x = pad + i * (box_w + pad)
        box = FancyBboxPatch(
            (x, y), box_w, box_h,
            boxstyle="round,pad=0.03,rounding_size=0.14",
            linewidth=1.8, edgecolor=edge, facecolor=fill
        )
        ax.add_patch(box)
        ax.text(x + box_w / 2, y + box_h / 2, label, ha="center", va="center",
                fontsize=10.5, fontweight="bold", family="serif", color=edge)
        centers.append((x + box_w, y + box_h / 2, x))

    for i in range(n - 1):
        x_end_of_left = centers[i][0]
        x_start_of_right = centers[i + 1][2]
        ax.annotate("", xy=(x_start_of_right, y + box_h / 2),
                    xytext=(x_end_of_left, y + box_h / 2),
                    arrowprops=dict(arrowstyle="->", lw=1.8, color="#555"))

    ax.text(6, 3.45, "Figure 3. End-to-end data flow from sensor to user interface",
            ha="center", fontsize=11, style="italic", family="serif")

    fig.tight_layout()
    path = os.path.join(OUT, "fig3_dataflow.png")
    fig.savefig(path, dpi=220, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    return path


# =====================================================================
# Figure 4: Eight-week timeline (Gantt-style)
# =====================================================================
def timeline():
    phases = [
        ("Research and component selection",  1, 2, "#7E57C2"),
        ("Hardware assembly",                 3, 1, "#26A69A"),
        ("Firmware development",              4, 2, "#7E57C2"),
        ("Mobile app and local database",     5, 2, "#26A69A"),
        ("Testing and tuning",                7, 1, "#7E57C2"),
        ("Documentation and demo",            8, 1, "#26A69A"),
    ]

    fig, ax = plt.subplots(figsize=(8, 3.8))
    ax.set_xlim(0.5, 9)
    ax.set_ylim(-0.6, len(phases) - 0.4)

    for i, (name, start, length, color) in enumerate(phases):
        y = len(phases) - 1 - i
        ax.barh(y, length, left=start, height=0.55, color=color, alpha=0.9,
                edgecolor="white")
        label_x = start + length / 2
        weeks = "W{}".format(start) if length == 1 else "W{}-W{}".format(start, start + length - 1)
        ax.text(label_x, y, weeks, ha="center", va="center",
                fontsize=9.5, color="white", fontweight="bold", family="serif")
        ax.text(start - 0.15, y, name, ha="right", va="center", fontsize=10,
                family="serif", color="#222")

    ax.set_xticks(range(1, 10))
    ax.set_xticklabels(["W{}".format(i) for i in range(1, 10)], family="serif")
    ax.set_yticks([])
    for s in ["top", "right", "left"]:
        ax.spines[s].set_visible(False)
    ax.tick_params(left=False)
    ax.set_xlabel("Project week", family="serif")
    ax.set_title("Figure 4. Eight-week project timeline", style="italic",
                 family="serif", fontsize=11)

    fig.tight_layout()
    path = os.path.join(OUT, "fig4_timeline.png")
    fig.savefig(path, dpi=220, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    return path


if __name__ == "__main__":
    for fn in (three_layer_architecture, wiring_diagram, data_flow, timeline):
        print("created", fn())
