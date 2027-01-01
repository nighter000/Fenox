package com.local.filemanager

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Home : NavKey

@Serializable data class Browser(val path: String? = null, val analyze: Boolean = false) : NavKey

@Serializable data object Analysis : NavKey

/** Media category grid. [kind] is a [com.local.filemanager.data.MediaKind] name: Image / Audio / Video. */
@Serializable data class Media(val kind: String) : NavKey

/** Recently added/modified files grouped by date, with a Clear button. */
@Serializable data object NewFiles : NavKey

/** Local recycle bin where deleted items can be restored or emptied forever. */
@Serializable data object RecycleBin : NavKey

/** Settings: appearance (manual light/dark theme), transitions, language entry and about. */
@Serializable data object Settings : NavKey

/** Separate "Languages and input" menu for choosing the app display language. */
@Serializable data object LanguageSettings : NavKey

/** Separate "Customization" menu for icons, transitions, and custom folder color. */
@Serializable data object CustomizationSettings : NavKey

/** Cloud locations screen with Add Cloud picker (WebDAV + Android SAF providers). */
@Serializable data object Cloud : NavKey

/** Browser for a connected cloud account identified by [accountId]. */
@Serializable data class CloudBrowser(val accountId: String) : NavKey

/** Built-in video player. [uri] is a content:// or file:// URI; [title] is the display name. */
@Serializable data class VideoPlayer(val uri: String, val title: String? = null) : NavKey

/** Built-in audio player (plays in the background through PlaybackService). */
@Serializable data object AudioPlayer : NavKey

/** Built-in full-screen image viewer. [path] is an absolute file path; [title] is the display name. */
@Serializable data class PhotoViewer(val path: String, val title: String? = null) : NavKey
