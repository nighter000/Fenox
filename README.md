# Fenox
Lightweight FOSS file manager for Android. No trackers, no internet permission.
# Fenox 

A lightweight, open-source file manager for Android. No ads, no trackers, no internet permission.

> **Beta.** Back up anything important before moving or deleting files with it.

## Features

- Home dashboard with storage usage and file categories
- Folder browser with search, sort and breadcrumbs
- Multi-select: copy, cut, paste, rename, delete, share, open with
- Compress to ZIP, file properties, bookmarks
- Storage analysis and large file finder
- Image, video and audio galleries
- Light and dark themes
- Faded or instant screen transitions

## Known issues

- Built-in video playback is still broken
- Cloud, Remote Storage and Network Access are placeholders
- Testing on older Android versions is still needed

## Privacy

Fenox does not request the `INTERNET` permission and includes no analytics.

| Permission | Why |
|---|---|
| All files access / storage | Browsing and managing your files |
| Query all packages | Listing installed apps and their sizes |

## Requirements

Android 7.0 (API 24) or newer.

## Install

Download the APK from the [Releases](https://github.com/nighter000/fenox/releases) page.

## Build

You need JDK 17 and the Android SDK (API 37).

```bash
git clone https://github.com/nighter000/fenox.git
cd fenox
./gradlew assembleDebug    # Windows: .\gradlew.bat assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

## About

Made by Nighter. Built with Kotlin and Jetpack Compose, with heavy AI assistance.

Bug reports and pull requests are welcome.

## License

[Apache License 2.0](LICENSE)
