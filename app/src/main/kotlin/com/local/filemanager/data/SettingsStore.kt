package com.local.filemanager.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { Light, Dark }

/**
 * Local-only user preferences stored in SharedPreferences.
 * The theme is chosen explicitly by the user and never changes on its own.
 */
class SettingsStore private constructor(context: Context) {

  private val prefs = context.applicationContext
    .getSharedPreferences("fm_settings", Context.MODE_PRIVATE)

  private val _themeMode = MutableStateFlow(readThemeMode())
  val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  fun setThemeMode(mode: ThemeMode) {
    if (_themeMode.value == mode) return
    prefs.edit().putString(KEY_THEME, mode.name).apply()
    _themeMode.value = mode
  }

  private fun readThemeMode(): ThemeMode {
    val stored = prefs.getString(KEY_THEME, null)
    return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.Light
  }

  companion object {
    private const val KEY_THEME = "theme_mode"

    @Volatile private var instance: SettingsStore? = null

    fun get(context: Context): SettingsStore =
      instance ?: synchronized(this) {
        instance ?: SettingsStore(context).also { instance = it }
      }
  }
}
