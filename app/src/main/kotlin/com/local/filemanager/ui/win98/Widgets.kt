package com.local.filemanager.ui.win98

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.local.filemanager.R
import kotlin.math.roundToInt

internal val Face = Color(0xffc0c0c0)
internal val Shade = Color(0xff808080)
internal val Ink = Color.Black
internal val Paper = Color.White
internal val Navy = Color(0xff000080)
internal val Teal = Color(0xff008080)
private val caption = Brush.horizontalGradient(listOf(Navy, Color(0xff1084d0)))

internal fun Modifier.edge(inset: Boolean = false, flat: Boolean = false) = drawBehind {
  val unit = 1.dp.toPx().roundToInt().coerceAtLeast(1).toFloat()
  fun layer(d: Float, high: Color, low: Color) {
    val w = size.width - 2 * d
    val h = size.height - 2 * d
    drawRect(low, androidx.compose.ui.geometry.Offset(d, size.height - d - unit), androidx.compose.ui.geometry.Size(w, unit))
    drawRect(low, androidx.compose.ui.geometry.Offset(size.width - d - unit, d), androidx.compose.ui.geometry.Size(unit, h))
    drawRect(high, androidx.compose.ui.geometry.Offset(d, d), androidx.compose.ui.geometry.Size(w - unit, unit))
    drawRect(high, androidx.compose.ui.geometry.Offset(d, d), androidx.compose.ui.geometry.Size(unit, h - unit))
  }
  if (inset) {
    layer(0f, Shade, Paper)
    if (!flat) layer(unit, Ink, Color(0xffdfdfdf))
  } else {
    layer(0f, Paper, if (flat) Shade else Ink)
    if (!flat) layer(unit, Color(0xffdfdfdf), Shade)
  }
}.padding(if (flat) 1.dp else 2.dp)

private fun Modifier.focused(enabled: Boolean) = if (!enabled) this else drawBehind {
  val dash = 1.dp.toPx()
  drawRect(Ink, style = Stroke(dash, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))))
}

@Composable
internal fun Pixel(id: Int, size: Int = 24, index: Int = -1) {
  val image = ImageBitmap.imageResource(id)
  val width = if (index >= 0) 20 else image.width
  val height = if (index >= 0) 20 else image.height
  Canvas(Modifier.size(size.dp, (size * height.toFloat() / width).dp)) {
    drawImage(image, srcOffset = IntOffset(index.coerceAtLeast(0) * 20, 0), srcSize = IntSize(width, height),
      dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt()), filterQuality = FilterQuality.None)
  }
}

@Composable
internal fun Label(
  text: String, modifier: Modifier = Modifier, color: Color = Ink, bold: Boolean = false,
  lines: Int = 1, center: Boolean = false, size: Float = 15f,
) {
  Text(text, modifier, color = color, fontSize = size.sp, lineHeight = (size + 4).sp, letterSpacing = 0.sp,
    fontFamily = DesktopFont, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    maxLines = lines, overflow = TextOverflow.Ellipsis, textAlign = if (center) TextAlign.Center else TextAlign.Start)
}

@Composable
internal fun Button98(
  click: () -> Unit, modifier: Modifier = Modifier, label: String? = null,
  active: Boolean = false, enabled: Boolean = true, flat: Boolean = false,
  sound: Int = R.raw.w98_start, content: @Composable RowScope.() -> Unit,
) {
  val win = LocalWindows.current
  val source = remember { MutableInteractionSource() }
  val down by source.collectIsPressedAsState()
  val focus by source.collectIsFocusedAsState()
  val press = active || down
  val border = if (flat && !press && !focus) Modifier.padding(2.dp) else Modifier.edge(press)
  Box(modifier.heightIn(min = 46.dp).semantics {
    if (label != null) contentDescription = label
    if (active) selected = true
  }.clickable(source, null, enabled = enabled, role = Role.Button) {
    if (sound != 0) win?.play(sound)
    click()
  }, contentAlignment = Alignment.Center) {
    Row(Modifier.fillMaxWidth().background(if (active) Color(0xffdfdfdf) else Face)
      .then(border).padding(2.dp).focused(focus).heightIn(min = 30.dp)
      .offset(if (press) 1.dp else 0.dp, if (press) 1.dp else 0.dp)
      .graphicsLayer { alpha = if (enabled) 1f else .42f },
      verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, content = content)
  }
}

