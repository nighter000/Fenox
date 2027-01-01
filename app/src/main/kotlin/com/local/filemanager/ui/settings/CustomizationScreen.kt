package com.local.filemanager.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.data.IconStyle
import com.local.filemanager.data.AppThemeStyle
import com.local.filemanager.data.TransitionMode
import com.local.filemanager.data.Windows98ColorPart
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.FolderBadge
import com.local.filemanager.ui.icons.FolderRowIcon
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
import java.util.Locale
import kotlin.math.roundToInt

private const val DEFAULT_FOLDER_ARGB = 0xFFF7B22B.toInt()

private val folderColorPresets = listOf(
  null, // Default amber
  0xFF2AB5A2.toInt(), // Teal
  0xFF42A5F5.toInt(), // Blue
  0xFF5C6BC0.toInt(), // Indigo
  0xFFAB47BC.toInt(), // Purple
  0xFFEC407A.toInt(), // Pink
  0xFFEF5350.toInt(), // Red
  0xFFFF7043.toInt(), // Deep Orange
  0xFF66BB6A.toInt(), // Green
  0xFF78909C.toInt(), // Blue Grey
)

@Composable
fun CustomizationScreen(
  themeStyle: AppThemeStyle,
  windows98Colors: Map<Windows98ColorPart, Int>,
  darkTheme: Boolean,
  iconStyle: IconStyle,
  transitionMode: TransitionMode,
  folderColorArgb: Int?,
  materialYouColors: Boolean,
  onSelectThemeStyle: (AppThemeStyle) -> Unit,
  onSetWindows98Color: (Windows98ColorPart, Int?) -> Unit,
  onResetWindows98Colors: () -> Unit,
  onSelectIconStyle: (IconStyle) -> Unit,
  onSelectTransition: (TransitionMode) -> Unit,
  onSelectFolderColor: (Int?) -> Unit,
  onToggleMaterialYouColors: (Boolean) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  CustomizationContent(
    themeStyle = themeStyle,
    windows98Colors = windows98Colors,
    darkTheme = darkTheme,
    iconStyle = iconStyle,
    transitionMode = transitionMode,
    folderColorArgb = folderColorArgb,
    materialYouColors = materialYouColors,
    onSelectThemeStyle = onSelectThemeStyle,
    onSetWindows98Color = onSetWindows98Color,
    onResetWindows98Colors = onResetWindows98Colors,
    onSelectIconStyle = onSelectIconStyle,
    onSelectTransition = onSelectTransition,
    onSelectFolderColor = onSelectFolderColor,
    onToggleMaterialYouColors = onToggleMaterialYouColors,
    onBack = onBack,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomizationContent(
  themeStyle: AppThemeStyle,
  windows98Colors: Map<Windows98ColorPart, Int>,
  darkTheme: Boolean,
  iconStyle: IconStyle,
  transitionMode: TransitionMode,
  folderColorArgb: Int?,
  materialYouColors: Boolean,
  onSelectThemeStyle: (AppThemeStyle) -> Unit,
  onSetWindows98Color: (Windows98ColorPart, Int?) -> Unit,
  onResetWindows98Colors: () -> Unit,
  onSelectIconStyle: (IconStyle) -> Unit,
  onSelectTransition: (TransitionMode) -> Unit,
  onSelectFolderColor: (Int?) -> Unit,
  onToggleMaterialYouColors: (Boolean) -> Unit,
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
            text = stringResource(R.string.settings_customization),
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
      Windows98ThemeControls(
        themeStyle = themeStyle,
        windows98Colors = windows98Colors,
        darkTheme = darkTheme,
        onSelectThemeStyle = onSelectThemeStyle,
        onSetColor = onSetWindows98Color,
        onResetColors = onResetWindows98Colors,
      )

      SectionLabel(stringResource(R.string.settings_color_palette))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = themeStyle == AppThemeStyle.Modern) {
              onToggleMaterialYouColors(!materialYouColors)
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_material_you_theme),
              fontSize = 16.sp,
              fontWeight = if (materialYouColors) FontWeight.SemiBold else FontWeight.Normal,
              color = FmTextPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.settings_material_you_theme_desc),
              fontSize = 12.5.sp,
              lineHeight = 16.sp,
              color = FmTextSecondary,
            )
          }
          Spacer(Modifier.width(12.dp))
          Switch(
            checked = materialYouColors,
            onCheckedChange = onToggleMaterialYouColors,
            enabled = themeStyle == AppThemeStyle.Modern,
            colors = SwitchDefaults.colors(
              checkedTrackColor = FmTeal,
              checkedThumbColor = Color.White,
            ),
          )
        }
      }
      Text(
        text = stringResource(
          if (themeStyle == AppThemeStyle.Windows98) {
            R.string.settings_material_you_theme_paused
          } else {
            R.string.settings_material_you_theme_note
          },
        ),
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

      SectionLabel(stringResource(R.string.settings_folder_color))
      FolderColorCard(
        folderColorArgb = folderColorArgb,
        onSelectFolderColor = onSelectFolderColor,
      )
      Text(
        text = stringResource(R.string.settings_folder_color_note),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }
  }
}

