package com.local.filemanager.ui.settings

import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.data.AppLanguage
import com.local.filemanager.data.IconStyle
import com.local.filemanager.data.ThemeMode
import com.local.filemanager.data.TransitionMode
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.StorageIcon
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder

@Composable
fun SettingsScreen(
  themeMode: ThemeMode,
  transitionMode: TransitionMode,
  appLanguage: AppLanguage,
  iconStyle: IconStyle,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectTransition: (TransitionMode) -> Unit,
  onSelectIconStyle: (IconStyle) -> Unit,
  onOpenLanguages: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val versionName = remember {
    runCatching {
      context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "1.6"
  }

  SettingsContent(
    themeMode = themeMode,
    transitionMode = transitionMode,
    appLanguage = appLanguage,
    iconStyle = iconStyle,
    versionName = versionName,
    onSelectTheme = onSelectTheme,
    onSelectTransition = onSelectTransition,
    onSelectIconStyle = onSelectIconStyle,
    onOpenLanguages = onOpenLanguages,
    onBack = onBack,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
  themeMode: ThemeMode,
  transitionMode: TransitionMode,
  appLanguage: AppLanguage,
  iconStyle: IconStyle,
  versionName: String,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectTransition: (TransitionMode) -> Unit,
  onSelectIconStyle: (IconStyle) -> Unit,
  onOpenLanguages: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.settings),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) { BackArrowGlyph() }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = FmAppBar,
          titleContentColor = FmAppBarContent,
          navigationIconContentColor = FmAppBarContent,
          actionIconContentColor = FmAppBarContent,
        ),
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SectionLabel(stringResource(R.string.settings_appearance))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          ThemeRow(
            mode = ThemeMode.Light,
            selected = themeMode == ThemeMode.Light,
            title = stringResource(R.string.settings_theme_light),
            subtitle = stringResource(R.string.settings_theme_light_desc),
            onClick = { onSelectTheme(ThemeMode.Light) },
          )
          HorizontalDivider(color = FmDivider, modifier = Modifier.padding(start = 66.dp))
          ThemeRow(
            mode = ThemeMode.Dark,
            selected = themeMode == ThemeMode.Dark,
            title = stringResource(R.string.settings_theme_dark),
            subtitle = stringResource(R.string.settings_theme_dark_desc),
            onClick = { onSelectTheme(ThemeMode.Dark) },
          )
        }
      }
      Text(
        text = stringResource(R.string.settings_theme_note),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
        modifier = Modifier.padding(horizontal = 4.dp),
      )

      Spacer(Modifier.height(6.dp))

      SectionLabel(stringResource(R.string.settings_icons))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          IconStyleRow(
            style = IconStyle.Default,
            selected = iconStyle == IconStyle.Default,
            title = stringResource(R.string.settings_icons_default),
            subtitle = stringResource(R.string.settings_icons_default_desc),
            onClick = { onSelectIconStyle(IconStyle.Default) },
          )
          HorizontalDivider(color = FmDivider, modifier = Modifier.padding(start = 66.dp))
          IconStyleRow(
            style = IconStyle.MaterialYou,
            selected = iconStyle == IconStyle.MaterialYou,
            title = stringResource(R.string.settings_icons_material_you),
            subtitle = stringResource(R.string.settings_icons_material_you_desc),
            onClick = { onSelectIconStyle(IconStyle.MaterialYou) },
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      SectionLabel(stringResource(R.string.settings_transitions))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          TransitionRow(
            mode = TransitionMode.Fade,
            selected = transitionMode == TransitionMode.Fade,
            title = stringResource(R.string.settings_transition_fade),
            subtitle = stringResource(R.string.settings_transition_fade_desc),
            onClick = { onSelectTransition(TransitionMode.Fade) },
          )
          HorizontalDivider(color = FmDivider, modifier = Modifier.padding(start = 66.dp))
          TransitionRow(
            mode = TransitionMode.Instant,
            selected = transitionMode == TransitionMode.Instant,
            title = stringResource(R.string.settings_transition_instant),
            subtitle = stringResource(R.string.settings_transition_instant_desc),
            onClick = { onSelectTransition(TransitionMode.Instant) },
          )
        }
      }
      Text(
        text = stringResource(R.string.settings_transition_note),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
        modifier = Modifier.padding(horizontal = 4.dp),
      )

      Spacer(Modifier.height(6.dp))

      SectionLabel(stringResource(R.string.settings_language))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenLanguages)
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LanguageSwatch(AppLanguage.System)
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_languages_and_input),
              fontSize = 16.sp,
              fontWeight = FontWeight.Normal,
              color = FmTextPrimary,
            )
            Spacer(Modifier.height(1.dp))
            Text(
              text = stringResource(appLanguage.labelRes()),
              fontSize = 12.5.sp,
              lineHeight = 16.sp,
              color = FmTextSecondary,
            )
          }
          Spacer(Modifier.width(10.dp))
          ChevronRightGlyph(tint = FmTextSecondary)
        }
      }

      Spacer(Modifier.height(6.dp))

      SectionLabel(stringResource(R.string.settings_about))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = stringResource(R.string.app_name),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = FmTextPrimary,
          )
          Text(
            text = stringResource(R.string.settings_version, versionName),
            fontSize = 13.sp,
            color = FmTextSecondary,
          )
          Text(
            text = stringResource(R.string.settings_made_by),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = FmTeal,
          )
          Spacer(Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.settings_privacy),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = FmTextSecondary,
          )
        }
      }
    }
  }
}

