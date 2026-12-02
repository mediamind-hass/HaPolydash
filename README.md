# Ha Polydash 🏠

An Android App & Home Screen Widget (built with **Jetpack Compose** & **Jetpack Glance**) for controlling and monitoring **Home Assistant** in a single unified dashboard block.

![Android](https://img.shields.io/badge/Platform-Android-green)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue)
![Jetpack Glance](https://img.shields.io/badge/UI-Jetpack%20Glance-orange)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## 📸 Preview

![Ha Polydash Widget Preview](assets/widget_preview.png)

---

## 📥 Download

Pre-compiled APK binaries are available on the [GitHub Releases](https://github.com/mediamind-hass/HaPolydash/releases) page.

---

## Features

- **Live Camera Snapshot (66% Width x 66% Height)**:
  - Fetches live camera frames via Home Assistant REST API with one-tap refresh button 🔄.
- **3 Sensor Tiles (33% Width x 66% Height)**:
  - Stacked vertically on 3 lines with custom MDI icons, bold values, and 10-segment gradient level bars (Solar, Grid, Battery).
  - Fully configurable Min/Max ranges and units (`V`, `W`, `kW`, `°C`, `%`, etc.).
- **4 Action Buttons (100% Width x 33% Height)**:
  - Interactive toggle buttons at the bottom for relays, switches, lights, or scenes.
  - 3D Emboss & Shadow metallic styling with grayscale OFF state and vibrant ON accent color.
- **Configuration Screen (`MainActivity`)**:
  - Configure Server URL, Long-Lived Access Token, Camera Entity ID, 3 Sensor Entity IDs, Units, Min/Max limits, MDI Icons, and 4 Button Entity IDs & Icons.
  - Test connection directly from the app.
- **Android 14+ & One UI Local Network Routing**:
  - Automatically binds process requests to local Wi-Fi/Ethernet networks without failing local cleartext REST API calls.

---

## Tech Stack

- **UI**: Jetpack Compose (App Settings) & Jetpack Glance (Home Screen Widget)
- **Networking**: OkHttp (Home Assistant REST API `/api/states`, `/api/services`, `/api/camera_proxy`)
- **Persistence**: SharedPreferences (`HaPreferences`)
- **Asynchronous Flow**: Kotlin Coroutines (`async` parallel fetching)

---

## Setup & Usage

1. Open the **Ha Polydash** app on your Android device.
2. Enter your **Home Assistant Server URL** (e.g., `http://192.168.1.100:8123` or Nabu Casa URL).
3. Paste a **Long-Lived Access Token** (generated from your HA Profile -> Security -> Long-Lived Access Tokens).
4. Configure Entity IDs, MDI Icons, and sensor ranges for Camera, 3 Sensors, and 4 Buttons.
5. Tap **Save & Verify Connection**.
6. Add the **Ha Polydash** 4x2 widget to your Home Screen!

---

## License

MIT License

---

## ⚠️ Disclaimer & Limitation of Liability

This software and its pre-compiled APK binaries are provided **"AS IS"**, without warranty of any kind, express or implied. The user is solely responsible for securing their Home Assistant tokens, network connections, and physical access devices (gates, doors, alarms). The author is not responsible for unintended activations, security breaches, or damages resulting from the use of this software.
