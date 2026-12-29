# Fenox, a simple file manager.
<img width="426" height="903" alt="FENOX 1" src="https://github.com/user-attachments/assets/5fa92ab7-babb-4475-a2ad-1de5c2a0859a" />
<img width="431" height="890" alt="FOLDARE NOI" src="https://github.com/user-attachments/assets/ae888f41-7022-498f-8acf-149b0eeedda3" />
<img width="428" height="901" alt="SETARI NOI" src="https://github.com/user-attachments/assets/980d27ba-af95-4620-af9d-9e3450f5e93c" />
<img width="427" height="912" alt="MENIU NOU" src="https://github.com/user-attachments/assets/2448514f-2ee1-4f24-8f66-58a31677f43e" />


A Jetpack Compose file manager for Android, modeled after File Manager+
(`com.alphainventor.filemanager`) — home dashboard, folder browser with
copy / cut / paste, rename, share with and open with, storage analysis,
theme-aware media galleries (Videos / Images / Audio), a manual Light/Dark theme
switch, and built-in video and audio players. Built without Android Studio using
the Android CLI tools + Gradle.

## What works today

- **Home screen** — app bar with hamburger (Settings) and overflow menu
  (Settings, Refresh), 3-column grid of category tiles with polished gradient
  icons (Main storage, Downloads, Storage Analysis, Images, Audio, Video,
  Documents, Apps, New Files, Cloud, Remote Storage, Network Access), live
  storage figures and per-category sizes/counts. Follows the selected theme
  (Light by default).
- **Folder browser** — app bar with search / sort / overflow, breadcrumb bar
  with home icon, folder segments and an "N% used" chip, two-tone folder icons
  with contextual badges (DCIM/Camera, Download, Movies, Music, Pictures,
  Documents, Alarms/Notifications/Ringtones, Applications), and coloured
  rounded-square file-type tiles (image, audio, video, text, spreadsheet,
  presentation, document, archive, APK, other). Tap a folder to enter it;
  system back goes up. Tap a **video** file to play it in the built-in video
  player, or an **audio** file to start the built-in audio player with the
  folder's audio files as the queue. Long-press to start multi-select, tap rows
  to toggle them; the top bar switches to "N selected" with a close button and
  the bottom action bar offers **Copy, Cut, Rename, Share, Open with**. Back
  clears the selection first.
- **File operations** — direct `java.io` operations on internal storage:
  - *Copy / Cut / Paste* — an app-wide clipboard keeps the chosen items while
    you browse to any other folder. When the clipboard is filled, a paste icon
    appears in the browser top bar (plus "Paste here" / "Clear clipboard" in the
    overflow menu). Pasting never overwrites: duplicates get a ` (1)`, ` (2)`, …
    suffix before the extension (folders get it at the end). Copy works
    recursively, Cut moves with rename and falls back to copy + delete; cutting
    into the same folder reports "already here", pasting a folder into itself is
    rejected, and cut items leave the clipboard as they are moved. A thin teal
    progress bar shows while a paste is running, and copy/cut/paste keep running
    even if you leave the folder. Copying into the same folder creates numbered
    copies.
  - *Rename* — dialog with the base name pre-selected (extension kept for
    files, whole name for folders), so typing replaces just the name; validates
    empty/invalid names and existing names ("An item named … already exists")
    inline with Material error colours, and updates the media library.
  - *Share with / Open with* — single files use `ACTION_SEND` / `ACTION_VIEW`,
    several files use `ACTION_SEND_MULTIPLE`, always through the system chooser.
    Files are exposed with temporary read permission through the app's
    non-exported `FileProvider` (never raw `file://` URIs); folders can't be
    shared or opened, and Rename/Open with require a single selection.
  - Copy, paste and rename tell MediaStore about new paths so the Images / Audio
    / Video galleries reflect changes made in the browser.
- **Storage Analysis** — app bar with rescan; cards for:
  - *Main storage* usage bar, free space and category grid (Images, Videos,
    Audio, Documents, Archives, Others) with MORE expanding Apps and APKs;
  - *Large files* — files over 10 MB sorted by size with name, relative path and
    size, expandable list;
  - *Cache files* — app cache totals with a one-tap **Clear** for this app's own
    cache.