@Composable
private fun Windows98ThemeControls(
  themeStyle: AppThemeStyle,
  windows98Colors: Map<Windows98ColorPart, Int>,
  darkTheme: Boolean,
  onSelectThemeStyle: (AppThemeStyle) -> Unit,
  onSetColor: (Windows98ColorPart, Int?) -> Unit,
  onResetColors: () -> Unit,
) {
  SectionLabel(stringResource(R.string.settings_classic_themes))
  Surface(
    shape = RoundedCornerShape(3.dp),
    color = FmCardBg,
    border = BorderStroke(1.dp, FmTileBorder),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      ThemeStyleRow(
        title = stringResource(R.string.settings_theme_modern),
        subtitle = stringResource(R.string.settings_theme_modern_desc),
        selected = themeStyle == AppThemeStyle.Modern,
        onClick = { onSelectThemeStyle(AppThemeStyle.Modern) },
      )
      HorizontalDivider(color = FmDivider, modifier = Modifier.padding(start = 16.dp))
      ThemeStyleRow(
        title = stringResource(R.string.settings_theme_windows98),
        subtitle = stringResource(R.string.settings_theme_windows98_desc),
        selected = themeStyle == AppThemeStyle.Windows98,
        onClick = { onSelectThemeStyle(AppThemeStyle.Windows98) },
      )
      if (themeStyle == AppThemeStyle.Windows98) {
        HorizontalDivider(color = FmDivider)
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_windows98_colors),
                color = FmTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = stringResource(R.string.settings_windows98_colors_desc),
                color = FmTextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
              )
            }
            PixelArtPreview(windows98Colors, darkTheme)
          }
          Windows98ColorPart.entries.forEach { part ->
            Windows98ColorRow(
              part = part,
              colorArgb = windows98Colors[part] ?: part.defaultColor(darkTheme),
              onChange = { onSetColor(part, it) },
            )
          }
          TextButton(
            onClick = onResetColors,
            enabled = windows98Colors.isNotEmpty(),
          ) {
            Text(
              text = stringResource(R.string.settings_windows98_reset),
              color = if (windows98Colors.isNotEmpty()) FmTeal else FmTextSecondary.copy(alpha = 0.45f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ThemeStyleRow(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        color = FmTextPrimary,
        fontSize = 15.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      )
      Text(
        text = subtitle,
        color = FmTextSecondary,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      )
    }
    Spacer(Modifier.width(10.dp))
    Box(
      modifier = Modifier
        .size(18.dp)
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) FmTeal else FmChipBorder,
          shape = CircleShape,
        )
        .padding(3.dp)
        .background(if (selected) FmTeal else Color.Transparent, CircleShape),
    )
  }
}

@Composable
private fun Windows98ColorRow(
  part: Windows98ColorPart,
  colorArgb: Int,
  onChange: (Int) -> Unit,
) {
  val color = Color(colorArgb)
  val hex = remember(colorArgb) {
    String.format(Locale.US, "#%06X", colorArgb and 0xFFFFFF)
  }
  var hexInput by remember(hex) { mutableStateOf(hex) }
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(24.dp)
        .background(color, RoundedCornerShape(2.dp))
        .border(1.dp, FmChipBorder, RoundedCornerShape(2.dp)),
    )
    Spacer(Modifier.width(10.dp))
    Text(
      text = stringResource(part.labelResource()),
      color = FmTextPrimary,
      fontSize = 12.sp,
      modifier = Modifier.weight(1f),
    )
    OutlinedTextField(
      value = hexInput,
      onValueChange = { raw ->
        val filtered = raw.uppercase(Locale.US)
          .filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
          .take(7)
        hexInput = filtered
        parseHexColor(filtered)?.let(onChange)
      },
      singleLine = true,
      modifier = Modifier.width(112.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FmTeal,
        unfocusedBorderColor = FmChipBorder,
        focusedTextColor = FmTextPrimary,
        unfocusedTextColor = FmTextPrimary,
        cursorColor = FmTeal,
      ),
    )
  }
}