@Composable
internal fun SectionLabel(text: String) {
  Text(
    text = text.uppercase(),
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.8.sp,
    color = FmTextSecondary,
    modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp),
  )
}

@Composable
private fun IconStyleRow(
  style: IconStyle,
  selected: Boolean,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (style == IconStyle.Default) {
      Box(modifier = Modifier.size(34.dp, 38.dp), contentAlignment = Alignment.Center) {
        StorageIcon(modifier = Modifier.size(32.dp))
      }
    } else {
      Box(
        modifier = Modifier
          .size(34.dp, 38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(FmTeal.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_my_storage),
          contentDescription = null,
          tint = FmTeal,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = FmTextPrimary,
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = subtitle,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
      )
    }
    Spacer(Modifier.width(10.dp))
    RadioMark(selected = selected)
  }
}

@Composable
private fun ThemeRow(
  mode: ThemeMode,
  selected: Boolean,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ThemeSwatch(mode)
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = FmTextPrimary,
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = subtitle,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
      )
    }
    Spacer(Modifier.width(10.dp))
    RadioMark(selected = selected)
  }
}

@Composable
private fun TransitionRow(
  mode: TransitionMode,
  selected: Boolean,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    TransitionSwatch(mode)
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = FmTextPrimary,
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = subtitle,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
      )
    }
    Spacer(Modifier.width(10.dp))
    RadioMark(selected = selected)
  }
}

internal fun AppLanguage.labelRes(): Int = when (this) {
  AppLanguage.System -> R.string.language_system
  AppLanguage.English -> R.string.language_english
  AppLanguage.SimplifiedChinese -> R.string.language_chinese
  AppLanguage.Romanian -> R.string.language_romanian
  AppLanguage.Russian -> R.string.language_russian
}

