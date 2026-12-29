package com.local.filemanager.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmTeal

// Canvas-drawn glyphs for the browser's file actions (24x24 logical space),
// matching the hand-drawn icon style used elsewhere in the app.

private inline fun DrawScope.opFrame24(block: DrawScope.() -> Unit) {
  val s = size.width / 24f
  scale(scaleX = s, scaleY = s, pivot = Offset.Zero) { block() }
}

private fun opCorner(r: Float) = CornerRadius(r, r)

@Composable
fun CopyGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Back sheet (only the part that peeks out behind the front sheet).
    val back = Path().apply {
      moveTo(8.6f, 7.2f)
      lineTo(8.6f, 5.9f)
      quadraticTo(8.6f, 3.8f, 10.7f, 3.8f)
      lineTo(17.4f, 3.8f)
      quadraticTo(19.5f, 3.8f, 19.5f, 5.9f)
      lineTo(19.5f, 14.8f)
      quadraticTo(19.5f, 16.9f, 17.4f, 16.9f)
      lineTo(16.2f, 16.9f)
    }
    drawPath(back, tint, style = stroke)
    drawRoundRect(
      color = tint,
      topLeft = Offset(4.2f, 7.2f),
      size = Size(11.8f, 13.4f),
      cornerRadius = opCorner(2.3f),
      style = stroke,
    )
  }
}

@Composable
fun CutGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(tint, radius = 2.8f, center = Offset(6.9f, 6.9f), style = stroke)
    drawCircle(tint, radius = 2.8f, center = Offset(6.9f, 17.1f), style = stroke)
    drawLine(tint, Offset(9.2f, 8.3f), Offset(19.4f, 16.5f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(tint, Offset(9.2f, 15.7f), Offset(19.4f, 7.5f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawCircle(tint, radius = 1.0f, center = Offset(12.1f, 12f))
  }
}

@Composable
fun PasteGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Board
    drawRoundRect(
      color = tint,
      topLeft = Offset(5f, 5.4f),
      size = Size(14f, 15f),
      cornerRadius = opCorner(2.3f),
      style = stroke,
    )
    // Clip at the top
    drawRoundRect(
      color = tint,
      topLeft = Offset(8.6f, 3.2f),
      size = Size(6.8f, 4f),
      cornerRadius = opCorner(1.5f),
    )
    // Sheet lines
    drawLine(tint, Offset(8.4f, 11.4f), Offset(15.6f, 11.4f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    drawLine(tint, Offset(8.4f, 14.8f), Offset(15.6f, 14.8f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    drawLine(tint, Offset(8.4f, 18.0f), Offset(13.2f, 18.0f), strokeWidth = 1.7f, cap = StrokeCap.Round)
  }
}

@Composable
fun RenameGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Pencil body
    val body = Path().apply {
      moveTo(4.6f, 19.4f)
      lineTo(5.5f, 15.3f)
      lineTo(15.4f, 5.4f)
      lineTo(18.6f, 8.6f)
      lineTo(8.7f, 18.5f)
      close()
    }
    drawPath(body, tint, style = stroke)
    drawLine(tint, Offset(13.2f, 7.6f), Offset(16.4f, 10.8f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    // Baseline
    drawLine(tint, Offset(5.2f, 21.2f), Offset(18.8f, 21.2f), strokeWidth = 1.7f, cap = StrokeCap.Round)
  }
}

@Composable
fun ShareGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    drawLine(tint, Offset(8.5f, 10.9f), Offset(15.2f, 6.9f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    drawLine(tint, Offset(8.5f, 13.1f), Offset(15.2f, 17.1f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    drawCircle(tint, radius = 2.7f, center = Offset(17.3f, 5.7f))
    drawCircle(tint, radius = 2.7f, center = Offset(6.5f, 12f))
    drawCircle(tint, radius = 2.7f, center = Offset(17.3f, 18.3f))
  }
}

@Composable
fun OpenWithGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(24.dp)) {
  opFrame24 {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Window with an open top-right corner
    val box = Path().apply {
      moveTo(11.2f, 5.2f)
      lineTo(6.9f, 5.2f)
      quadraticTo(4.8f, 5.2f, 4.8f, 7.3f)
      lineTo(4.8f, 17.1f)
      quadraticTo(4.8f, 19.2f, 6.9f, 19.2f)
      lineTo(16.7f, 19.2f)
      quadraticTo(18.8f, 19.2f, 18.8f, 17.1f)
      lineTo(18.8f, 12.8f)
    }
    drawPath(box, tint, style = stroke)
    // Arrow pointing out to the top right
    drawLine(tint, Offset(10.4f, 13.6f), Offset(19.2f, 4.8f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(tint, Offset(13.8f, 4.8f), Offset(19.2f, 4.8f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(tint, Offset(19.2f, 4.8f), Offset(19.2f, 10.2f), strokeWidth = 1.9f, cap = StrokeCap.Round)
  }
}

/** Round checkbox shown on the right side of browser rows while selecting items. */
@Composable
fun SelectionCheckGlyph(selected: Boolean, modifier: Modifier = Modifier.size(22.dp)) {
  val accent = FmTeal
  val idle = FmChipBorder
  Canvas(modifier) {
    val radius = size.minDimension / 2f
    if (selected) {
      drawCircle(color = accent, radius = radius)
      val w = size.width
      val h = size.height
      val check = Path().apply {
        moveTo(w * 0.27f, h * 0.52f)
        lineTo(w * 0.43f, h * 0.68f)
        lineTo(w * 0.74f, h * 0.34f)
      }
      drawPath(
        path = check,
        color = Color.White,
        style = Stroke(width = size.minDimension * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    } else {
      drawCircle(
        color = idle,
        radius = radius - 1.2.dp.toPx(),
        style = Stroke(width = 1.6.dp.toPx()),
      )
    }
  }
}
