<div align="center">

<h1>⚡ M3 LAUNCHER // v2.0</h1>
<p><b>Ultra-Light • Hi-Tech • Native-Speed Android Home Experience</b></p>

<p>
  <img src="https://img.shields.io/badge/RELEASE-v2.0-00E5FF?style=for-the-badge&labelColor=0B0F17" alt="Release v2.0">
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-00E676?style=for-the-badge&logo=android&logoColor=0B0F17&labelColor=0B0F17" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/KOTLIN-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=0B0F17" alt="Kotlin 100%">
  <img src="https://img.shields.io/badge/ANDROIDX-ZERO-38BDF8?style=for-the-badge&labelColor=0B0F17" alt="Zero AndroidX">
</p>

<p>
  <a href="https://github.com/madh3swaran/M3-Launcher/actions"><img src="https://img.shields.io/github/actions/workflow/status/madh3swaran/M3-Launcher/build.yml?style=flat-square&logo=githubactions&logoColor=white&label=CI%20BUILD&labelColor=0D1117" alt="Build"></a>
  <a href="https://github.com/madh3swaran/M3-Launcher/releases"><img src="https://img.shields.io/badge/version-2.0-00E5FF?style=flat-square&labelColor=0D1117" alt="Version 2.0"></a>
  <img src="https://img.shields.io/badge/minSdk-26-3B82F6?style=flat-square&labelColor=0D1117" alt="minSdk 26">
  <img src="https://img.shields.io/badge/targetSdk-34-6366F1?style=flat-square&labelColor=0D1117" alt="targetSdk 34">
</p>

<p>
  <a href="#-interface-showcase">Showcase</a> •
  <a href="#-whats-new-in-v20">v2.0 Changelog</a> •
  <a href="#-core-architecture">Architecture</a> •
  <a href="#-feature-matrix">Features</a> •
  <a href="#-build-from-source">Build</a>
</p>

</div>

---

## ⚡ Overview

**M3 Launcher v2.0** is a precision-engineered, ultra-lightweight Android launcher built purely on native Android Framework APIs. Designed for fluid spring physics, effortless customization, and Play-Protect-clean security — with **zero AndroidX**, **zero bloat**, and **sub-150 KB** footprint.

---

## 🖥 Interface Showcase

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/home.jpg" alt="Home Screen" width="100%"><br>
      <sub><b>01 // HOME WORKSPACE</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/app-drawer.jpg" alt="App Drawer" width="100%"><br>
      <sub><b>02 // SPRING APP DRAWER</b></sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/home-settings.jpg" alt="Home Settings" width="100%"><br>
      <sub><b>03 // ROUNDED SETTINGS UI</b></sub>
    </td>
  </tr>
</table>

---

## 🚀 What's New in v2.0

- **Unique Modern App Icon** — Geometric M3 prism emblem with adaptive & Material You monochrome support
- **Light, Dark & Transparent Themes** — Switch seamlessly between Light, Dark, and glassmorphic wallpaper-backed Transparent modes in **Home settings**
- **Rounded Settings UI** — Smooth `22dp` rounded option cards across every settings screen
- **Fluent Recent App Switching** — Bottom-edge gesture guard prevents app-drawer conflicts on any device (Pixel, OneUI, HyperOS, AOSP)
- **GitHub Release Sync** — Check for new releases directly from **Updates** via GitHub Releases API without Play-Protect-flagged installer permissions
- **About & Source Integration** — Displays `Version 2.0`, `com.madh3swaran.launcher`, and direct GitHub source links

---

## 🧠 Core Architecture

| Spec | Implementation |
| :--- | :--- |
| **Release** | `v2.0` |
| **Package ID** | `com.madh3swaran.launcher` |
| **Language** | `100% Kotlin` • Pure `android.view.*` • Custom Spring Physics |
| **UI Themes** | `Light` • `Dark` • `Transparent` (Glassmorphic Wallpaper) |
| **Security** | Play-Protect Clean • Zero `REQUEST_INSTALL_PACKAGES` • Zero Trackers |
| **Compatibility** | Android `8.0` (API 26) → Android `14+` (API 34) |

---

## ⚙️ Feature Matrix

<table>
<tr>
<td valign="top" width="50%">

### 🏠 Home Workspace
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

### 🎨 Visual & Theme Engine
- **Light / Dark / Transparent** settings themes
- Custom icon pack & Material themed icon support
- Notification dots via `NotificationListenerService`
- Granular icon scale, label & refresh-rate controls

</td>
<td valign="top" width="50%">

### ⚡ Gestures & Navigation
- Fluent system Recents gesture compatibility on all devices
- Double-tap to sleep (`LockService`)
- Shake gestures & shake-to-reorganize workspace
- Swipe-down notification shade expansion

</td>
</tr>
</table>

---

## 📥 Installation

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

<sub><b>M3 Launcher v2.0</b> • Built by <a href="https://github.com/madh3swaran">madh3swaran</a></sub>

</div>
