package com.local.filemanager.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.local.filemanager.data.IconStyle

val LocalIconStyle = staticCompositionLocalOf { IconStyle.Default }
val LocalFolderColor = staticCompositionLocalOf<Color?> { null }
val LocalMaterialYouColors = staticCompositionLocalOf { false }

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
 * Tonal M3 fallback palette for devices below Android 12 when Material You colors
 * are enabled.
 */
private val M3LightColorScheme = lightColorScheme(
  primary = Color(0xFF006A60),
  onPrimary = Color.White,
  primaryContainer = Color(0xFF74F8E5),
  onPrimaryContainer = Color(0xFF00201C),
  secondary = Color(0xFF4A635F),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFCCE8E2),
  onSecondaryContainer = Color(0xFF05201C),
  tertiary = Color(0xFF456179),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFCCE5FF),
  onTertiaryContainer = Color(0xFF001D31),
  background = Color(0xFFF4FBF9),
  onBackground = Color(0xFF161D1C),
  surface = Color(0xFFF4FBF9),
  onSurface = Color(0xFF161D1C),
  surfaceVariant = Color(0xFFDAE5E2),
  onSurfaceVariant = Color(0xFF3F4947),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFEFF5F3),
  surfaceContainer = Color(0xFFE9EFED),
  surfaceContainerHigh = Color(0xFFE3E9E7),
  surfaceContainerHighest = Color(0xFFDDE4E2),
  outline = Color(0xFF6F7977),
  outlineVariant = Color(0xFFBEC9C6),
  error = Color(0xFFBA1A1A),
  onError = Color.White,
)

private val M3DarkColorScheme = darkColorScheme(
  primary = Color(0xFF53DBC9),
  onPrimary = Color(0xFF003731),
  primaryContainer = Color(0xFF005048),
  onPrimaryContainer = Color(0xFF74F8E5),
  secondary = Color(0xFFB1CCC6),
  onSecondary = Color(0xFF1C3531),
  secondaryContainer = Color(0xFF334B47),
  onSecondaryContainer = Color(0xFFCCE8E2),
  tertiary = Color(0xFFACC9E6),
  onTertiary = Color(0xFF143349),
  tertiaryContainer = Color(0xFF2D4961),
  onTertiaryContainer = Color(0xFFCCE5FF),
  background = Color(0xFF0E1514),
  onBackground = Color(0xFFDDE4E2),
  surface = Color(0xFF0E1514),
  onSurface = Color(0xFFDDE4E2),
  surfaceVariant = Color(0xFF3F4947),
  onSurfaceVariant = Color(0xFFBEC9C6),
  surfaceContainerLowest = Color(0xFF090F0E),
  surfaceContainerLow = Color(0xFF161D1C),
  surfaceContainer = Color(0xFF1A2120),
  surfaceContainerHigh = Color(0xFF252B2A),
  surfaceContainerHighest = Color(0xFF2F3635),
  outline = Color(0xFF899390),
  outlineVariant = Color(0xFF3F4947),
  error = Color(0xFFFFB4AB),
  onError = Color(0xFF690005),
)

private fun ColorScheme.toFmPalette(isDark: Boolean): FmPalette = FmPalette(
  isDark = isDark,
  appBar = if (isDark) surfaceContainer else surfaceContainerHigh,
  appBarContent = onSurface,
  searchHint = onSurfaceVariant,
  screenBg = background,
  cardBg = if (isDark) surfaceContainerLow else surfaceContainerLowest,
  tileBorder = outlineVariant.copy(alpha = if (isDark) 0.55f else 0.7f),
  textPrimary = onSurface,
  textSecondary = onSurfaceVariant,
  divider = outlineVariant.copy(alpha = if (isDark) 0.45f else 0.6f),
  breadcrumbBg = if (isDark) surfaceContainerLow else surfaceContainer,
  chipBorder = outline.copy(alpha = 0.7f),
  chipBg = if (isDark) surfaceContainerHigh else surfaceContainerLowest,
  accentRed = error,
  folderBack = secondary,
  folderFront = primary,
  teal = primary,
  onTeal = onPrimary,
  barTrack = surfaceContainerHighest,
  mediaBar = if (isDark) surfaceContainer else surfaceContainerHigh,
  mediaCrumb = if (isDark) surfaceContainerLow else surfaceContainer,
  mediaCrumbText = onSurface,
  mediaBg = background,
  mediaTile = if (isDark) surfaceContainerLow else surfaceContainerLowest,
  mediaLabel = onSurface,
  mediaSubLabel = onSurfaceVariant,
  mediaDivider = outlineVariant.copy(alpha = if (isDark) 0.45f else 0.6f),
  warnCardBg = tertiaryContainer,
  warnCardBorder = tertiary.copy(alpha = 0.45f),
  warnTitle = onTertiaryContainer,
  warnBody = onTertiaryContainer.copy(alpha = 0.85f),
)

/**
 * App theme. [darkTheme] is driven only by the user's Light/Dark choice in
 * Settings — the app never follows the system theme on its own.
 * When [materialYouColors] is enabled, all surfaces and accents adapt to the
 * device's wallpaper colors on Android 12+ (with a tonal M3 fallback below).
 */
@Composable
fun FileManagerTheme(
  darkTheme: Boolean = false,
  iconStyle: IconStyle = IconStyle.Default,
  folderColorArgb: Int? = null,
  materialYouColors: Boolean = false,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val colorScheme = if (materialYouColors) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
      if (darkTheme) M3DarkColorScheme else M3LightColorScheme
    }
  } else {
    if (darkTheme) DarkColorScheme else LightColorScheme
  }
  val palette = if (materialYouColors) {
    colorScheme.toFmPalette(isDark = darkTheme)
  } else {
    if (darkTheme) DarkPalette else LightPalette
  }
  CompositionLocalProvider(
    LocalFmPalette provides palette,
    LocalIconStyle provides iconStyle,
    LocalFolderColor provides folderColorArgb?.let { Color(it) },
    LocalMaterialYouColors provides materialYouColors,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
