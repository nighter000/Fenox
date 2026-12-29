package com.local.filemanager

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.data.SettingsStore
import com.local.filemanager.data.ThemeMode
import com.local.filemanager.playback.AudioPlayback
import com.local.filemanager.ui.theme.FileManagerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Dark status bar area with light icons; the dark app bar draws behind it.
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
    val settings = SettingsStore.get(this)
    // Connect (or reconnect) to the background audio service so the mini
    // player shows the current session right away.
    AudioPlayback.init(applicationContext)
    setContent {
      val themeMode by settings.themeMode.collectAsStateWithLifecycle()
      val darkTheme = themeMode == ThemeMode.Dark

      // System bars follow the user's theme choice (never the system dark mode).
      SideEffect {
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
          navigationBarStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          },
        )
      }

      FileManagerTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          MainNavigation(settingsStore = settings)
        }
      }
    }
  }
}