private fun Windows98ColorPart.labelResource(): Int = when (this) {
  Windows98ColorPart.Desktop -> R.string.settings_windows98_desktop
  Windows98ColorPart.TitleBar -> R.string.settings_windows98_title_bar
  Windows98ColorPart.TitleText -> R.string.settings_windows98_title_text
  Windows98ColorPart.Window -> R.string.settings_windows98_window
  Windows98ColorPart.Panel -> R.string.settings_windows98_panel
  Windows98ColorPart.Text -> R.string.settings_windows98_text
  Windows98ColorPart.SecondaryText -> R.string.settings_windows98_secondary_text
  Windows98ColorPart.Highlight -> R.string.settings_windows98_highlight
  Windows98ColorPart.HighlightText -> R.string.settings_windows98_highlight_text
  Windows98ColorPart.Border -> R.string.settings_windows98_border
  Windows98ColorPart.Divider -> R.string.settings_windows98_divider
  Windows98ColorPart.Error -> R.string.settings_windows98_error
}

@Composable
private fun PixelArtPreview(
  colors: Map<Windows98ColorPart, Int>,
  darkTheme: Boolean,
) {
  val rows = listOf(
    "................",
    "..WWWWWWWWWWWW..",
    "..WTTTTTTTTTTW..",
    "..WTTTTTTTTTTW..",
    "..WPPPPPPPPPPW..",
    "..WPPXXPPPPPPW..",
    "..WPPPPPPXXPPW..",
    "..WWWWWWWWWWWW..",
    ".....W..W.......",
    "....WW..WW......",
  )
  val palette = mapOf(
    'W' to Windows98ColorPart.Window,
    'T' to Windows98ColorPart.TitleBar,
    'P' to Windows98ColorPart.Panel,
    'X' to Windows98ColorPart.Text,
  )
  val backgroundColor = Color(
    colors[Windows98ColorPart.Desktop] ?: Windows98ColorPart.Desktop.defaultColor(darkTheme),
  )
  Canvas(modifier = Modifier.size(80.dp, 50.dp)) {
    val cellWidth = size.width / 16f
    val cellHeight = size.height / 10f
    drawRect(backgroundColor)
    rows.forEachIndexed { y, row ->
      row.forEachIndexed { x, pixel ->
        palette[pixel]?.let { part ->
          drawRect(
            color = Color(colors[part] ?: part.defaultColor(darkTheme)),
            topLeft = Offset(x * cellWidth, y * cellHeight),
            size = Size(cellWidth, cellHeight),
          )
        }
      }
    }
  }
}

