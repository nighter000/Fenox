package com.local.filemanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.local.filemanager.data.IconStyle

val LocalIconStyle = staticCompositionLocalOf { IconStyle.Default }
val LocalFolderColor = staticCompositionLocalOf<Color?> { null }

private val LightColorScheme = lightColorScheme(
  primary = primaryLight,
  onPrimary = onPrimaryLight,
  secondary = secondaryLight,
  onSecondary = Color.White,
  tertiary = tertiaryLight,
  onTertiary = Color(0xFF3B2A00),
  background = backgroundLight,
  onBackground = onSurfaceLight,
  surface = surfaceLight,
  onSurface = onSurfaceLight,
  surfaceVariant = surfaceVariantLight,
  onSurfaceVariant = onSurfaceVariantLight,
  outline = outlineLight,
  error = errorLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF4DB6AC),
  onPrimary = Color(0xFF00332E),
  secondary = Color(0xFFB0BEC5),
  onSecondary = Color(0xFF1C2A30),
  tertiary = Color(0xFFF2B65A),
  onTertiary = Color(0xFF3F2A00),
  background = DarkPalette.screenBg,
  onBackground = DarkPalette.textPrimary,
  surface = DarkPalette.cardBg,
  onSurface = DarkPalette.textPrimary,
  surfaceVariant = Color(0xFF2A2A2A),
  onSurfaceVariant = DarkPalette.textSecondary,
  outline = Color(0xFF6F6F6F),
  error = Color(0xFFF2B8B5),
  onError = Color(0xFF601410),
  surfaceContainerLowest = Color(0xFF0D0D0D),
  surfaceContainerLow = Color(0xFF191919),
  surfaceContainer = Color(0xFF1E1E1E),
  surfaceContainerHigh = Color(0xFF282828),
  surfaceContainerHighest = Color(0xFF333333),
  surfaceBright = Color(0xFF383838),
  surfaceDim = Color(0xFF121212),
  inverseSurface = Color(0xFFEAEAEA),
  inverseOnSurface = Color(0xFF1E1E1E),
  inversePrimary = Color(0xFF1A7F74),
)

/**
 * App theme. [darkTheme] is driven only by the user's Light/Dark choice in
 * Settings — the app never follows the system theme on its own.
 */
@Composable
fun FileManagerTheme(
  darkTheme: Boolean = false,
  iconStyle: IconStyle = IconStyle.Default,
  folderColorArgb: Int? = null,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalFmPalette provides if (darkTheme) DarkPalette else LightPalette,
    LocalIconStyle provides iconStyle,
    LocalFolderColor provides folderColorArgb?.let { Color(it) },
  ) {
    MaterialTheme(
      colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
      typography = Typography,
      content = content,
    )
  }
}
