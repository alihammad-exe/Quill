<div align="center">

# Quill

<p>
  <a href="https://github.com/alihammad-exe/Quill/releases/latest">
    <img src="https://img.shields.io/badge/RELEASE-v1.0.4-0078D4?style=for-the-badge" alt="Release v1.0.4" />
  </a>
  <img src="https://img.shields.io/badge/ANDROID-7.0%2B%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/KOTLIN-JETPACK%20COMPOSE-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Jetpack Compose" />
  <img src="https://img.shields.io/badge/PRIVACY-100%25%20OFFLINE-2E7D32?style=for-the-badge" alt="100% Offline" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/LICENSE-MIT-65A30D?style=for-the-badge" alt="MIT License" />
  </a>
</p>

<p>
  <a href="https://github.com/alihammad-exe/Quill/releases/latest">
    <img src="https://img.shields.io/badge/APK-Download%20Latest-1B5E20?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
  <a href="https://alihammad-exe.github.io/">
    <img src="https://img.shields.io/badge/MAKER-Ali%20Hammad-111827?style=for-the-badge" alt="Maker: Ali Hammad" />
  </a>
</p>

<p>
  A clean, fast, offline-first PDF reader, scanner, and document toolkit for Android built with Kotlin and Jetpack Compose.
</p>

</div>

---

Hey! I'm **[Ali Hammad](https://alihammad-exe.github.io/)**, and this is **Quill** (`com.alihammad.quill`).

Most PDF apps on Android are bloated with ads, subscriptions, or cloud sign-ins just to read, merge, or scan a document. I wanted something lightweight, fast, and completely offline—where every PDF you create or edit is saved straight to your **`Downloads/Quill/`** folder.

---

## Download & Install

You don't need to compile anything to try it out:
1. Go to the [**Releases**](https://github.com/alihammad-exe/Quill/releases) page.
2. Download **`app-debug.apk`** from the latest release.
3. Open it on your Android device (**Android 7.0 / API 24+**). Allow **Install unknown apps** if Android asks.

---

## Features & Tabs

| Tab | What It Does |
| :--- | :--- |
| **Home** | Quick actions for **Import**, **Images to PDF**, and **Scan**, plus your **Recent Documents** list. |
| **Files** | Browse, manage, and open your imported and generated documents. |
| **Tools** | **Merge PDFs**, **Split PDF**, **Images to PDF**, **Blank PDF**, **Compress PDF**, and **Scan to PDF**. All outputs save directly to `Downloads/Quill/`. |
| **Settings** | Switch themes (**System**, **Light**, **Dark**) and configure app preferences. |

### PDF Reader Highlights
- **Swipe or Scroll:** Swipe left/right between pages, or toggle **Scroll mode** in the top bar for continuous vertical scrolling.
- **Pinch-to-Zoom & Double-Tap:** Zoom in/out smoothly without fighting page swipes.
- **Bookmarks & Progress:** Automatically remembers your last read page and lets you bookmark pages.

---

## Core Architecture (Under the Hood)

```text
app/src/main/java/com/agon/app/
├── MainActivity.kt              # Splash animation, bottom navigation & NavHost
├── data/
│   ├── DocumentRepository.kt    # PdfRenderer helpers & MediaStore Downloads/Quill export
│   ├── Models.kt                # DocumentFormat, RecentDocument, PdfPageInfo, ThemeMode
│   └── PreferencesManager.kt    # DataStore preferences, reading progress & bookmarks
├── viewmodel/
│   ├── HomeViewModel.kt         # Recent documents & import handling
│   ├── FilesViewModel.kt        # File browsing & management
│   ├── ReaderViewModel.kt       # PDF page rendering & bookmark state
│   ├── ToolsViewModel.kt        # Merge, Split, Images to PDF, Blank PDF & Compress
│   └── SettingsViewModel.kt     # Theme & app settings
└── ui/screens/
    ├── HomeScreen.kt
    ├── FilesScreen.kt
    ├── ToolsScreen.kt
    ├── ToolDetailScreens.kt
    ├── ScanToPdfScreen.kt       # Camera capture-to-PDF workflow
    ├── PdfReaderScreen.kt       # Swipe & vertical scroll PDF viewer
    └── SettingsScreen.kt
```

---

## Build from Source

```bash
git clone https://github.com/alihammad-exe/Quill.git
cd Quill
./gradlew assembleDebug
```

The APK is built at `app/build/outputs/apk/debug/app-debug.apk`.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
