package com.local.filemanager.ui.player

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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// Canvas-drawn playback, gesture and rotate glyphs (24x24 logical space),
// matching the hand-drawn icon style used elsewhere in the app.

private inline fun DrawScope.frame24(block: DrawScope.() -> Unit) {
  val s = size.width / 24f
  scale(scaleX = s, scaleY = s, pivot = Offset.Zero) { block() }
}

private fun corner(r: Float) = CornerRadius(r, r)

private fun polar(cx: Float, cy: Float, r: Float, degrees: Float): Offset {
  val rad = Math.toRadians(degrees.toDouble())
  return Offset(cx + r * cos(rad).toFloat(), cy + r * sin(rad).toFloat())
}

private fun DrawScope.triangle(tip: Offset, dirDegrees: Float, length: Float, halfWidth: Float, color: Color) {
  val rad = Math.toRadians(dirDegrees.toDouble())
  val dx = cos(rad).toFloat()
  val dy = sin(rad).toFloat()
  val bx = tip.x - dx * length
  val by = tip.y - dy * length
  val nx = -dy
  val ny = dx
  val path = Path().apply {
    moveTo(tip.x, tip.y)
    lineTo(bx + nx * halfWidth, by + ny * halfWidth)
    lineTo(bx - nx * halfWidth, by - ny * halfWidth)
    close()
  }
  drawPath(path, color)
}

/** Filled triangle with soft rounded corners. */
private fun DrawScope.roundedTriangle(points: List<Offset>, color: Color) {
  val path = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (p in points.drop(1)) lineTo(p.x, p.y)
    close()
  }
  drawPath(path, color)
  drawPath(path, color, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
}

@Composable
fun PlayGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    roundedTriangle(listOf(Offset(7.8f, 5.0f), Offset(19.2f, 12f), Offset(7.8f, 19.0f)), tint)
  }
}

@Composable
fun PauseGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    drawRoundRect(tint, Offset(5.8f, 5f), Size(4.4f, 14f), corner(1.6f))
    drawRoundRect(tint, Offset(13.8f, 5f), Size(4.4f, 14f), corner(1.6f))
  }
}

@Composable
fun ReplayGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    drawArc(
      color = tint,
      startAngle = -65f,
      sweepAngle = 285f,
      useCenter = false,
      topLeft = Offset(4f, 4f),
      size = Size(16f, 16f),
      style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
    val end = polar(12f, 12f, 8f, 220f)
    triangle(end + polar(0f, 0f, 1.6f, 310f), 310f, 5f, 3.1f, tint)
    roundedTriangle(listOf(Offset(10.2f, 8.9f), Offset(15.4f, 12f), Offset(10.2f, 15.1f)), tint)
  }
}

@Composable
fun SkipPreviousGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    drawRoundRect(tint, Offset(5.2f, 5.6f), Size(3.1f, 12.8f), corner(1.4f))
    roundedTriangle(listOf(Offset(18.8f, 5.6f), Offset(9.4f, 12f), Offset(18.8f, 18.4f)), tint)
  }
}

@Composable
fun SkipNextGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    drawRoundRect(tint, Offset(15.7f, 5.6f), Size(3.1f, 12.8f), corner(1.4f))
    roundedTriangle(listOf(Offset(5.2f, 5.6f), Offset(14.6f, 12f), Offset(5.2f, 18.4f)), tint)
  }
}

@Composable
fun ShuffleGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    val stroke = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Top-left to bottom-right arrow.
    val down = Path().apply {
      moveTo(3.6f, 7.2f)
      lineTo(7.4f, 7.2f)
      cubicTo(10.8f, 7.2f, 12.8f, 16.8f, 16.2f, 16.8f)
      lineTo(19.2f, 16.8f)
    }
    drawPath(down, tint, style = stroke)
    triangle(Offset(21.2f, 16.8f), 0f, 4.2f, 2.7f, tint)
    // Bottom-left to top-right arrow.
    val up = Path().apply {
      moveTo(3.6f, 16.8f)
      lineTo(7.4f, 16.8f)
      cubicTo(10.8f, 16.8f, 12.8f, 7.2f, 16.2f, 7.2f)
      lineTo(19.2f, 7.2f)
    }
    drawPath(up, tint, style = stroke)
    triangle(Offset(21.2f, 7.2f), 0f, 4.2f, 2.7f, tint)
  }
}

