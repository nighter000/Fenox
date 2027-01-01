package com.local.filemanager.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

enum class ThemeMode { Light, Dark }

/** Screen transition style. [Instant] skips animations to save CPU on slower devices. */
enum class TransitionMode { Fade, Instant }

/** Home icon pack chosen in Settings: classic Fenox icons or Material You rounded symbols. */
enum class IconStyle { Default, MaterialYou }

/** Display layout for media categories (Images / Audio / Videos). */
enum class MediaViewMode { Grid, List }

/**
 * App display language chosen in Settings. [System] follows the device language;
 * the others override it with their BCP 47 tag.
 */
enum class AppLanguage(val languageTag: String?) {
  System(null),
  English("en"),
  SimplifiedChinese("zh-CN"),
  Romanian("ro"),
  Russian("ru"),
}

/**
 * Local-only user preferences stored in SharedPreferences.
 * The theme is chosen explicitly by the user and never changes on its own.
 */
class SettingsStore private constructor(context: Context) {

  private val prefs = context.applicationContext
    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _themeMode = MutableStateFlow(readThemeMode())
  val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  private val _themeStyle = MutableStateFlow(readThemeStyle())
  val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

  private val _windows98Colors = MutableStateFlow(readWindows98Colors())
  val windows98Colors: StateFlow<Map<Windows98ColorPart, Int>> = _windows98Colors.asStateFlow()

  private val _transitionMode = MutableStateFlow(readTransitionMode())
  val transitionMode: StateFlow<TransitionMode> = _transitionMode.asStateFlow()

  private val _appLanguage = MutableStateFlow(readAppLanguage())
  /** Language override picked in Settings; System follows the device language. */
  val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

  private val _mediaGridColumns = MutableStateFlow(readGridColumns())
  /** Number of columns used by the Videos and Audio category grids (2–4). */
  val mediaGridColumns: StateFlow<Int> = _mediaGridColumns.asStateFlow()

  private val _mediaViewModes = MutableStateFlow(readMediaViewModes())
  /** Preferred Grid/List view mode per media category. Audio defaults to List. */
  val mediaViewModes: StateFlow<Map<MediaKind, MediaViewMode>> = _mediaViewModes.asStateFlow()

  private val _iconStyle = MutableStateFlow(readIconStyle())
  /** Icon pack displayed on Home category tiles. */
  val iconStyle: StateFlow<IconStyle> = _iconStyle.asStateFlow()

  private val _folderColorArgb = MutableStateFlow(readFolderColorArgb())
  /** Custom folder color as opaque ARGB (0xFFRRGGBB), or null for default amber. */
  val folderColorArgb: StateFlow<Int?> = _folderColorArgb.asStateFlow()

  private val _materialYouColors = MutableStateFlow(readMaterialYouColors())
  /** When true, the whole app adopts Material You (M3 dynamic wallpaper) colors on Android 12+. */
  val materialYouColors: StateFlow<Boolean> = _materialYouColors.asStateFlow()

  private val _bookmarks = MutableStateFlow(readBookmarks())
  /** Folder paths bookmarked by the user, newest first. */
  val bookmarks: StateFlow<List<String>> = _bookmarks.asStateFlow()

  private val _newFilesClearedAtMs = MutableStateFlow(readNewFilesClearedAtMs())
  /** Epoch millis when the user last cleared the New Files list (0 = never). */
  val newFilesClearedAtMs: StateFlow<Long> = _newFilesClearedAtMs.asStateFlow()

  fun setThemeMode(mode: ThemeMode) {
    if (_themeMode.value == mode) return
    prefs.edit().putString(KEY_THEME, mode.name).apply()
    _themeMode.value = mode
  }

  fun setThemeStyle(style: AppThemeStyle) {
    if (_themeStyle.value == style) return
    prefs.edit().putString(KEY_THEME_STYLE, style.name).apply()
    _themeStyle.value = style
  }