@Composable
private fun FolderColorCard(
  folderColorArgb: Int?,
  onSelectFolderColor: (Int?) -> Unit,
) {
  val effectiveArgb = folderColorArgb ?: DEFAULT_FOLDER_ARGB
  val red = (effectiveArgb shr 16) and 0xFF
  val green = (effectiveArgb shr 8) and 0xFF
  val blue = effectiveArgb and 0xFF
  val hexString = remember(effectiveArgb) {
    String.format(Locale.US, "#%02X%02X%02X", red, green, blue)
  }
  var hexInput by remember { mutableStateOf(hexString) }
  LaunchedEffect(hexString) {
    if (!hexInput.equals(hexString, ignoreCase = true)) {
      hexInput = hexString
    }
  }

  Surface(
    shape = RoundedCornerShape(3.dp),
    color = FmCardBg,
    border = BorderStroke(1.dp, FmTileBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Live preview row with current hex and Reset button.
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FolderRowIcon(modifier = Modifier.size(54.dp))
        Spacer(Modifier.width(8.dp))
        FolderRowIcon(modifier = Modifier.size(44.dp), badge = FolderBadge.Music)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = hexString,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = FmTextPrimary,
          )
          Text(
            text = "RGB($red, $green, $blue)",
            fontSize = 12.sp,
            color = FmTextSecondary,
          )
        }
        TextButton(
          onClick = { onSelectFolderColor(null) },
          enabled = folderColorArgb != null,
        ) {
          Text(
            text = stringResource(R.string.settings_folder_color_reset),
            color = if (folderColorArgb != null) FmTeal else FmTextSecondary.copy(alpha = 0.45f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      // Quick preset swatches.
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        folderColorPresets.forEach { preset ->
          val swatchColor = Color(preset ?: DEFAULT_FOLDER_ARGB)
          val selected = if (preset == null) {
            folderColorArgb == null
          } else {
            folderColorArgb == preset
          }
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(swatchColor)
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) FmTextPrimary else FmChipBorder,
                shape = CircleShape,
              )
              .clickable { onSelectFolderColor(preset) },
          )
        }
      }

      HorizontalDivider(color = FmDivider)

      // Full RGB sliders for complete color freedom.
      ColorChannelSlider(
        label = stringResource(R.string.settings_folder_color_red),
        value = red,
        accent = Color(0xFFEF5350),
        onChange = { newR ->
          onSelectFolderColor(Color(newR, green, blue).toArgb())
        },
      )
      ColorChannelSlider(
        label = stringResource(R.string.settings_folder_color_green),
        value = green,
        accent = Color(0xFF66BB6A),
        onChange = { newG ->
          onSelectFolderColor(Color(red, newG, blue).toArgb())
        },
      )
      ColorChannelSlider(
        label = stringResource(R.string.settings_folder_color_blue),
        value = blue,
        accent = Color(0xFF42A5F5),
        onChange = { newB ->
          onSelectFolderColor(Color(red, green, newB).toArgb())
        },
      )

      // Direct #RRGGBB hex input.
      OutlinedTextField(
        value = hexInput,
        onValueChange = { raw ->
          val filtered = raw.uppercase(Locale.US).filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
          hexInput = filtered
          parseHexColor(filtered)?.let { argb ->
            onSelectFolderColor(argb)
          }
        },
        label = { Text(stringResource(R.string.settings_folder_color_hex)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = FmTeal,
          unfocusedBorderColor = FmChipBorder,
          focusedLabelColor = FmTeal,
          unfocusedLabelColor = FmTextSecondary,
          focusedTextColor = FmTextPrimary,
          unfocusedTextColor = FmTextPrimary,
          cursorColor = FmTeal,
        ),
      )
    }
  }
}

@Composable
private fun ColorChannelSlider(
  label: String,
  value: Int,
  accent: Color,
  onChange: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = accent,
      modifier = Modifier.width(20.dp),
    )
    Slider(
      value = value.toFloat(),
      onValueChange = { onChange(it.roundToInt().coerceIn(0, 255)) },
      valueRange = 0f..255f,
      colors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent,
        inactiveTrackColor = accent.copy(alpha = 0.25f),
      ),
      modifier = Modifier.weight(1f),
    )
    Text(
      text = value.toString(),
      fontSize = 12.5.sp,
      color = FmTextSecondary,
      modifier = Modifier.width(34.dp),
    )
  }
}

private fun parseHexColor(text: String): Int? {
  val clean = text.trim().removePrefix("#")
  if (clean.length != 6) return null
  return clean.toIntOrNull(16)?.or(0xFF000000.toInt())
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820)
@Composable
fun CustomizationScreenDarkPreview() {
  FileManagerTheme(darkTheme = true, folderColorArgb = 0xFF2AB5A2.toInt()) {
    CustomizationContent(
      themeStyle = AppThemeStyle.Windows98,
      windows98Colors = emptyMap(),
      darkTheme = true,
      iconStyle = IconStyle.MaterialYou,
      transitionMode = TransitionMode.Fade,
      folderColorArgb = 0xFF2AB5A2.toInt(),
      materialYouColors = true,
      onSelectThemeStyle = {},
      onSetWindows98Color = { _, _ -> },
      onResetWindows98Colors = {},
      onSelectIconStyle = {},
      onSelectTransition = {},
      onSelectFolderColor = {},
      onToggleMaterialYouColors = {},
      onBack = {},
    )
  }
}