@Composable
fun RepeatGlyph(
  modifier: Modifier = Modifier.size(24.dp),
  tint: Color = Color.White,
  one: Boolean = false,
) = Canvas(modifier) {
  frame24 {
    val stroke = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val top = Path().apply {
      moveTo(6.2f, 12.2f)
      lineTo(6.2f, 8.7f)
      quadraticTo(6.2f, 6.8f, 8.1f, 6.8f)
      lineTo(15.2f, 6.8f)
    }
    drawPath(top, tint, style = stroke)
    triangle(Offset(19.6f, 6.8f), 0f, 4.6f, 3f, tint)
    val bottom = Path().apply {
      moveTo(17.8f, 11.8f)
      lineTo(17.8f, 15.3f)
      quadraticTo(17.8f, 17.2f, 15.9f, 17.2f)
      lineTo(8.8f, 17.2f)
    }
    drawPath(bottom, tint, style = stroke)
    triangle(Offset(4.4f, 17.2f), 180f, 4.6f, 3f, tint)
    if (one) {
      drawLine(tint, Offset(12f, 10.3f), Offset(12f, 13.9f), strokeWidth = 1.7f, cap = StrokeCap.Round)
      drawLine(tint, Offset(10.6f, 11.3f), Offset(12f, 10.3f), strokeWidth = 1.7f, cap = StrokeCap.Round)
      drawLine(tint, Offset(10.7f, 13.9f), Offset(13.3f, 13.9f), strokeWidth = 1.7f, cap = StrokeCap.Round)
    }
  }
}

@Composable
fun RotateGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    // Portrait phone outline.
    drawRoundRect(
      color = tint,
      topLeft = Offset(8.4f, 5f),
      size = Size(7.2f, 14f),
      cornerRadius = corner(1.8f),
      style = Stroke(width = 1.9f),
    )
    drawLine(tint, Offset(10.8f, 7.3f), Offset(13.2f, 7.3f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    // Curved rotation arrow around it.
    drawArc(
      color = tint,
      startAngle = -35f,
      sweepAngle = 255f,
      useCenter = false,
      topLeft = Offset(1.6f, 1.6f),
      size = Size(20.8f, 20.8f),
      style = Stroke(width = 1.9f, cap = StrokeCap.Round),
    )
    val end = polar(12f, 12f, 10.4f, 220f)
    triangle(end + polar(0f, 0f, 1.6f, 310f), 310f, 4.4f, 2.7f, tint)
  }
}

/** Beamed double note used as cover-art placeholder. */
@Composable
fun NoteGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    val beam = Path().apply {
      moveTo(8.6f, 6.6f)
      lineTo(19.4f, 3.8f)
      lineTo(19.4f, 7.4f)
      lineTo(8.6f, 10.2f)
      close()
    }
    drawPath(beam, tint)
    drawRoundRect(tint, Offset(8.0f, 7.4f), Size(2.5f, 11.4f), corner(1.2f))
    drawRoundRect(tint, Offset(16.9f, 5.0f), Size(2.5f, 10.8f), corner(1.2f))
    rotate(-20f, pivot = Offset(6.6f, 18.8f)) {
      drawOval(tint, topLeft = Offset(3.0f, 16.4f), size = Size(7.2f, 4.9f))
    }
    rotate(-20f, pivot = Offset(15.5f, 16.4f)) {
      drawOval(tint, topLeft = Offset(11.9f, 14.0f), size = Size(7.2f, 4.9f))
    }
  }
}

@Composable
fun BrightnessGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) = Canvas(modifier) {
  frame24 {
    drawCircle(tint, radius = 3.3f, center = Offset(12f, 12f))
    for (i in 0 until 8) {
      val a = i * 45f
      drawLine(
        color = tint,
        start = polar(12f, 12f, 5.6f, a),
        end = polar(12f, 12f, 8.6f, a),
        strokeWidth = 2f,
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun VolumeGlyph(
  modifier: Modifier = Modifier.size(24.dp),
  tint: Color = Color.White,
  muted: Boolean = false,
) = Canvas(modifier) {
  frame24 {
    val speaker = Path().apply {
      moveTo(3.6f, 9.4f)
      lineTo(7.2f, 9.4f)
      lineTo(11.4f, 5.4f)
      lineTo(11.4f, 18.6f)
      lineTo(7.2f, 14.6f)
      lineTo(3.6f, 14.6f)
      close()
    }
    drawPath(speaker, tint)
    drawPath(speaker, tint, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    if (muted) {
      drawLine(tint, Offset(14.6f, 9.2f), Offset(20.2f, 14.8f), strokeWidth = 2f, cap = StrokeCap.Round)
      drawLine(tint, Offset(20.2f, 9.2f), Offset(14.6f, 14.8f), strokeWidth = 2f, cap = StrokeCap.Round)
    } else {
      drawArc(
        color = tint,
        startAngle = -52f,
        sweepAngle = 104f,
        useCenter = false,
        topLeft = Offset(11.4f, 8f),
        size = Size(6.4f, 8f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round),
      )
      drawArc(
        color = tint,
        startAngle = -50f,
        sweepAngle = 100f,
        useCenter = false,
        topLeft = Offset(11.2f, 5.6f),
        size = Size(11f, 12.8f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round),
      )
    }
  }
}
