<div align="center">

<img src="screenshots/app-icon.png" width="104" alt="GlassVault Icon" />

# GlassVault.

**A native Android local storage manager built with Kotlin & Jetpack Compose — featuring a Liquid Glass UI, physics-driven spring animations, and 100% offline privacy.**

![Android](https://img.shields.io/badge/Android-5.0%2B%20(API%2021–35)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Material 3](https://img.shields.io/badge/UI-Material%203%20%2B%20Liquid%20Glass-1F2937?style=flat-square)
![Privacy](https://img.shields.io/badge/Privacy-100%25%20Local--Only-111827?style=flat-square)

[Download APK (GitHub Actions)](https://github.com/Tarunbuilds0151/GlassVault/actions) • [Features](#-features) • [Screenshots](#-screenshots) • [Build Locally](#-build-locally)

</div>

---

## Screenshots

<table>
  <tr>
    <td align="center" width="20%">
      <img src="screenshots/home.jpg" alt="Home Screen" width="190" /><br />
      <sub><b>Home</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="screenshots/storage.jpg" alt="Storage & Clean Screen" width="190" /><br />
      <sub><b>Storage Bin</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="screenshots/folders.jpg" alt="All Files Browser" width="190" /><br />
      <sub><b>All Files</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="screenshots/search.jpg" alt="Live Search" width="190" /><br />
      <sub><b>Live Search</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="screenshots/settings.jpg" alt="Settings" width="190" /><br />
      <sub><b>Settings</b></sub>
    </td>
  </tr>
</table>

---

## Features

### Liquid Glass UI & Fluid Motion
- **Floating Split Dock:** Frosted glass capsule with a sliding liquid-droplet active tab indicator (supports drag-to-scrub), scroll-reactive compaction, and a detached `+` button to create new folders.
- **Spring Physics (`MotionSystem.kt`):** Interruptible spring transitions, tactile surface-tension droplet press feedback with haptics, staggered glass reveals, and elastic rubber-banding on sheets.
- **API-Aware Glass Blur:** Uses hardware `RenderEffect` blur on static glass surfaces for Android 12+ (API 31+) with layered translucent gradients and specular rims for API 21–30. Respects system reduced-motion preferences.
- **Collapsible Search Headers:** Smoothly hides search bars when scrolling down and reveals them immediately on scroll up or focus.

### Storage Analysis & Cleaning
- **Real Device Telemetry:** Powered by `StatFs`, `MediaStore`, and asynchronous `Dispatchers.IO` directory scanning with cached `StateFlow` updates and shimmer placeholders.
- **3D Glass Storage Bin ↔ Ring Chart:** Interactive custom `Canvas` bin filled with dual overlapping sine-wave liquid layers and spring slosh physics. Drag vertically or toggle between **Bin** and **Chart** views.
- **Safe Junk Cleaner:** Scans reclaimable app cache, empty directories, `.tmp`, `.log`, `.bak`, and 0-byte residual files, showing exact counts and size in a confirmation sheet before deleting.

### File Explorer & Built-In Media Viewers
- **Full Directory Browser:** Interactive horizontal breadcrumbs, **Name / Date / Size** sorting, **List / Grid** morph toggle, pull-to-refresh, hidden files toggle, and category filters (`Photos`, `Videos`, `Documents`, `Audio / Other`, `Cache`).
- **Long-Press Multi-Select & Batch Delete:** Long-press any file, photo, or folder to enter selection mode with checkmark badges, highlight borders, `Back` exit, **Select All**, and a floating frosted-glass action bar with delete confirmation.
- **External File Chooser:** Opens documents, PDFs, Office files, archives, APKs, and audio via `FileProvider` and Android's native `ACTION_VIEW` chooser.
- **Built-In Photo Viewer:** Edge-to-edge swipeable `HorizontalPager` with pinch/double-tap zoom, pan, Share, Info sheet, and momentum drag-to-dismiss.
- **Built-In Video Player:** Powered by **Media3 ExoPlayer** with custom auto-hiding frosted controls, ±10s seek, mute toggle, scrubber, and vertical drag-to-dismiss.
- **Fast Downsampled Thumbnails:** Singleton Coil `ImageLoader` (`25%` memory cache, `50 MB` disk cache, `crossfade(150)`) loading `MediaStore` URIs with `File` fallback at `256×256` resolution.

### Personalization (Persistent)
- **Themes:** **Titanium Grey** (`Grey`), **Monochromatic Dark** (`Mono`), or **System** with dynamic status/navigation bar contrast and animated palette transitions.
- **Accent Style:** Switch instantly between **With Colors** (sky azure, indigo, vivid purple, coral red, warm amber) and **Without Colors** (pure grayscale/monochrome stepped scale).
- **6 Bundled Fonts (Offline):** **SF Pro Text** *(default)*, **Inter**, **Plus Jakarta Sans**, **Outfit**, **Nunito**, and **System Default** — all rendered locally in `res/font/` with live preview in the Settings font picker sheet.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin (JVM 17) |
| **UI** | Jetpack Compose, Material 3, Compose Navigation, Material Icons Extended |
| **Architecture** | Lightweight single-module MVVM (`AndroidViewModel` + `StateFlow` + Coroutines `Dispatchers.IO`) |
| **Media & Images** | Coil (`coil-compose`, `coil-video`), AndroidX Media3 (`exoplayer`, `ui`) |
| **Storage APIs** | `StatFs`, `MediaStore`, `FileProvider`, `MediaScannerConnection` |
| **Compatibility** | `minSdk = 21` (Android 5.0) • `compileSdk / targetSdk = 35` |
| **CI/CD** | GitHub Actions (`build-apk.yml`) building `app-debug.apk` on every push to `main` |

---

## Project Structure

```text
app/src/main/java/com/glassvault/app/
├── GlassVaultApplication.kt       # Singleton Coil ImageLoader (memory + disk cache)
├── MainActivity.kt                # Edge-to-edge setup & runtime storage permission flow
├── data/
│   └── StorageRepository.kt       # StatFs, MediaStore, filesystem scan, junk cleaner & FileProvider
├── model/
│   └── StorageModels.kt           # Immutable UI models, ThemeMode, AppSettings, VaultFile
├── util/
│   └── Formatters.kt              # Byte/date formatting & MIME/media helpers
└── ui/
    ├── GlassVaultApp.kt           # NavHost transitions, dock, SelectionActionBar & media overlays
    ├── StorageViewModel.kt        # Cached StateFlow state, preferences & batch delete
    ├── components/
    │   └── FileDialogsAndSheets.kt # Permission gate, action sheets, rename/delete/details dialogs
    ├── screens/
    │   ├── HomeScreen.kt          # Hero space card, 3D folder grid, top 5 recent files & live search
    │   ├── FoldersScreen.kt       # Directory explorer, breadcrumbs, sorting & grid/list morph
    │   ├── CleanScreen.kt         # Interactive 3D liquid storage bin ↔ ring chart & category list
    │   ├── SettingsScreen.kt      # Theme, Accent Style, 6-font picker sheet & toggles
    │   ├── PhotoViewerScreen.kt   # Pinch/double-tap zoom gallery with drag-to-dismiss
    │   └── VideoPlayerScreen.kt   # Media3 ExoPlayer with frosted glass controls
    └── theme/
        ├── Theme.kt               # Titanium Grey / Monochromatic Dark palettes & accent toggle
        ├── Type.kt                # 6 bundled offline AppFont families & M3 typography builder
        ├── MotionSystem.kt        # Spring tokens, droplet press, staggered reveal & rubber-banding
        └── GlassComponents.kt     # FloatingLiquidDock, 3D folder cards, search bar & file tiles
```

---

## Download APK

Prebuilt debug APKs are compiled automatically by GitHub Actions on every push to `main`:

1. Open **[GitHub Actions](https://github.com/Tarunbuilds0151/GlassVault/actions)**.
2. Select the latest successful **Build GlassVault APK** workflow run.
3. Download **`GlassVault-debug-apk`** from the **Artifacts** section, extract `app-debug.apk`, and install it on your Android device.

---

## Build Locally

**Prerequisites:** JDK 17+ (CI uses JDK 21) and Android SDK 35.

```bash
git clone https://github.com/Tarunbuilds0151/GlassVault.git
cd GlassVault
./gradlew assembleDebug
```

The generated APK will be at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Permissions & Privacy

- **Android 11+ (API 30+):** Requests `MANAGE_EXTERNAL_STORAGE` (`ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`) to browse and manage local files across internal storage.
- **Android 5.0–10 (API 21–29):** Falls back to `READ_EXTERNAL_STORAGE` and `WRITE_EXTERNAL_STORAGE`.
- **100% Local-Only:** No `INTERNET` permission, no analytics, no telemetry, and no cloud sync. All operations execute on-device.

---

## Author

**Tarun Kumar** — [@Tarunbuilds0151](https://github.com/Tarunbuilds0151)