@Composable
internal fun Press(text: String, click: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
  Button98(click, modifier.widthIn(min = 86.dp).width(IntrinsicSize.Max), enabled = enabled) {
    Label(text, Modifier.padding(horizontal = 5.dp), center = true, lines = 2)
  }
}

@Composable
internal fun Check(text: String, checked: Boolean, change: (Boolean) -> Unit, modifier: Modifier = Modifier) {
  Row(modifier.heightIn(min = 48.dp).semantics {
    toggleableState = androidx.compose.ui.state.ToggleableState(checked)
  }.clickable(role = Role.Checkbox) { change(!checked) }, verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.size(21.dp).edge(true).background(Paper), contentAlignment = Alignment.Center) {
      if (checked) Mark()
    }
    Label(text, Modifier.padding(start = 9.dp), lines = 3)
  }
}

@Composable
private fun Mark() {
  Canvas(Modifier.size(13.dp)) {
    val u = size.width / 13
    for (i in 0..10) {
      val y = if (i < 4) 4 + i else 11 - i
      drawRect(Ink, androidx.compose.ui.geometry.Offset(u * (i + 1), u * y), androidx.compose.ui.geometry.Size(u, 3 * u))
    }
  }
}

@Composable
internal fun Title(icon: Int, title: String, close: () -> Unit, controls: Boolean = false, zoom: (() -> Unit)? = null, restored: Boolean = false) {
  val win = LocalWindows.current
  Row(Modifier.fillMaxWidth().background(caption).padding(start = 7.dp, end = 2.dp),
    verticalAlignment = Alignment.CenterVertically) {
    Pixel(icon, 22)
    Label(title, Modifier.padding(start = 6.dp).weight(1f), Paper, bold = true, size = 16.5f)
    @Composable fun Control(action: () -> Unit, desc: Int, kind: Int) {
      Button98(action, Modifier.width(42.dp).padding(horizontal = 2.dp), stringResource(desc)) {
        Canvas(Modifier.size(15.dp)) {
          val u = this.size.width / 15
          fun rect(x: Int, y: Int, w: Int, h: Int) = drawRect(Ink,
            androidx.compose.ui.geometry.Offset(x * u, y * u), androidx.compose.ui.geometry.Size(w * u, h * u))
          when (kind) {
            0 -> rect(1, 11, 10, 3)
            1 -> { rect(0, 0, 15, 3); rect(0, 13, 15, 2); rect(0, 0, 2, 15); rect(13, 0, 2, 15) }
            3 -> {
              rect(4, 0, 11, 3); rect(4, 3, 2, 1); rect(13, 3, 2, 8); rect(11, 9, 2, 2)
              rect(0, 4, 11, 3); rect(0, 7, 2, 8); rect(9, 7, 2, 8); rect(2, 13, 7, 2)
            }
            else -> for (i in 1..12) { rect(i, i, 3, 2); rect(13 - i, i, 3, 2) }
          }
        }
      }
    }
    if (controls) Control({ win?.minimize() }, R.string.w98_minimize, 0)
    if (zoom != null) Control(zoom, if (restored) R.string.w98_restore else R.string.w98_maximize, if (restored) 3 else 1)
    Control(close, R.string.properties_close, 2)
  }
}