- **Videos / Images / Audio** — 3-column bucket grids (cover thumbnail,
  `Name (count)` label and a badge: camera, WhatsApp-style chat, SnapTube play
  or folder) that follow the selected Light/Dark theme. The **Audio** category
  uses the same 3-column grid for both its bucket view and its item view (each
  audio bucket opens as a grid of tiles with duration pills), in Light and Dark.
  Tap a **video** to play it in the built-in video
  player, an **audio** item to play it in the built-in audio player (the
  bucket's items in the displayed order become the queue), or an **image** to
  open it in the system viewer. Breadcrumb bar with home, category glyph and
  bucket name; search, sort (including by item count at bucket level) and
  refresh.
- **Settings** — opened from the Home hamburger or overflow menu. Appearance
  card with Light / Dark choices (with previews): changing the theme applies
  immediately and is remembered across restarts. The app never follows the
  system theme — only this setting decides. About card shows the app name,
  version, **"Made by Nighter"** credit and privacy note.
- **Video player** (AndroidX Media3 ExoPlayer) — full-screen playback with an
  auto-hiding HUD (title, play/pause/replay, seek bar with elapsed/total time),
  double-tap left/right half to jump ±10s (side-anchored hint), vertical swipe
  for brightness (left half) or volume (right half), a rotate button that forces
  landscape/portrait even when system auto-rotate is off, buffering spinner and
  an error message for unplayable files. Immersive: system bars hidden, screen
  kept on, brightness and orientation restored on exit; pauses when the app goes
  to the background.
- **Audio player** (AndroidX Media3 ExoPlayer + `MediaSessionService`) — full
  player screen with album cover (or a themed music-note placeholder), title,
  artist · album, draggable seek bar with elapsed/total time, previous /
  play-pause / next, shuffle and repeat (off → all → one), scrubbing and
  buffering indicator. Playback runs in a foreground media service, so music
  keeps playing in the background and via the system media notification / lock
  screen / MIUI media controls (artwork, title, artist, prev/play-pause/next,
  seek bar). A **mini player** bar sits above the bottom of every screen except
  the full players, with cover, title/artist, play/pause and next; tap it to
  reopen the full player. Audio focus is handled (pauses for other audio, e.g.
  the built-in video player) and pausing when headphones are unplugged is
  respected.
- **Manual theme** — `FmPalette` (light/dark) drives every screen; Light is the
  default. The setting is stored in `SharedPreferences("fm_settings")` and
  exposed as a `StateFlow<ThemeMode>`.
- **Search / sort** in the browser: 6 sort orders (name, date, size), folders
  always first.
- **Permissions** — requests "All files access" (`MANAGE_EXTERNAL_STORAGE`) on
  Android 11+, with a fallback to `READ_EXTERNAL_STORAGE` on older versions. A
  banner on Home appears until access is granted and screens refresh when you
  return to the app. Background audio uses `FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK` and `POST_NOTIFICATIONS` (the media
  notification is exempt from the runtime permission prompt on Android 13+).
- **Privacy** — the app declares **no `INTERNET` permission** and contains no
  analytics, ads or network code; everything runs on-device. The Media3
  libraries add only `ACCESS_NETWORK_STATE` (connectivity status, used by
  ExoPlayer's bandwidth meter) and `WAKE_LOCK` to the merged manifest. Share
  with / Open with hand out temporary read access to single files through the
  non-exported `FileProvider` (`${applicationId}.fileprovider`, limited to
  external storage) only to the app you pick.
- **Languages** — English default, Simplified Chinese (`values-zh-rCN`) matching
  the reference screenshots when the phone language is Chinese.
- **App icon** — teal gradient adaptive icon with an orange folder, white sheet
  and teal download badge (vector layers, plus a monochrome layer for Android 13
  themed icons). Legacy mipmaps are rendered by `icon-src/make-icons.ps1`.

## Project layout

```
app/src/main/kotlin/com/local/filemanager/
  MainActivity.kt             edge-to-edge entry point, collects theme, inits audio bridge
  NavigationKeys.kt           Home / Browser(path) / Analysis / Media(kind) / Settings /
                              VideoPlayer(uri, title) / AudioPlayer nav keys
  Navigation.kt               NavDisplay wiring, ViewModels, mini player
  data/FileRepository.kt      storage stats, directory listing, media + analysis facade,
                              MediaStore rescan after browser file operations
  data/FileOperations.kt      copy / cut clipboard, paste (copy + move), rename helpers
  data/FileSharing.kt         MIME lookup, Share with / Open with chooser intents (FileProvider)
  data/MediaRepository.kt     MediaStore bucket loader (artist/album for Audio)
  data/StorageAnalyzer.kt     recursive storage scan: categories, large files, caches
  data/ThumbnailLoader.kt     LruCache-backed thumbnails/album art/video frames
  data/SettingsStore.kt       persisted theme setting (StateFlow<ThemeMode>)
  playback/AudioTrack.kt      playable track model + MediaStore / browser mapping
  playback/PlaybackService.kt MediaSessionService owning ExoPlayer + MediaSession
  playback/AudioPlayback.kt   app-wide MediaController bridge + AudioPlaybackState
  ui/home/HomeScreen.kt       dashboard grid + permission banner (HomeViewModel.kt)
  ui/browser/                folder list, multi-select, action bar, rename dialog,
                              breadcrumb bar, search/sort (BrowserViewModel.kt)
  ui/analysis/               Storage Analysis cards (AnalysisViewModel.kt)
  ui/media/                  Videos / Images / Audio bucket + item grids (MediaViewModel.kt)
  ui/player/                 video player (+ ViewModel), audio player, mini player,
                              cover art, shared Canvas playback glyphs
  ui/settings/SettingsScreen.kt  Appearance (Light/Dark) + About ("Made by Nighter")
  ui/icons/FmIcons.kt         custom Canvas-drawn icons, badges and glyphs
  ui/icons/FileOpGlyphs.kt    Canvas glyphs for copy, cut, paste, rename, share, open with
  ui/theme/                   light/dark palettes (FmPalette) + Material theme
app/src/main/res/xml/file_paths.xml  FileProvider path (external storage)
app/src/test/kotlin/com/local/filemanager/data/
  FileOperationsTest.kt       JVM tests for copy/cut/paste, collisions, rename, clipboard
  FormattersTest.kt           size / date formatter tests
```

## Build

Requirements already set up on this machine:

- JDK 21 (on PATH)
- Android SDK at `%LOCALAPPDATA%\Android\Sdk` (cmdline-tools `latest`, platform
  `android-37.0`, build-tools 37.0.0, platform-tools) — `local.properties`
  already points Gradle at it.
- Gradle wrapper 9.1.0, AGP 9.0.1, Kotlin 2.3.20, Compose BOM 2026.03.01,
  Navigation 3 1.0.1, Media3 1.11.2 (`media3-exoplayer`, `media3-session`).

From the project root (PowerShell):

```powershell
.\gradlew.bat assembleDebug          # debug APK
.\gradlew.bat testDebugUnitTest     # unit tests (host JVM): FormattersTest, FileOperationsTest
```

Debug APK output: `app\build\outputs\apk\debug\app-debug.apk`

## Install on your phone

1. On the phone: **Settings → About phone → tap Build number 7×**, then in
   **Developer options** enable **USB debugging**.
2. Plug the phone in via USB and accept the RSA prompt, then:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
```

Or copy `app-debug.apk` to the phone and open it (allow "install unknown apps"
for your file manager/browser).

On first launch tap **Grant access** on the Home banner, toggle **Allow access
to manage all files** for File Manager+, then come back — the tiles populate
with real storage stats. Main storage, Downloads and Documents open in the
browser; Storage Analysis runs a full scan; Images, Audio and Video open the
media galleries in whichever theme is selected in Settings (Light by default).

## Roadmap ideas

- More file operations: delete, new folder, select all
- Apps / New files / Cloud / Remote / Network screens
- Archive support (zip extract/create), root access toggle
- Hidden-files toggle, folder-size calculation in the browser
- Lock-screen / Bluetooth artwork and queue editing for the audio player
