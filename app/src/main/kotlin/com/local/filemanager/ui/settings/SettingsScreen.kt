package com.local.filemanager.ui.settings

import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.data.ThemeMode
import com.local.filemanager.ui.icons.BackArrowGlyph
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
  onSelectTheme: (ThemeMode) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val versionName = remember {
    runCatching {
      context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "1.0"
  }

  SettingsContent(
    themeMode = themeMode,
    versionName = versionName,
    onSelectTheme = onSelectTheme,
    onBack = onBack,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
  themeMode: ThemeMode,
  versionName: String,
  onSelectTheme: (ThemeMode) -> Unit,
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
private fun SectionLabel(text: String) {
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
private fun RadioMark(selected: Boolean) {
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

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun SettingsScreenPreview() {
  FileManagerTheme {
    SettingsContent(
      themeMode = ThemeMode.Light,
      versionName = "1.0",
      onSelectTheme = {},
      onBack = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun SettingsScreenDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    SettingsContent(
      themeMode = ThemeMode.Dark,
      versionName = "1.0",
      onSelectTheme = {},
      onBack = {},
    )
  }
}
