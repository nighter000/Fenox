package com.local.filemanager.data

enum class AppThemeStyle { Modern, Windows98 }

enum class Windows98ColorPart(
  val preferenceKey: String,
  val lightDefault: Int,
  val darkDefault: Int,
) {
  Desktop("desktop", 0xFF008080.toInt(), 0xFF004040.toInt()),
  TitleBar("title_bar", 0xFF000080.toInt(), 0xFF000040.toInt()),
  TitleText("title_text", 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt()),
  Window("window", 0xFFC0C0C0.toInt(), 0xFF383838.toInt()),
  Panel("panel", 0xFFDFDFDF.toInt(), 0xFF2B2B2B.toInt()),
  Text("text", 0xFF000000.toInt(), 0xFFFFFFFF.toInt()),
  SecondaryText("secondary_text", 0xFF404040.toInt(), 0xFFCCCCCC.toInt()),
  Highlight("highlight", 0xFF000080.toInt(), 0xFF3F75C5.toInt()),
  HighlightText("highlight_text", 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt()),
  Border("border", 0xFF808080.toInt(), 0xFF777777.toInt()),
  Divider("divider", 0xFF808080.toInt(), 0xFF555555.toInt()),
  Error("error", 0xFFB00020.toInt(), 0xFFFF6B6B.toInt()),
  ;

  fun defaultColor(dark: Boolean): Int = if (dark) darkDefault else lightDefault
}
