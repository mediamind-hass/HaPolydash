# Ha Polydash 🏠

An Android App & Home Screen Widget (built with **Jetpack Compose** & **Jetpack Glance**) for controlling and monitoring **Home Assistant** in a single unified dashboard block.

![Android](https://img.shields.io/badge/Platform-Android-green)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue)
![Jetpack Glance](https://img.shields.io/badge/UI-Jetpack%20Glance-orange)
![Version](https://img.shields.io/badge/Version-1.1.0-blue)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## 📸 Preview

![Ha Polydash Widget Preview](assets/preview.jpg)

---

## 📥 Download

Pre-compiled APK binaries are available on the [GitHub Releases](https://github.com/mediamind-hass/HaPolydash/releases) page.

---

## Features (v1.1.0)

- **Layout Preset Modes**:
  1. **Classic**: Original layout featuring live camera snapshot (66%), 3 vertical sensor tiles, and 4 action buttons.
  2. **Controls Only (8-Buttons Grid)**: A clean 4x2 grid (2 rows of 4 buttons) with 3D metallic styling and safety hold locks, ideal for spaces without cameras.
  3. **Sensors & Controls (6-Sensors)**: Top half featuring 6 sensor tiles in two columns with MDI icons and gradient progress bars, combined with 4 bottom control buttons.
- **Multi-Widget Support (`appWidgetId`)**:
  - Add multiple independent widget instances to your home screen. Each widget maintains its own tailored layout and entity configuration.
  - Quick settings gear icon (`⚙️`) directly on each widget to open its individual configuration.
- **3 Sensor / 6 Sensor Tiles**:
  - Custom MDI icons with precise variation support (e.g., `door-sliding`, `shield-check`, etc.), bold values, and **10-segment gradient level bars** with dark-to-bright shading.
  - Fully configurable Min/Max ranges and units (`V`, `W`, `kW`, `°C`, `%`, etc.).
- **Action Buttons & Acoustic Feedback**:
  - Interactive toggle buttons with **3D Metallic Emboss & Shadow styling** optimized for Samsung One UI.
  - **Hold-to-Confirm Safety Mode (Anti-accidental activation)**: Double-tap confirmation with acoustic confirmation feedback (DTMF arming tone & TONE_PROP_ACK success chime) and orange warning glow (`#FF9800`).
  - 5-second green/red execution status feedback bar.
- **Configuration & Local Backup (`MainActivity`)**:
  - Configure Server URL, Long-Lived Access Token, layout presets, entities, units, MDI icons, and min/max limits.
  - **JSON Backup & Restore**: Export and import complete widget configurations locally via Storage Access Framework (including layout mode).
- **Android 14+ & One UI Local Network Routing**:
  - Automatically binds process requests to local Wi-Fi/Ethernet networks without failing local cleartext REST API calls.

---

## 🎨 Supported MDI Icons Reference

You can type any standard Home Assistant Material Design Icon name (with or without the `mdi:` prefix) in the configuration screen. Here are the supported categories and mappings:

| Category | MDI Keywords | Rendered Symbol |
| :--- | :--- | :--- |
| **Lighting** | `lightbulb`, `light`, `lamp`, `bulb` | `💡` |
| | `lightbulb-group`, `lightbulb-multiple` | `💡💡` |
| | `lightbulb-off` | `💡🔌` |
| | `ceiling-light` | `🛸` |
| | `desk-lamp`, `floor-lamp` | `🛋️` |
| | `spotlight` | `🔦` |
| | `led` | `🌈` |
| | `string-lights`, `outdoor-lighting` | `🏮` |
| **Doors & Access** | `door`, `door-open`, `door-sliding` | `🚪`, `🚪🔓`, `🚪↔️` |
| | `gate`, `cancello` | `⛩️` |
| | `garage` | `🚗` |
| | `window` | `🪟` |
| **Security & Locks** | `shield`, `security`, `alarm` | `🛡️` (On) / `🛡` (Off) |
| | `shield-check`, `shield-check-outline` | `🛡️✅`, `🛡️☑️` |
| | `lock`, `lock-open`, `lock-unlocked` | `🔒`, `🔓` |
| **Energy & Power** | `battery`, `battery-charging` | `🔋`, `⚡🔋` |
| | `solar`, `sun` | `☀️` |
| | `power`, `flash`, `transmission-tower` | `⚡` |
| | `switch`, `toggle` | `🎚️` |
| | `plug`, `outlet`, `socket` | `🔌` |
| **Climate & Environment**| `thermometer`, `temp` | `🌡️` |
| | `fire`, `heat`, `heater`, `radiator` | `🔥` |
| | `water`, `drop` | `💧` |
| | `fan`, `vent` | `🌀` |
| **Smart Home & Tech** | `home`, `house` | `🏠` |
| | `camera`, `cctv` | `📷` |
| | `wifi`, `router` | `🛜` |
| | `tv`, `television` | `📺` |
| | `sofa`, `couch` | `🛋️` |
| | `bed` | `🛏️` |
| | `music`, `speaker`, `audio` | `🎵` |

---

## Tech Stack

- **UI**: Jetpack Compose (App Settings) & Jetpack Glance (Home Screen Widget)
- **Networking**: OkHttp (Home Assistant REST API `/api/states`, `/api/services`, `/api/camera_proxy`)
- **Persistence**: SharedPreferences (`HaPreferences` with per-instance `appWidgetId` indexing) & Storage Access Framework
- **Asynchronous Flow**: Kotlin Coroutines (`async` parallel fetching)

---

## Setup & Usage

1. Open the **Ha Polydash** app on your Android device.
2. Enter your **Home Assistant Server URL** (e.g., `http://192.168.1.100:8123` or Nabu Casa URL).
3. Paste a **Long-Lived Access Token** (generated from your HA Profile -> Security -> Long-Lived Access Tokens).
4. Choose your preferred **Layout Preset** (Classic, 8-Buttons, or 6-Sensors) and configure entities/icons.
5. Tap **Save & Verify Connection**.
6. Add the **Ha Polydash** widget to your Home Screen! (Use the `⚙️` gear on any widget instance to reconfigure it individually).

---

## License

MIT License

---

## ⚠️ Disclaimer & Limitation of Liability

This software and its pre-compiled APK binaries are provided **"AS IS"**, without warranty of any kind, express or implied. The user is solely responsible for securing their Home Assistant tokens, network connections, and physical access devices (gates, doors, alarms). The author is not responsible for unintended activations, security breaches, or damages resulting from the use of this software.