  fun setWindows98Color(part: Windows98ColorPart, argb: Int?) {
    val normalized = argb?.or(0xFF000000.toInt())
    val current = _windows98Colors.value
    if (current[part] == normalized || (normalized == null && part !in current)) return
    val updated = if (normalized == null) current - part else current + (part to normalized)
    val editor = prefs.edit()
    if (normalized == null) {
      editor.remove(windows98ColorKey(part))
    } else {
      editor.putInt(windows98ColorKey(part), normalized)
    }
    editor.apply()
    _windows98Colors.value = updated
  }

  fun resetWindows98Colors() {
    if (_windows98Colors.value.isEmpty()) return
    val editor = prefs.edit()
    Windows98ColorPart.entries.forEach { editor.remove(windows98ColorKey(it)) }
    editor.apply()
    _windows98Colors.value = emptyMap()
  }

  fun setTransitionMode(mode: TransitionMode) {
    if (_transitionMode.value == mode) return
    prefs.edit().putString(KEY_TRANSITION, mode.name).apply()
    _transitionMode.value = mode
  }

  fun setAppLanguage(language: AppLanguage) {
    if (_appLanguage.value == language) return
    prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    _appLanguage.value = language
  }

  fun setMediaGridColumns(columns: Int) {
    val clamped = columns.coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS)
    if (_mediaGridColumns.value == clamped) return
    prefs.edit().putInt(KEY_GRID_COLUMNS, clamped).apply()
    _mediaGridColumns.value = clamped
  }

  fun mediaViewMode(kind: MediaKind): MediaViewMode =
    _mediaViewModes.value[kind] ?: defaultViewMode(kind)

  fun setMediaViewMode(kind: MediaKind, mode: MediaViewMode) {
    val current = _mediaViewModes.value
    if (current[kind] == mode) return
    prefs.edit().putString(viewModeKey(kind), mode.name).apply()
    _mediaViewModes.value = current + (kind to mode)
  }

  fun setIconStyle(style: IconStyle) {
    if (_iconStyle.value == style) return
    prefs.edit().putString(KEY_ICON_STYLE, style.name).apply()
    _iconStyle.value = style
  }

  fun setFolderColorArgb(argb: Int?) {
    val normalized = argb?.or(0xFF000000.toInt())
    if (_folderColorArgb.value == normalized) return
    if (normalized == null) {
      prefs.edit().remove(KEY_FOLDER_COLOR).apply()
    } else {
      prefs.edit().putInt(KEY_FOLDER_COLOR, normalized).apply()
    }
    _folderColorArgb.value = normalized
  }

  fun setMaterialYouColors(enabled: Boolean) {
    if (_materialYouColors.value == enabled) return
    prefs.edit().putBoolean(KEY_MATERIAL_YOU_COLORS, enabled).apply()
    _materialYouColors.value = enabled
  }

  /** Adds [path] to the bookmarks; returns false when it was already bookmarked. */
  fun addBookmark(path: String): Boolean {
    val current = _bookmarks.value
    if (path in current) return false
    val updated = listOf(path) + current
    prefs.edit().putString(KEY_BOOKMARKS, encodeBookmarks(updated)).apply()
    _bookmarks.value = updated
    return true
  }

  fun removeBookmark(path: String) {
    val current = _bookmarks.value
    if (path !in current) return
    val updated = current - path
    prefs.edit().putString(KEY_BOOKMARKS, encodeBookmarks(updated)).apply()
    _bookmarks.value = updated
  }

  /** Marks the current moment so only files newer than now appear in New Files. */
  fun clearNewFiles(nowMs: Long = System.currentTimeMillis()) {
    prefs.edit().putLong(KEY_NEW_FILES_CLEARED_AT, nowMs).apply()
    _newFilesClearedAtMs.value = nowMs
  }

  private fun readThemeMode(): ThemeMode {
    val stored = prefs.getString(KEY_THEME, null)
    return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.Light
  }

  private fun readThemeStyle(): AppThemeStyle {
    val stored = prefs.getString(KEY_THEME_STYLE, null)
    return AppThemeStyle.entries.firstOrNull { it.name == stored } ?: AppThemeStyle.Modern
  }

  private fun readWindows98Colors(): Map<Windows98ColorPart, Int> =
    Windows98ColorPart.entries.mapNotNull { part ->
      if (prefs.contains(windows98ColorKey(part))) {
        part to (prefs.getInt(windows98ColorKey(part), part.lightDefault) or 0xFF000000.toInt())
      } else {
        null
      }
    }.toMap()

  private fun windows98ColorKey(part: Windows98ColorPart): String =
    "$KEY_WINDOWS98_COLOR_PREFIX${part.preferenceKey}"

  private fun readTransitionMode(): TransitionMode {
    val stored = prefs.getString(KEY_TRANSITION, null)
    return TransitionMode.entries.firstOrNull { it.name == stored } ?: TransitionMode.Fade
  }

  private fun readAppLanguage(): AppLanguage {
    val stored = prefs.getString(KEY_LANGUAGE, null)
    return AppLanguage.entries.firstOrNull { it.name == stored } ?: AppLanguage.System
  }

  private fun readGridColumns(): Int =
    prefs.getInt(KEY_GRID_COLUMNS, DEFAULT_GRID_COLUMNS).coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS)

  private fun readMediaViewModes(): Map<MediaKind, MediaViewMode> =
    MediaKind.entries.associateWith { kind ->
      val stored = prefs.getString(viewModeKey(kind), null)
      MediaViewMode.entries.firstOrNull { it.name == stored } ?: defaultViewMode(kind)
    }

  private fun viewModeKey(kind: MediaKind): String = "${KEY_MEDIA_VIEW_MODE_PREFIX}${kind.name}"

  private fun defaultViewMode(kind: MediaKind): MediaViewMode =
    if (kind == MediaKind.Audio) MediaViewMode.List else MediaViewMode.Grid

  private fun readIconStyle(): IconStyle {
    val stored = prefs.getString(KEY_ICON_STYLE, null)
    return IconStyle.entries.firstOrNull { it.name == stored } ?: IconStyle.Default
  }

  private fun readFolderColorArgb(): Int? =
    if (prefs.contains(KEY_FOLDER_COLOR)) prefs.getInt(KEY_FOLDER_COLOR, 0) or 0xFF000000.toInt() else null

  private fun readMaterialYouColors(): Boolean =
    prefs.getBoolean(KEY_MATERIAL_YOU_COLORS, false)

  private fun readNewFilesClearedAtMs(): Long =
    prefs.getLong(KEY_NEW_FILES_CLEARED_AT, 0L).coerceAtLeast(0L)

  private fun readBookmarks(): List<String> {
    val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (index in 0 until array.length()) {
          val path = array.optString(index)
          if (path.isNotEmpty() && path !in this) add(path)
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeBookmarks(paths: List<String>): String {
    val array = JSONArray()
    paths.forEach { array.put(it) }
    return array.toString()
  }

  companion object {
    private const val PREFS_NAME = "fm_settings"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_THEME_STYLE = "theme_style"
    private const val KEY_WINDOWS98_COLOR_PREFIX = "windows98_color_"
    private const val KEY_TRANSITION = "transition_mode"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_GRID_COLUMNS = "media_grid_columns"
    private const val KEY_MEDIA_VIEW_MODE_PREFIX = "media_view_mode_"
    private const val KEY_ICON_STYLE = "icon_style"
    private const val KEY_FOLDER_COLOR = "folder_color_argb"
    private const val KEY_MATERIAL_YOU_COLORS = "material_you_colors"
    private const val KEY_BOOKMARKS = "bookmarks"
    private const val KEY_NEW_FILES_CLEARED_AT = "new_files_cleared_at_ms"

    const val MIN_GRID_COLUMNS = 2
    const val MAX_GRID_COLUMNS = 4
    const val DEFAULT_GRID_COLUMNS = 3

    @Volatile private var instance: SettingsStore? = null

    fun get(context: Context): SettingsStore =
      instance ?: synchronized(this) {
        instance ?: SettingsStore(context).also { instance = it }
      }

    /**
     * Reads the saved language directly from preferences, without creating the singleton.
     * Used by the activity before it is attached so resources already use the chosen language.
     */
    fun readAppLanguage(context: Context): AppLanguage {
      val stored = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_LANGUAGE, null)
      return AppLanguage.entries.firstOrNull { it.name == stored } ?: AppLanguage.System
    }
  }
}
