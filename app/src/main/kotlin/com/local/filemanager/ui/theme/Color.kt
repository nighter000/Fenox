package com.local.filemanager.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Every colour used by the app's own chrome, resolved for light or dark mode. */
@Immutable
data class FmPalette(
  val isDark: Boolean,
  val appBar: Color,
  val appBarContent: Color,
  val searchHint: Color,
  val screenBg: Color,
  val cardBg: Color,
  val tileBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val divider: Color,
  val breadcrumbBg: Color,
  val chipBorder: Color,
  val chipBg: Color,
  val accentRed: Color,
  val folderBack: Color,
  val folderFront: Color,
  val teal: Color,
  val onTeal: Color,
  val barTrack: Color,
  // Media buckets (Images / Audio / Videos) follow the same theme as the rest of the app.
  val mediaBar: Color,
  val mediaCrumb: Color,
  val mediaCrumbText: Color,
  val mediaBg: Color,
  val mediaTile: Color,
  val mediaLabel: Color,
  val mediaSubLabel: Color,
  val mediaDivider: Color,
  // Home permission banner.
  val warnCardBg: Color,
  val warnCardBorder: Color,
  val warnTitle: Color,
  val warnBody: Color,
)

val LightPalette = FmPalette(
  isDark = false,
  appBar = Color(0xFF2B2B2B),
  appBarContent = Color(0xFFFFFFFF),
  searchHint = Color(0xFFB0B0B0),
  screenBg = Color(0xFFF1F1F1),
  cardBg = Color(0xFFFFFFFF),
  tileBorder = Color(0xFFE0E0E0),
  textPrimary = Color(0xFF202020),
  textSecondary = Color(0xFF737373),
  divider = Color(0xFFE6E6E6),
  breadcrumbBg = Color(0xFFFFFFFF),
  chipBorder = Color(0xFFBDBDBD),
  chipBg = Color(0xFFFFFFFF),
  accentRed = Color(0xFFE94B5A),
  folderBack = Color(0xFFE8A32A),
  folderFront = Color(0xFFF9C455),
  teal = Color(0xFF159E8C),
  onTeal = Color(0xFFFFFFFF),
  barTrack = Color(0xFFD6D6D6),
  mediaBar = Color(0xFF2B2B2B),
  mediaCrumb = Color(0xFFFFFFFF),
  mediaCrumbText = Color(0xFF202020),
  mediaBg = Color(0xFFF1F1F1),
  mediaTile = Color(0xFFFFFFFF),
  mediaLabel = Color(0xFF202020),
  mediaSubLabel = Color(0xFF737373),
  mediaDivider = Color(0xFFE6E6E6),
  warnCardBg = Color(0xFFFFF4E5),
  warnCardBorder = Color(0xFFF2D3A7),
  warnTitle = Color(0xFF202020),
  warnBody = Color(0xFF737373),
)

val DarkPalette = FmPalette(
  isDark = true,
  appBar = Color(0xFF1A1A1A),
  appBarContent = Color(0xFFFFFFFF),
  searchHint = Color(0xFF9A9A9A),
  screenBg = Color(0xFF121212),
  cardBg = Color(0xFF1E1E1E),
  tileBorder = Color(0xFF2E2E2E),
  textPrimary = Color(0xFFEAEAEA),
  textSecondary = Color(0xFFA6A6A6),
  divider = Color(0xFF2B2B2B),
  breadcrumbBg = Color(0xFF1B1B1B),
  chipBorder = Color(0xFF464646),
  chipBg = Color(0xFF262626),
  accentRed = Color(0xFFEF5D6B),
  folderBack = Color(0xFFE8A32A),
  folderFront = Color(0xFFF9C455),
  teal = Color(0xFF2AB5A2),
  onTeal = Color(0xFFFFFFFF),
  barTrack = Color(0xFF333333),
  mediaBar = Color(0xFF1A1A1A),
  mediaCrumb = Color(0xFF222222),
  mediaCrumbText = Color(0xFFEAEAEA),
  mediaBg = Color(0xFF121212),
  mediaTile = Color(0xFF1E1E1E),
  mediaLabel = Color(0xFFEAEAEA),
  mediaSubLabel = Color(0xFFA6A6A6),
  mediaDivider = Color(0xFF2B2B2B),
  warnCardBg = Color(0xFF2E2518),
  warnCardBorder = Color(0xFF57432A),
  warnTitle = Color(0xFFF3E7D3),
  warnBody = Color(0xFFC7B69D),
)

val LocalFmPalette = staticCompositionLocalOf { LightPalette }

// Palette accessors used by the screens. They resolve against the active theme,
// so the same composable renders correctly in both light and dark mode.
val FmAppBar: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.appBar
val FmAppBarContent: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.appBarContent
val FmSearchHint: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.searchHint
val FmScreenBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.screenBg
val FmCardBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.cardBg
val FmTileBorder: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.tileBorder
val FmTextPrimary: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.textPrimary
val FmTextSecondary: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.textSecondary
val FmDivider: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.divider
val FmBreadcrumbBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.breadcrumbBg
val FmAccentRed: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.accentRed
val FmFolderBack: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.folderBack
val FmFolderFront: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.folderFront
val FmChipBorder: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.chipBorder
val FmChipBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.chipBg
val FmTeal: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.teal
val FmOnTeal: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.onTeal
val FmBarTrack: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.barTrack

// Media category pages (Images / Audio / Videos).
val FmMediaBar: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaBar
val FmMediaCrumb: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaCrumb
val FmMediaCrumbText: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaCrumbText
val FmMediaBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaBg
val FmMediaTile: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaTile
val FmMediaLabel: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaLabel
val FmMediaSubLabel: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaSubLabel
val FmMediaDivider: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.mediaDivider

val FmWarnCardBg: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.warnCardBg
val FmWarnCardBorder: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.warnCardBorder
val FmWarnTitle: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.warnTitle
val FmWarnBody: Color @Composable @ReadOnlyComposable get() = LocalFmPalette.current.warnBody

// Material3 seed colors for the few components that rely on the scheme.
val primaryLight = Color(0xFF2E6F8E)
val onPrimaryLight = Color(0xFFFFFFFF)
val secondaryLight = Color(0xFF5B6B73)
val tertiaryLight = Color(0xFFE8A32A)
val backgroundLight = Color(0xFFF1F1F1)
val surfaceLight = Color(0xFFFFFFFF)
val onSurfaceLight = Color(0xFF202020)
val surfaceVariantLight = Color(0xFFE8E8E8)
val onSurfaceVariantLight = Color(0xFF737373)
val outlineLight = Color(0xFFBDBDBD)
val errorLight = Color(0xFFBA1A1A)
