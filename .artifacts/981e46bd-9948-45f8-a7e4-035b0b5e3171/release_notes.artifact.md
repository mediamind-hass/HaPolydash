# 🏠 Ha Polydash v1.0.0

A modern, high-performance Home Assistant composite widget for Android built with Jetpack Glance. Designed specifically for tablets, wall-mounted displays, and mobile devices (fully optimized for Android 14+ and Samsung One UI local networking).

---

## ✨ Key Features

- **Live Camera Snapshot**: Display live camera streams or snapshots directly on your widget with a one-tap refresh button.
- **3 Color-Coded Sensor Tiles**:
  - **Solar** (0W - 3000W) with green 10-segment gradient level bar.
  - **Grid** (3W - 3000W) with red 10-segment gradient level bar.
  - **Battery** (48V - 56V) with orange 10-segment gradient level bar.
  - *Fully configurable Min/Max range and MDI icons for each sensor.*
- **4 Action Buttons**:
  - Control switches, lights, gates, and security systems.
  - **3D Emboss & Shadow styling** matching Home Assistant design system.
  - **Grayscale styling** when `OFF` and vibrant accent colors when `ON`.
- **Android 14+ & One UI Local Network Routing**:
  - Binds process requests directly to local Wi-Fi/Ethernet without dropping to cellular/failing local cleartext REST API calls.
- **Robust Optimistic State Synchronization**:
  - 3.5-second grace period preventing delayed Home Assistant REST API responses from overwriting local user actions.
- **Full In-App Configuration**:
  - Easily configure server URL, Long-Lived Access Token, camera entity, sensor units, custom min/max values, and standard **MDI Icons** (`mdi:...`) directly from the settings screen.

---

## 📥 Installation & Download

1. Download the `app-debug.apk` (or release APK) from the **Assets** below.
2. Install the APK on your Android device or tablet.
3. Add the **Ha Polydash** widget to your home screen or lock screen.
4. Open the app to configure your Home Assistant URL, Long-Lived Access Token, and entity mappings.

---

## 🛠️ Configuration Guide

- **Server URL**: `http://<your-home-assistant-ip>:8123`
- **Access Token**: Generate a *Long-Lived Access Token* from your Home Assistant profile page.
- **MDI Icons**: Enter standard Home Assistant icon names (e.g., `mdi:gate`, `mdi:solar-power`, `mdi:battery`, `mdi:lightbulb`, `mdi:door-open`, `mdi:shield-check`).