/** Small badge with a globe for "System default" or the language's short code. */
@Composable
internal fun LanguageSwatch(language: AppLanguage) {
  val border = FmChipBorder
  val accent = FmTeal
  Box(
    modifier = Modifier
      .size(34.dp, 38.dp)
      .drawBehind {
        drawRoundRect(
          color = border,
          size = size,
          cornerRadius = CornerRadius(size.width * 0.2f, size.width * 0.2f),
          style = Stroke(width = 1.dp.toPx()),
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    when (language) {
      AppLanguage.System -> Canvas(modifier = Modifier.size(20.dp)) {
        val r = size.minDimension * 0.42f
        val center = Offset(size.width / 2f, size.height / 2f)
        val stroke = Stroke(width = 1.4.dp.toPx())
        drawCircle(color = accent, radius = r, center = center, style = stroke)
        drawLine(
          color = accent,
          start = Offset(center.x - r, center.y),
          end = Offset(center.x + r, center.y),
          strokeWidth = 1.3.dp.toPx(),
        )
        drawOval(
          color = accent,
          topLeft = Offset(center.x - r * 0.52f, center.y - r),
          size = Size(r * 1.04f, r * 2f),
          style = stroke,
        )
      }
      AppLanguage.English -> Text("EN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
      AppLanguage.SimplifiedChinese -> Text("文", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = accent)
      AppLanguage.Romanian -> Text("RO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
      AppLanguage.Russian -> Text("RU", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
    }
  }
}

/** Tiny preview of the screen transition: layered fading cards or a bolt for instant. */
@Composable
private fun TransitionSwatch(mode: TransitionMode) {
  val border = FmChipBorder
  val accent = FmTeal
  Canvas(modifier = Modifier.size(34.dp, 38.dp)) {
    val w = size.width
    val h = size.height
    val radius = w * 0.2f
    if (mode == TransitionMode.Fade) {
      val card = CornerRadius(4.5f, 4.5f)
      drawRoundRect(
        color = accent.copy(alpha = 0.2f),
        topLeft = Offset(w * 0.13f, h * 0.12f),
        size = Size(w * 0.54f, h * 0.64f),
        cornerRadius = card,
      )
      drawRoundRect(
        color = accent.copy(alpha = 0.5f),
        topLeft = Offset(w * 0.24f, h * 0.2f),
        size = Size(w * 0.54f, h * 0.64f),
        cornerRadius = card,
      )
      drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.35f, h * 0.28f),
        size = Size(w * 0.52f, h * 0.6f),
        cornerRadius = card,
      )
    } else {
      val bolt = Path().apply {
        moveTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.29f, h * 0.54f)
        lineTo(w * 0.47f, h * 0.54f)
        lineTo(w * 0.42f, h * 0.82f)
        lineTo(w * 0.71f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.44f)
        close()
      }
      drawPath(bolt, accent)
    }
    drawRoundRect(
      color = border,
      size = Size(w, h),
      cornerRadius = CornerRadius(radius, radius),
      style = Stroke(width = 1.dp.toPx()),
    )
  }
}

/** Tiny phone-screen preview of what the theme looks like. */
@Composable
private fun ThemeSwatch(mode: ThemeMode) {
  val dark = mode == ThemeMode.Dark
  val screen = if (dark) Color(0xFF121212) else Color(0xFFF1F1F1)
  val bar = if (dark) Color(0xFF1A1A1A) else Color(0xFF2B2B2B)
  val card = if (dark) Color(0xFF2A2A2A) else Color(0xFFFFFFFF)
  val line = if (dark) Color(0xFFB0B0B0) else Color(0xFF707070)
  val border = if (dark) Color(0xFF4A4A4A) else Color(0xFFCFCFCF)
  val accent = Color(0xFF2AB5A2)

  Canvas(modifier = Modifier.size(34.dp, 38.dp)) {
    val w = size.width
    val h = size.height
    val radius = w * 0.2f
    drawRoundRect(color = screen, size = Size(w, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius))
    // App bar at the top.
    drawRoundRect(
      color = bar,
      topLeft = Offset(1f, 1f),
      size = Size(w - 2f, h * 0.26f),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.85f, radius * 0.85f),
    )
    // Two cards with a tiny label line each.
    val pad = w * 0.14f
    val cardTop = h * 0.34f
    val cardH = h * 0.22f
    for (i in 0..1) {
      val top = cardTop + i * (cardH + h * 0.07f)
      drawRoundRect(
        color = card,
        topLeft = Offset(pad, top),
        size = Size(w - pad * 2, cardH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5f, 2.5f),
      )
      drawRoundRect(
        color = line,
        topLeft = Offset(pad + w * 0.09f, top + cardH * 0.34f),
        size = Size(w * 0.36f, h * 0.035f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f),
      )
      if (i == 0) {
        drawCircle(color = accent, radius = w * 0.055f, center = Offset(w - pad - w * 0.14f, top + cardH * 0.44f))
      }
    }
    drawRoundRect(
      color = border,
      size = Size(w, h),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
      style = Stroke(width = 1.dp.toPx()),
    )
  }
}

@Composable
internal fun RadioMark(selected: Boolean) {
  val accent = FmTeal
  val idle = FmChipBorder
  Canvas(modifier = Modifier.size(22.dp)) {
    val radius = size.minDimension / 2f
    if (selected) {
      drawCircle(color = accent, radius = radius)
      drawCircle(color = Color.White, radius = radius * 0.36f)
    } else {
      drawCircle(
        color = idle,
        radius = radius - 1.dp.toPx(),
        style = Stroke(width = 1.6.dp.toPx()),
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
fun SettingsScreenPreview() {
  FileManagerTheme {
    SettingsContent(
      themeMode = ThemeMode.Light,
      transitionMode = TransitionMode.Fade,
      appLanguage = AppLanguage.System,
      iconStyle = IconStyle.Default,
      versionName = "1.6",
      onSelectTheme = {},
      onSelectTransition = {},
      onSelectIconStyle = {},
      onOpenLanguages = {},
      onBack = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
fun SettingsScreenDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    SettingsContent(
      themeMode = ThemeMode.Dark,
      transitionMode = TransitionMode.Instant,
      appLanguage = AppLanguage.Romanian,
      iconStyle = IconStyle.MaterialYou,
      versionName = "1.6",
      onSelectTheme = {},
      onSelectTransition = {},
      onSelectIconStyle = {},
      onOpenLanguages = {},
      onBack = {},
    )
  }
}