@Composable
internal fun Window(
  icon: Int, title: String, close: () -> Unit, modifier: Modifier = Modifier,
  zoom: (() -> Unit)? = null, restored: Boolean = false, snack: SnackbarHostState? = null, body: @Composable ColumnScope.() -> Unit,
) {
  Box(modifier.fillMaxSize().background(Face).edge()) {
    Column(Modifier.fillMaxSize()) {
      Title(icon, title, close, true, zoom, restored)
      body()
    }
    if (snack != null) Feedback(snack)
  }
}

@Composable
internal fun BoxScope.Feedback(state: SnackbarHostState) {
  SnackbarHost(state, Modifier.align(Alignment.BottomCenter).padding(10.dp)) { data ->
    Box(Modifier.background(Color(0xffffffdc)).border(1.dp, Ink).padding(10.dp)) {
      Label(data.visuals.message, lines = 5)
    }
  }
}

@Composable
internal fun Prompt(icon: Int, title: String, close: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
  Dialog(close, DialogProperties(usePlatformDefaultWidth = false)) {
    Column(Modifier.padding(14.dp).widthIn(max = 440.dp).fillMaxWidth().background(Face).edge()) {
      Title(icon, title, close)
      Column(Modifier.padding(horizontal = 12.dp, vertical = 7.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp), content = body)
    }
  }
}

@Composable
internal fun Field(value: String, change: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
  BasicTextField(value, change, singleLine = true, enabled = enabled,
    textStyle = TextStyle(color = Ink, fontSize = 16.sp, fontFamily = DesktopFont),
    modifier = modifier.semantics { contentDescription = label }.heightIn(min = 44.dp)
      .edge(true).background(Paper).padding(horizontal = 7.dp, vertical = 8.dp),
    decorationBox = { input -> Box(contentAlignment = Alignment.CenterStart) {
      if (value.isEmpty()) Label(label, color = Color.DarkGray)
      input()
    } })
}

@Composable
internal fun Menu(name: String, items: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit) {
  val win = LocalWindows.current
  var open by remember { mutableStateOf(false) }
  Box {
    Button98({ open = !open }, Modifier.width(IntrinsicSize.Max).widthIn(min = 48.dp),
      active = open, flat = true) { Label(name, Modifier.padding(horizontal = 6.dp)) }
    if (open) Popup(alignment = Alignment.TopStart, offset = IntOffset(0, with(androidx.compose.ui.platform.LocalDensity.current) { 43.dp.roundToPx() }),
      onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
      Column(Modifier.widthIn(max = 286.dp).width(IntrinsicSize.Max).heightIn(max = 388.dp)
        .background(Face).edge().verticalScroll(rememberScrollState())) {
        items { open = false; win?.play() }
      }
    }
  }
}

@Composable
internal fun Choice(
  name: String, icon: Int? = null, checked: Boolean = false, enabled: Boolean = true, click: () -> Unit,
) {
  val source = remember { MutableInteractionSource() }
  val down by source.collectIsPressedAsState()
  val focus by source.collectIsFocusedAsState()
  val lit = down || focus
  Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).background(if (lit) Navy else Color.Transparent)
    .clickable(source, null, enabled = enabled, role = Role.Button, onClick = click)
    .padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.width(32.dp), contentAlignment = Alignment.Center) {
      if (checked) Mark() else if (icon != null) Pixel(icon, 25)
    }
    Label(name, Modifier.padding(start = 6.dp), when { lit -> Paper; enabled -> Ink; else -> Color.DarkGray }, lines = 2)
  }
}

@Composable
internal fun Rule() {
  Spacer(Modifier.fillMaxWidth().height(2.dp).background(Brush.verticalGradient(listOf(Shade, Paper))))
}

@Composable
internal fun Status(left: String, right: String = "") {
  Row(Modifier.padding(top = 3.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
    Label(left, Modifier.weight(1f).edge(true, true).padding(6.dp, 4.dp), size = 14f)
    if (right.isNotBlank()) Label(right, Modifier.widthIn(max = 162.dp).edge(true, true).padding(6.dp, 4.dp), size = 14f)
  }
}
