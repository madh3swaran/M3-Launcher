<div align="center">

<h1>⚡ M3 LAUNCHER // v1.0</h1>
<p><b>Next-Gen Minimalist Android Home Experience — Release 1.0</b></p>

<p>
  <img src="https://img.shields.io/badge/RELEASE-v1.0-00E5FF?style=for-the-badge&labelColor=0B0F17" alt="Release v1.0">
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-00E676?style=for-the-badge&logo=android&logoColor=0B0F17&labelColor=0B0F17" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/KOTLIN-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=0B0F17" alt="Kotlin 100%">
  <img src="https://img.shields.io/badge/CORE-ZERO%20BLOAT-F59E0B?style=for-the-badge&labelColor=0B0F17" alt="Zero Bloat">
</p>

<p>
  <img src="https://img.shields.io/badge/version-1.0.0-00E5FF?style=flat-square&labelColor=0D1117" alt="Version 1.0.0">
  <img src="https://img.shields.io/badge/minSdk-26-3B82F6?style=flat-square&labelColor=0D1117" alt="minSdk 26">
  <img src="https://img.shields.io/badge/targetSdk-34-6366F1?style=flat-square&labelColor=0D1117" alt="targetSdk 34">
  <img src="https://img.shields.io/badge/Network-OFFLINE-22C55E?style=flat-square&labelColor=0D1117" alt="Offline">
</p>

</div>

---

## ⚡ Overview

**M3 Launcher v1.0** is a precision-engineered, ultra-lightweight Android launcher built purely on native Android Framework APIs. Designed for speed, fluid spring physics, and complete privacy — with **zero AndroidX**, **zero background trackers**, and **zero network permissions**.

---

## 🧠 System Specs

| Module | Specification |
| :--- | :--- |
| **Release** | `v1.0` (Initial Release) |
| **Package** | `com.madh3swaran.launcher` |
| **Engine** | `100% Kotlin` • Pure `android.view.*` • Custom Spring Physics |
| **Footprint** | `~109 KB` R8-optimized release APK |
| **Security** | Offline-first • Zero `INTERNET` • Zero `REQUEST_INSTALL_PACKAGES` |
| **Compatibility** | Android `8.0` (API 26) → Android `14+` (API 34) |

---

## ⚙️ Core Capabilities

<table>
<tr>
<td valign="top" width="50%">

### 🖥 Home Workspace
- Free-form icon & widget grid placement
- Live 4-icon folders with custom labels
- Spring-animated page dots & drag-to-page preview
- Translucent dock with opacity slider & search pill
- Wallpaper scroll, zoom, parallax & workspace lock

</td>
<td valign="top" width="50%">

### 🚀 App Drawer & Quickspace
- Fluid spring-physics drawer with instant search
- Custom grid matrix (`3–8` cols, `Auto / 4–12` rows)
- Fast-scroll thumb & adjustable backdrop opacity
- Hidden & credential-locked App Vault
- Quickspace `At A Glance` date, wellness & Now Playing

</td>
</tr>
<tr>
<td valign="top" width="50%">

### 🎨 Visual & Icon Engine
- Custom icon pack & Material themed icon support
- Notification dots via `NotificationListenerService`
- Granular icon scale, label & refresh-rate controls

</td>
<td valign="top" width="50%">

### ⚡ Gesture Matrix
- Double-tap to sleep (`LockService`)
- Shake gestures & shake-to-reorganize workspace
- Swipe-down notification shade expansion

</td>
</tr>
</table>

---

## 📥 Installation (v1.0)

1. Download **`M3-Launcher-release.apk`** from [**Releases**](https://github.com/madh3swaran/M3-Launcher/releases).
2. Install on **Android 8.0+**.
3. Press **Home** and select **M3 Launcher** as your default launcher.
4. *(Optional)* Grant **Notification Access** for dots and **Accessibility** for double-tap to sleep.

---

## 🛠 Build from Source

```bash
git clone https://github.com/madh3swaran/M3-Launcher.git
cd M3-Launcher
./gradlew assembleRelease
```

---

<div align="center">

<sub><b>M3 Launcher v1.0</b> • Built by <a href="https://github.com/madh3swaran">madh3swaran</a></sub>

</div>
