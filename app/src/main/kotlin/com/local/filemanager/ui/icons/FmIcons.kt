package com.local.filemanager.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.local.filemanager.data.AnalysisCategory
import com.local.filemanager.data.MediaKind
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.LocalFolderColor
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

/** Runs [block] in a 64x64 logical coordinate space regardless of the canvas size. */
private inline fun DrawScope.frame(block: DrawScope.() -> Unit) {
  val s = size.width / 64f
  scale(scaleX = s, scaleY = s, pivot = Offset.Zero) { block() }
}

/** Runs [block] in a 24x24 logical coordinate space (small glyphs). */
private inline fun DrawScope.frame24(block: DrawScope.() -> Unit) {
  val s = size.width / 24f
  scale(scaleX = s, scaleY = s, pivot = Offset.Zero) { block() }
}

private fun vGrad(start: Color, end: Color, top: Float, bottom: Float): Brush =
  Brush.verticalGradient(listOf(start, end), startY = top, endY = bottom)

private fun corner(radius: Float) = CornerRadius(radius, radius)

private fun polar(cx: Float, cy: Float, r: Float, degrees: Float): Offset {
  val rad = Math.toRadians(degrees.toDouble())
  return Offset(cx + r * cos(rad).toFloat(), cy + r * sin(rad).toFloat())
}

// Palette ------------------------------------------------------------------

private val PurpleTop = Color(0xFFA15BE0)
private val PurpleBottom = Color(0xFF7433BD)
private val GreenTop = Color(0xFF35D694)
private val GreenBottom = Color(0xFF0F9E64)
private val RedTop = Color(0xFFEF5350)
private val RedBottom = Color(0xFFB71C1C)
private val BlueTop = Color(0xFF42A5F5)
private val BlueBottom = Color(0xFF1565C0)
private val OrangeTop = Color(0xFFFB8C00)
private val OrangeBottom = Color(0xFFE65100)

// ---------------------------------------------------------------------------
// Home category icons (64dp)
// ---------------------------------------------------------------------------

@Composable
fun StorageIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    // Soft ground shadow
    drawOval(Color(0x16000000), topLeft = Offset(13f, 52.5f), size = Size(38f, 5.5f))
    // Body
    drawRoundRect(
      brush = vGrad(Color(0xFFEFEFEF), Color(0xFFC9C9C9), top = 11f, bottom = 51f),
      topLeft = Offset(11f, 11f),
      size = Size(42f, 40f),
      cornerRadius = corner(5.5f),
    )
    // Top gloss
    drawRoundRect(
      color = Color.White.copy(alpha = 0.7f),
      topLeft = Offset(14.5f, 13.5f),
      size = Size(35f, 2f),
      cornerRadius = corner(1f),
    )
    // Bottom front lip
    drawRoundRect(
      brush = vGrad(Color(0xFFBFBFBF), Color(0xFF9C9C9C), top = 37f, bottom = 51f),
      topLeft = Offset(11f, 37f),
      size = Size(42f, 14f),
      cornerRadius = corner(4.5f),
    )
    drawLine(Color(0x33808080), Offset(11.5f, 37f), Offset(52.5f, 37f), strokeWidth = 1f)
    // Green activity LED
    drawRoundRect(
      brush = Brush.horizontalGradient(listOf(Color(0xFF86E676), Color(0xFF45B83B))),
      topLeft = Offset(16f, 42.2f),
      size = Size(9.5f, 4.2f),
      cornerRadius = corner(2.1f),
    )
    // Slot
    drawLine(Color(0x80808080), Offset(34f, 44.3f), Offset(48f, 44.3f), strokeWidth = 1.7f, cap = StrokeCap.Round)
  }
}

@Composable
fun DownloadIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    // White page behind the folder
    drawRoundRect(Color.White, Offset(35f, 13f), Size(19f, 27f), corner(2f))
    drawRoundRect(Color(0xFFD2D2D2), Offset(35f, 13f), Size(19f, 27f), corner(2f), style = Stroke(1.4f))
    drawLine(Color(0xFFBDBDBD), Offset(40f, 19f), Offset(49f, 19f), strokeWidth = 1.6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFBDBDBD), Offset(40f, 23f), Offset(49f, 23f), strokeWidth = 1.6f, cap = StrokeCap.Round)
    // Folder back with tab
    val back = Path().apply {
      moveTo(6f, 19f)
      lineTo(23f, 19f)
      lineTo(27.5f, 23.5f)
      lineTo(52f, 23.5f)
      lineTo(52f, 52f)
      lineTo(6f, 52f)
      close()
    }
    drawPath(back, color = Color(0xFFDD8B10))
    // Folder front
    drawRoundRect(
      brush = vGrad(Color(0xFFFFCC60), Color(0xFFF3A21B), top = 25f, bottom = 55f),
      topLeft = Offset(6f, 26f),
      size = Size(44f, 29f),
      cornerRadius = corner(4f),
    )
    // Blue circular download badge
    drawCircle(
      brush = Brush.linearGradient(
        listOf(Color(0xFF4CA6F2), Color(0xFF2070C8)),
        start = Offset(15f, 25f),
        end = Offset(38f, 49f),
      ),
      radius = 12.5f,
      center = Offset(26f, 37f),
    )
    drawCircle(Color.White, radius = 10.2f, center = Offset(26f, 37f))
    val blue = Color(0xFF2070C8)
    drawLine(blue, Offset(26f, 30.2f), Offset(26f, 42.4f), strokeWidth = 2.9f, cap = StrokeCap.Round)
    drawLine(blue, Offset(20.8f, 37.4f), Offset(26f, 43f), strokeWidth = 2.9f, cap = StrokeCap.Round)
    drawLine(blue, Offset(31.2f, 37.4f), Offset(26f, 43f), strokeWidth = 2.9f, cap = StrokeCap.Round)
  }
}

@Composable
fun StorageAnalysisIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val c = Offset(32f, 32f)
    val r = 22f
    drawCircle(Color(0xFFC2C2C2), radius = r, center = c)
    // Dark slice (top-right)
    drawArc(Color(0xFF5F5F5F), startAngle = -72f, sweepAngle = 96f, useCenter = true, topLeft = Offset(10f, 10f), size = Size(44f, 44f))
    // Light slice (top-left)
    drawArc(Color(0xFFE9E9E9), startAngle = -160f, sweepAngle = 78f, useCenter = true, topLeft = Offset(10f, 10f), size = Size(44f, 44f))
    // Mid-tone highlight slice (bottom-left)
    drawArc(Color(0xFFA8A8A8), startAngle = 96f, sweepAngle = 52f, useCenter = true, topLeft = Offset(10f, 10f), size = Size(44f, 44f))
    // White separators
    listOf(-160f, -82f, -72f, 24f, 96f, 148f).forEach { angle ->
      drawLine(Color.White, c, polar(32f, 32f, r, angle), strokeWidth = 1.6f, cap = StrokeCap.Round)
    }
    drawCircle(Color.White, radius = r, center = c, style = Stroke(1.4f))
  }
}

@Composable
fun ImagesIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val purple = Brush.linearGradient(listOf(PurpleTop, PurpleBottom), start = Offset(8f, 10f), end = Offset(56f, 54f))
    drawRoundRect(
      brush = purple,
      topLeft = Offset(8.5f, 12f),
      size = Size(47f, 40f),
      cornerRadius = corner(7f),
      style = Stroke(width = 3.6f, join = StrokeJoin.Round),
    )
    // Sun
    drawCircle(Color(0xFF8B47D1), radius = 3.7f, center = Offset(22f, 23.5f))
    // Mountains
    val mountains = Path().apply {
      moveTo(13f, 46.5f)
      lineTo(25.5f, 32f)
      lineTo(33f, 40f)
      lineTo(39.5f, 33.5f)
      lineTo(51f, 46.5f)
      close()
    }
    drawPath(mountains, brush = Brush.verticalGradient(listOf(Color(0xFF9B59D8), Color(0xFF6C2FB5)), startY = 32f, endY = 47f))
  }
}

@Composable
fun AudioIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val green = vGrad(Color(0xFF3BDD9B), Color(0xFF0E9E63), top = 12f, bottom = 54f)
    // Beam
    val beam = Path().apply {
      moveTo(29f, 21f)
      lineTo(52.5f, 14.5f)
      lineTo(52.5f, 22f)
      lineTo(29f, 28.5f)
      close()
    }
    drawPath(beam, brush = green)
    // Stems
    drawRoundRect(green, Offset(27f, 21.5f), Size(4.6f, 24f), corner(2.3f))
    drawRoundRect(green, Offset(50f, 15f), Size(4.6f, 24f), corner(2.3f))
    // Note heads
    rotate(-20f, pivot = Offset(22f, 45.5f)) {
      drawOval(green, topLeft = Offset(12.5f, 40f), size = Size(15.5f, 11f))
    }
    rotate(-20f, pivot = Offset(45f, 39f)) {
      drawOval(green, topLeft = Offset(35.5f, 33.5f), size = Size(15.5f, 11f))
    }
  }
}

@Composable
fun VideoIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    drawRoundRect(
      brush = vGrad(RedTop, RedBottom, top = 10f, bottom = 54f),
      topLeft = Offset(8f, 10f),
      size = Size(48f, 44f),
      cornerRadius = corner(5.5f),
    )
    // Film window
    drawRoundRect(Color.White, Offset(19f, 14f), Size(26f, 36f), corner(2.5f))
    val tri = Path().apply {
      moveTo(29.5f, 26f)
      lineTo(38.5f, 32f)
      lineTo(29.5f, 38f)
      close()
    }
    drawPath(tri, Color(0xFFD32F2F))
    // Sprocket holes
    for (i in 0..4) {
      val y = 14.4f + i * 7.3f
      drawRoundRect(Color.White.copy(alpha = 0.92f), Offset(11.5f, y), Size(4.2f, 4.6f), corner(1.1f))
      drawRoundRect(Color.White.copy(alpha = 0.92f), Offset(48.3f, y), Size(4.2f, 4.6f), corner(1.1f))
    }
  }
}

@Composable
fun DocumentsIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val blue = Brush.linearGradient(listOf(Color(0xFF3E9FF6), Color(0xFF1560B8)), start = Offset(10f, 10f), end = Offset(54f, 54f))
    drawRoundRect(
      brush = blue,
      topLeft = Offset(10.5f, 10.5f),
      size = Size(43f, 43f),
      cornerRadius = corner(8f),
      style = Stroke(width = 3.6f),
    )
    val lines = listOf(21.5f to 43.5f, 28.2f to 43.5f, 34.9f to 35f, 41.6f to 42f)
    for ((y, endX) in lines) {
      drawLine(blue, Offset(20.5f, y), Offset(endX, y), strokeWidth = 3f, cap = StrokeCap.Round)
    }
  }
}

@Composable
fun AppsIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val green = vGrad(Color(0xFF9BD65A), Color(0xFF5E9C26), top = 10f, bottom = 57f)
    // Antennas
    drawLine(green, Offset(25.5f, 18f), Offset(21.5f, 11.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    drawLine(green, Offset(38.5f, 18f), Offset(42.5f, 11.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    // Head dome
    drawArc(green, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(19.5f, 15.5f), size = Size(25f, 24f))
    // Eyes
    drawCircle(Color.White, radius = 1.7f, center = Offset(27f, 23f))
    drawCircle(Color.White, radius = 1.7f, center = Offset(37f, 23f))
    // Arms
    drawRoundRect(green, Offset(13.2f, 31f), Size(4.8f, 12.5f), corner(2.4f))
    drawRoundRect(green, Offset(46f, 31f), Size(4.8f, 12.5f), corner(2.4f))
    // Body
    drawRoundRect(green, Offset(19.5f, 30f), Size(25f, 19.5f), corner(3.2f))
    // Legs
    drawRoundRect(green, Offset(23.8f, 47f), Size(4.8f, 9.5f), corner(2.4f))
    drawRoundRect(green, Offset(35.4f, 47f), Size(4.8f, 9.5f), corner(2.4f))
  }
}

@Composable
fun NewFilesIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val gray = vGrad(Color(0xFF787878), Color(0xFF464646), top = 7f, bottom = 56f)
    // Crown
    drawRoundRect(gray, Offset(27.5f, 6.5f), Size(9f, 5f), corner(1.8f))
    drawRoundRect(gray, Offset(29.5f, 11f), Size(5f, 4.5f), corner(1f))
    // Ring
    drawCircle(gray, radius = 18.5f, center = Offset(32f, 35.5f), style = Stroke(width = 4f))
    // Hands
    drawLine(Color(0xFF4A4A4A), Offset(32f, 35.5f), Offset(32f, 24.5f), strokeWidth = 3.4f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4A4A4A), Offset(32f, 35.5f), Offset(40.5f, 39.8f), strokeWidth = 3.4f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF4A4A4A), radius = 2.4f, center = Offset(32f, 35.5f))
  }
}

@Composable
fun RecycleBinIcon(modifier: Modifier = Modifier, hasItems: Boolean = false) = Canvas(modifier.size(64.dp)) {
  frame {
    // Soft ground shadow
    drawOval(Color(0x18000000), topLeft = Offset(17f, 54.5f), size = Size(30f, 5f))
    // White crumpled paper sheets peeking out when non-empty
    if (hasItems) {
      val sheetLeft = Path().apply {
        moveTo(19f, 20f)
        lineTo(31f, 11.5f)
        lineTo(41f, 19.5f)
        close()
      }
      val sheetRight = Path().apply {
        moveTo(27f, 19.5f)
        lineTo(36.5f, 13.5f)
        lineTo(45.5f, 20f)
        close()
      }
      drawPath(sheetLeft, Color(0xFFF7F7F7))
      drawPath(sheetLeft, Color(0xFFD0D0D0), style = Stroke(width = 1f))
      drawPath(sheetRight, Color(0xFFEDEDED))
      drawPath(sheetRight, Color(0xFFCCCCCC), style = Stroke(width = 1f))
    }
    // Tapered light-grey basket body
    val body = Path().apply {
      moveTo(16f, 21f)
      lineTo(48f, 21f)
      lineTo(44.2f, 50.5f)
      quadraticTo(43.8f, 54f, 40f, 54f)
      lineTo(24f, 54f)
      quadraticTo(20.2f, 54f, 19.8f, 50.5f)
      close()
    }
    drawPath(body, brush = vGrad(Color(0xFFDADADA), Color(0xFFC2C2C2), top = 21f, bottom = 54f))
    // Rim at top of basket
    drawRoundRect(
      brush = vGrad(Color(0xFFA6A6A6), Color(0xFF8C8C8C), top = 17.5f, bottom = 22.5f),
      topLeft = Offset(13.5f, 17.5f),
      size = Size(37f, 5f),
      cornerRadius = corner(2.5f),
    )
    // Blue recycle triangle emblem
    val blue = Color(0xFF039BE5)
    val arrowStroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cx = 32f
    val cy = 38.5f
    val radius = 8.4f
    for (angle in listOf(-90f, 30f, 150f)) {
      val startDeg = angle - 26f
      val endDeg = angle + 40f
      val arcPath = Path().apply {
        val p0 = polar(cx, cy, radius, startDeg)
        moveTo(p0.x, p0.y)
        val p1 = polar(cx, cy, radius, angle + 8f)
        val p2 = polar(cx, cy, radius, endDeg)
        quadraticTo(p1.x, p1.y, p2.x, p2.y)
      }
      drawPath(arcPath, color = blue, style = arrowStroke)
      val tip = polar(cx, cy, radius, endDeg)
      val headBack1 = polar(cx, cy, radius - 3.6f, endDeg - 26f)
      val headBack2 = polar(cx, cy, radius + 3.6f, endDeg - 26f)
      val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(headBack1.x, headBack1.y)
        lineTo(headBack2.x, headBack2.y)
        close()
      }
      drawPath(head, color = blue)
    }
  }
}

@Composable
fun CloudIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val blue = vGrad(Color(0xFF64B5F8), Color(0xFF2A76D2), top = 16f, bottom = 52f)
    drawCircle(blue, radius = 11f, center = Offset(21f, 38.5f))
    drawCircle(blue, radius = 14f, center = Offset(32.5f, 30.5f))
    drawCircle(blue, radius = 10.5f, center = Offset(44.5f, 38.5f))
    drawRoundRect(blue, Offset(12f, 36f), Size(42f, 14f), corner(7f))
    // Soft highlight
    drawArc(Color.White.copy(alpha = 0.22f), startAngle = 205f, sweepAngle = 80f, useCenter = false, topLeft = Offset(21f, 19f), size = Size(23f, 23f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
  }
}

@Composable
fun RemoteStorageIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val brown = vGrad(Color(0xFFB46363), Color(0xFF7B3A3A), top = 10f, bottom = 53f)
    drawRoundRect(brown, Offset(9.5f, 11.5f), Size(45f, 30f), corner(4f), style = Stroke(width = 3.5f))
    drawLine(brown, Offset(32f, 41.5f), Offset(32f, 49f), strokeWidth = 3.5f)
    drawLine(brown, Offset(21f, 51.5f), Offset(43f, 51.5f), strokeWidth = 3.6f, cap = StrokeCap.Round)
    // Small signal arcs in the screen corner
    drawArc(brown, startAngle = 270f, sweepAngle = 90f, useCenter = false, topLeft = Offset(38f, 19f), size = Size(8f, 8f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
    drawArc(brown, startAngle = 270f, sweepAngle = 90f, useCenter = false, topLeft = Offset(38f, 15f), size = Size(16f, 16f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
  }
}

@Composable
fun NetworkAccessIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(64.dp)) {
  frame {
    val green = vGrad(Color(0xFF4BAC5D), Color(0xFF277736), top = 10f, bottom = 57f)
    // Monitor
    drawRoundRect(green, Offset(7.5f, 12.5f), Size(32f, 23f), corner(3.5f), style = Stroke(width = 3.3f))
    drawLine(green, Offset(23.5f, 35.5f), Offset(23.5f, 44f), strokeWidth = 3.3f)
    drawLine(green, Offset(13f, 46f), Offset(32f, 46f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    // Phone in front
    drawRoundRect(Color.White, Offset(37f, 25f), Size(20f, 31f), corner(4.5f))
    drawRoundRect(green, Offset(37f, 25f), Size(20f, 31f), corner(4.5f), style = Stroke(width = 3.3f))
    drawLine(Color(0xFF277736), Offset(43.5f, 50.5f), Offset(50.5f, 50.5f), strokeWidth = 2.3f, cap = StrokeCap.Round)
  }
}

// ---------------------------------------------------------------------------
// Folder rows & file tiles
// ---------------------------------------------------------------------------

enum class FolderBadge { None, Camera, Download, Film, Music, Picture, Document, Archive, Bell, Apps }

private fun shadeColor(color: Color, factor: Float): Color = Color(
  red = (color.red * factor).coerceIn(0f, 1f),
  green = (color.green * factor).coerceIn(0f, 1f),
  blue = (color.blue * factor).coerceIn(0f, 1f),
  alpha = color.alpha,
)

private fun tintTowardWhite(color: Color, amount: Float): Color = Color(
  red = (color.red + (1f - color.red) * amount).coerceIn(0f, 1f),
  green = (color.green + (1f - color.green) * amount).coerceIn(0f, 1f),
  blue = (color.blue + (1f - color.blue) * amount).coerceIn(0f, 1f),
  alpha = color.alpha,
)

/** Two-tone folder used in browser rows, with an optional small glyph badge. */
@Composable
fun FolderRowIcon(modifier: Modifier = Modifier, badge: FolderBadge = FolderBadge.None) {
  val customColor = LocalFolderColor.current
  val backTop = customColor?.let { shadeColor(it, 0.86f) } ?: Color(0xFFF5AA30)
  val backBottom = customColor?.let { shadeColor(it, 0.72f) } ?: Color(0xFFDD8A10)
  val frontTop = customColor?.let { tintTowardWhite(it, 0.16f) } ?: Color(0xFFFFD46C)
  val frontBottom = customColor ?: Color(0xFFF7B22B)
  Canvas(modifier.size(46.dp)) {
    frame {
      // Ground shadow
      drawOval(Color(0x14000000), topLeft = Offset(8f, 55f), size = Size(50f, 4.5f))
      // Back panel with tab
      val back = Path().apply {
        moveTo(5f, 17f)
        lineTo(22f, 17f)
        lineTo(27f, 22f)
        lineTo(59f, 22f)
        quadraticTo(61.5f, 22f, 61.5f, 25f)
        lineTo(61.5f, 54f)
        quadraticTo(61.5f, 58.5f, 57f, 58.5f)
        lineTo(7f, 58.5f)
        quadraticTo(2.5f, 58.5f, 2.5f, 54f)
        lineTo(2.5f, 19.5f)
        quadraticTo(2.5f, 17f, 5f, 17f)
        close()
      }
      drawPath(back, brush = vGrad(backTop, backBottom, top = 17f, bottom = 58f))
      // Front panel
      drawRoundRect(
        brush = vGrad(frontTop, frontBottom, top = 27f, bottom = 58f),
        topLeft = Offset(2.5f, 27f),
        size = Size(59f, 31.5f),
        cornerRadius = corner(4f),
      )
      drawLine(Color.White.copy(alpha = 0.35f), Offset(7f, 30f), Offset(57f, 30f), strokeWidth = 1.2f, cap = StrokeCap.Round)

      if (badge != FolderBadge.None) {
        val cx = 47f
        val cy = 46f
        drawCircle(Color.White, radius = 11.5f, center = Offset(cx, cy))
        drawBadgeGlyph(badge, cx, cy)
      }
    }
  }
}

private fun DrawScope.drawBadgeGlyph(badge: FolderBadge, cx: Float, cy: Float) {
  when (badge) {
    FolderBadge.None -> Unit
    FolderBadge.Camera -> {
      drawRoundRect(Color(0xFF4A4A4A), Offset(cx - 8.5f, cy - 4f), Size(17f, 12f), corner(2.5f))
      drawRoundRect(Color(0xFF4A4A4A), Offset(cx - 4.5f, cy - 6.5f), Size(7f, 4f), corner(1.2f))
      drawCircle(Color.White, radius = 3.6f, center = Offset(cx, cy + 2f))
      drawCircle(Color(0xFF4A4A4A), radius = 2f, center = Offset(cx, cy + 2f))
    }
    FolderBadge.Download -> {
      val blue = Color(0xFF2070C8)
      drawLine(blue, Offset(cx, cy - 7.5f), Offset(cx, cy + 4f), strokeWidth = 3f, cap = StrokeCap.Round)
      drawLine(blue, Offset(cx - 5.5f, cy - 0.5f), Offset(cx, cy + 5f), strokeWidth = 3f, cap = StrokeCap.Round)
      drawLine(blue, Offset(cx + 5.5f, cy - 0.5f), Offset(cx, cy + 5f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    FolderBadge.Film -> {
      drawRoundRect(Color(0xFFC62828), Offset(cx - 8.5f, cy - 5f), Size(17f, 12f), corner(2f))
      drawRoundRect(Color.White, Offset(cx - 2.5f, cy - 2.5f), Size(5f, 7f), corner(0.8f))
      for (dy in listOf(-3f, 0.8f, 4.4f)) {
        drawCircle(Color.White, radius = 0.9f, center = Offset(cx - 5.8f, cy + dy))
        drawCircle(Color.White, radius = 0.9f, center = Offset(cx + 5.8f, cy + dy))
      }
    }
    FolderBadge.Music -> {
      val green = Color(0xFF12A567)
      drawCircle(green, radius = 2.6f, center = Offset(cx - 4f, cy + 3.5f))
      drawCircle(green, radius = 2.6f, center = Offset(cx + 4f, cy + 1.5f))
      drawLine(green, Offset(cx - 1.6f, cy + 3.5f), Offset(cx - 1.6f, cy - 4.5f), strokeWidth = 2.1f, cap = StrokeCap.Round)
      drawLine(green, Offset(cx + 6.4f, cy + 1.5f), Offset(cx + 6.4f, cy - 6.5f), strokeWidth = 2.1f, cap = StrokeCap.Round)
      drawLine(green, Offset(cx - 1.6f, cy - 4f), Offset(cx + 6.4f, cy - 6f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    }
    FolderBadge.Picture -> {
      drawRoundRect(Color(0xFF7B3FB8), Offset(cx - 8.5f, cy - 5.5f), Size(17f, 12f), corner(2f))
      drawCircle(Color.White, radius = 1.6f, center = Offset(cx - 4f, cy - 2f))
      val p = Path().apply {
        moveTo(cx - 7.5f, cy + 5f)
        lineTo(cx - 2f, cy)
        lineTo(cx + 1f, cy + 3f)
        lineTo(cx + 3.5f, cy + 0.5f)
        lineTo(cx + 7.5f, cy + 5f)
        close()
      }
      drawPath(p, Color.White)
    }
    FolderBadge.Document -> {
      drawRoundRect(Color(0xFF1E88E5), Offset(cx - 6.5f, cy - 6.5f), Size(13f, 14f), corner(1.8f))
      for (dy in listOf(-3f, 0f, 3f)) {
        drawLine(Color.White, Offset(cx - 4f, cy + dy), Offset(cx + 4f, cy + dy), strokeWidth = 1.5f, cap = StrokeCap.Round)
      }
    }
    FolderBadge.Archive -> {
      drawRoundRect(Color(0xFF607D8B), Offset(cx - 8f, cy - 6f), Size(16f, 13f), corner(2f))
      drawLine(Color.White, Offset(cx, cy - 5f), Offset(cx, cy + 5.5f), strokeWidth = 1.6f, cap = StrokeCap.Round)
      drawLine(Color(0xFF607D8B), Offset(cx - 2.5f, cy - 2.5f), Offset(cx + 2.5f, cy - 2.5f), strokeWidth = 1.4f)
      drawLine(Color(0xFF607D8B), Offset(cx - 2.5f, cy + 1.5f), Offset(cx + 2.5f, cy + 1.5f), strokeWidth = 1.4f)
    }
    FolderBadge.Bell -> {
      val gray = Color(0xFF555555)
      drawArc(gray, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - 6f, cy - 5f), size = Size(12f, 14f))
      drawRoundRect(gray, Offset(cx - 7f, cy + 2f), Size(14f, 2.6f), corner(1.3f))
      drawCircle(gray, radius = 1.8f, center = Offset(cx, cy + 6.5f))
    }
    FolderBadge.Apps -> {
      val green = Color(0xFF7CB342)
      drawArc(green, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - 6f, cy - 5.5f), size = Size(12f, 11f))
      drawRoundRect(green, Offset(cx - 6f, cy + 1f), Size(12f, 6f), corner(1.5f))
      drawCircle(Color.White, radius = 0.9f, center = Offset(cx - 2.5f, cy - 1f))
      drawCircle(Color.White, radius = 0.9f, center = Offset(cx + 2.5f, cy - 1f))
    }
  }
}

enum class FileKind { Image, Audio, Video, Document, Text, Spreadsheet, Presentation, Archive, Apk, Other }

fun fileKindFor(name: String): FileKind {
  val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
  return when (ext) {
    "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "tif", "tiff", "svg", "dng", "raw" -> FileKind.Image
    "mp3", "wav", "flac", "aac", "ogg", "oga", "opus", "m4a", "wma", "amr", "mid", "midi", "awb" -> FileKind.Audio
    "mp4", "mkv", "avi", "mov", "webm", "3gp", "3g2", "m4v", "flv", "wmv", "mpg", "mpeg", "ts", "m2ts", "mts" -> FileKind.Video
    "txt", "md", "log", "json", "xml", "rtf" -> FileKind.Text
    "csv", "xls", "xlsx", "ods" -> FileKind.Spreadsheet
    "ppt", "pptx", "odp" -> FileKind.Presentation
    "doc", "docx", "odt", "pdf", "epub", "html", "htm" -> FileKind.Document
    "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "iso", "jar" -> FileKind.Archive
    "apk", "xapk", "apks" -> FileKind.Apk
    else -> FileKind.Other
  }
}

private fun tileGradient(kind: FileKind): Brush = when (kind) {
  FileKind.Image -> vGrad(PurpleTop, PurpleBottom, top = 7f, bottom = 57f)
  FileKind.Audio -> vGrad(Color(0xFF2FD08D), Color(0xFF0F9C64), top = 7f, bottom = 57f)
  FileKind.Video -> vGrad(RedTop, RedBottom, top = 7f, bottom = 57f)
  FileKind.Document -> vGrad(BlueTop, BlueBottom, top = 7f, bottom = 57f)
  FileKind.Text -> vGrad(Color(0xFF4AA8F5), Color(0xFF1976D2), top = 7f, bottom = 57f)
  FileKind.Spreadsheet -> vGrad(Color(0xFF4CAF50), Color(0xFF1B7A36), top = 7f, bottom = 57f)
  FileKind.Presentation -> vGrad(OrangeTop, OrangeBottom, top = 7f, bottom = 57f)
  FileKind.Archive -> vGrad(Color(0xFF78909C), Color(0xFF455A64), top = 7f, bottom = 57f)
  FileKind.Apk -> vGrad(Color(0xFF9CCC65), Color(0xFF689F38), top = 7f, bottom = 57f)
  FileKind.Other -> vGrad(Color(0xFF90A4AE), Color(0xFF607D8B), top = 7f, bottom = 57f)
}

/** Coloured rounded-square file tile with a white type glyph, like the reference browser. */
@Composable
fun FileRowIcon(modifier: Modifier = Modifier, kind: FileKind = FileKind.Other) =
  Canvas(modifier.size(46.dp)) {
    frame {
      drawRoundRect(brush = tileGradient(kind), topLeft = Offset(7f, 7f), size = Size(50f, 50f), corner(7f))
      // Subtle top gloss
      drawRoundRect(Color.White.copy(alpha = 0.14f), topLeft = Offset(10f, 9f), size = Size(44f, 8f), corner(4f))
      val white = Color.White
      when (kind) {
        FileKind.Image -> {
          drawRoundRect(white, Offset(16f, 18f), Size(32f, 28f), corner(3.5f), style = Stroke(2.6f))
          drawCircle(white, radius = 2.5f, center = Offset(23.5f, 26f))
          val m = Path().apply {
            moveTo(19.5f, 42.5f)
            lineTo(28.5f, 32f)
            lineTo(34.5f, 38f)
            lineTo(39f, 33f)
            lineTo(45.5f, 42.5f)
            close()
          }
          drawPath(m, white)
        }
        FileKind.Audio -> {
          val beam = Path().apply {
            moveTo(24.5f, 25f)
            lineTo(43f, 20f)
            lineTo(43f, 26f)
            lineTo(24.5f, 31.5f)
            close()
          }
          drawPath(beam, white)
          drawRoundRect(white, Offset(23f, 25.5f), Size(3.6f, 18f), corner(1.8f))
          drawRoundRect(white, Offset(41.2f, 20.5f), Size(3.6f, 18f), corner(1.8f))
          rotate(-20f, pivot = Offset(20f, 42.5f)) { drawOval(white, Offset(12.5f, 38.5f), Size(12f, 8.5f)) }
          rotate(-20f, pivot = Offset(38f, 37.5f)) { drawOval(white, Offset(30.5f, 33.5f), Size(12f, 8.5f)) }
        }
        FileKind.Video -> {
          drawRoundRect(white, Offset(17f, 21f), Size(30f, 22f), corner(3f), style = Stroke(2.8f))
          val tri = Path().apply {
            moveTo(28.5f, 26.5f)
            lineTo(38.5f, 32f)
            lineTo(28.5f, 37.5f)
            close()
          }
          drawPath(tri, white)
        }
        FileKind.Document, FileKind.Other -> {
          val sheet = Path().apply {
            moveTo(22f, 15.5f)
            lineTo(37f, 15.5f)
            lineTo(44f, 22.5f)
            lineTo(44f, 48.5f)
            lineTo(22f, 48.5f)
            close()
          }
          drawPath(sheet, white, style = Stroke(width = 2.6f, join = StrokeJoin.Round))
          val fold = Path().apply {
            moveTo(37f, 15.5f)
            lineTo(37f, 22.5f)
            lineTo(44f, 22.5f)
          }
          drawPath(fold, white, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
          drawLine(white, Offset(27f, 30f), Offset(39f, 30f), strokeWidth = 2.3f, cap = StrokeCap.Round)
          drawLine(white, Offset(27f, 36f), Offset(39f, 36f), strokeWidth = 2.3f, cap = StrokeCap.Round)
          drawLine(white, Offset(27f, 42f), Offset(35f, 42f), strokeWidth = 2.3f, cap = StrokeCap.Round)
        }
        FileKind.Text -> {
          drawLine(white, Offset(20.5f, 21.5f), Offset(43.5f, 21.5f), strokeWidth = 3.6f, cap = StrokeCap.Round)
          drawLine(white, Offset(32f, 21.5f), Offset(32f, 45.5f), strokeWidth = 3.6f, cap = StrokeCap.Round)
          drawLine(white, Offset(25.5f, 45.5f), Offset(38.5f, 45.5f), strokeWidth = 3.4f, cap = StrokeCap.Round)
        }
        FileKind.Spreadsheet -> {
          drawRoundRect(white, Offset(19.5f, 17.5f), Size(25f, 29f), corner(2.5f), style = Stroke(2.5f))
          drawLine(white, Offset(19.5f, 27.5f), Offset(44.5f, 27.5f), strokeWidth = 2.1f)
          drawLine(white, Offset(19.5f, 37f), Offset(44.5f, 37f), strokeWidth = 2.1f)
          drawLine(white, Offset(32f, 17.5f), Offset(32f, 46.5f), strokeWidth = 2.1f)
        }
        FileKind.Presentation -> {
          drawRoundRect(white, Offset(16.5f, 18.5f), Size(31f, 22f), corner(2.5f), style = Stroke(2.6f))
          drawLine(white, Offset(32f, 40.5f), Offset(32f, 46f), strokeWidth = 2.6f)
          drawLine(white, Offset(24.5f, 46.5f), Offset(39.5f, 46.5f), strokeWidth = 2.8f, cap = StrokeCap.Round)
          drawLine(white, Offset(24.5f, 35f), Offset(24.5f, 30f), strokeWidth = 3.2f, cap = StrokeCap.Round)
          drawLine(white, Offset(32f, 35f), Offset(32f, 25.5f), strokeWidth = 3.2f, cap = StrokeCap.Round)
          drawLine(white, Offset(39.5f, 35f), Offset(39.5f, 31.5f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        }
        FileKind.Archive -> {
          drawRoundRect(white, Offset(19f, 20.5f), Size(26f, 26f), corner(3f), style = Stroke(2.6f))
          drawLine(white, Offset(19f, 28.5f), Offset(45f, 28.5f), strokeWidth = 2.2f)
          drawLine(white, Offset(32f, 21.5f), Offset(32f, 45.5f), strokeWidth = 2.4f)
          drawLine(white, Offset(27.5f, 24.5f), Offset(36.5f, 24.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
          drawLine(white, Offset(29.5f, 33f), Offset(34.5f, 33f), strokeWidth = 2.2f, cap = StrokeCap.Round)
          drawLine(white, Offset(29.5f, 38f), Offset(34.5f, 38f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
        FileKind.Apk -> {
          drawLine(white, Offset(27.5f, 22f), Offset(24.5f, 17.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
          drawLine(white, Offset(36.5f, 22f), Offset(39.5f, 17.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
          drawArc(white, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(23.5f, 20.5f), size = Size(17f, 16f))
          drawRoundRect(white, Offset(23.5f, 38.5f), Size(17f, 10f), corner(2f))
        }
      }
    }
  }

// ---------------------------------------------------------------------------
// Small category glyphs (analysis grid + media breadcrumbs)
// ---------------------------------------------------------------------------

/** 24-unit mini picture glyph, purple. */
private fun DrawScope.drawMiniPicture(ox: Float = 0f, oy: Float = 0f) {
  val purple = Brush.linearGradient(listOf(PurpleTop, PurpleBottom), start = Offset(ox + 2f, oy + 3f), end = Offset(ox + 22f, oy + 21f))
  drawRoundRect(purple, Offset(ox + 2.6f, oy + 4.2f), Size(18.8f, 15.6f), corner(2.8f), style = Stroke(2.2f))
  drawCircle(Color(0xFF8B47D1), radius = 1.5f, center = Offset(ox + 7.6f, oy + 8.6f))
  val m = Path().apply {
    moveTo(ox + 4.4f, oy + 17.6f)
    lineTo(ox + 9.6f, oy + 11.6f)
    lineTo(ox + 12.8f, oy + 15f)
    lineTo(ox + 15.4f, oy + 12.2f)
    lineTo(ox + 19.6f, oy + 17.6f)
    close()
  }
  drawPath(m, Color(0xFF8040C6))
}

/** 24-unit mini film glyph, red. */
private fun DrawScope.drawMiniFilm(ox: Float = 0f, oy: Float = 0f) {
  drawRoundRect(
    brush = vGrad(RedTop, RedBottom, top = oy + 3f, bottom = oy + 21f),
    topLeft = Offset(ox + 2.5f, oy + 3.5f),
    size = Size(19f, 17f),
    cornerRadius = corner(2.4f),
  )
  drawRoundRect(Color.White, Offset(ox + 8.2f, oy + 5.6f), Size(7.6f, 12.8f), corner(1f))
  val tri = Path().apply {
    moveTo(ox + 10.6f, oy + 9.2f)
    lineTo(ox + 14.2f, oy + 12f)
    lineTo(ox + 10.6f, oy + 14.8f)
    close()
  }
  drawPath(tri, Color(0xFFC62828))
  for (dy in listOf(6f, 9.3f, 12.6f, 15.9f)) {
    drawRoundRect(Color.White.copy(alpha = 0.9f), Offset(ox + 4.2f, oy + dy), Size(2f, 1.9f), corner(0.5f))
    drawRoundRect(Color.White.copy(alpha = 0.9f), Offset(ox + 17.8f, oy + dy), Size(2f, 1.9f), corner(0.5f))
  }
}

/** 24-unit mini double note, green. */
private fun DrawScope.drawMiniNote(ox: Float = 0f, oy: Float = 0f) {
  val green = vGrad(Color(0xFF3BDD9B), Color(0xFF0E9E63), top = oy + 4f, bottom = oy + 21f)
  val beam = Path().apply {
    moveTo(ox + 10f, oy + 7.2f)
    lineTo(ox + 19.4f, oy + 4.8f)
    lineTo(ox + 19.4f, oy + 7.8f)
    lineTo(ox + 10f, oy + 10.4f)
    close()
  }
  drawPath(beam, green)
  drawRoundRect(green, Offset(ox + 9.2f, oy + 7.6f), Size(2.1f, 10.2f), corner(1f))
  drawRoundRect(green, Offset(ox + 18.2f, oy + 5.2f), Size(2.1f, 10.2f), corner(1f))
  rotate(-20f, pivot = Offset(ox + 7.6f, oy + 17.6f)) {
    drawOval(green, topLeft = Offset(ox + 3.4f, oy + 15.2f), size = Size(7.2f, 5.2f))
  }
  rotate(-20f, pivot = Offset(ox + 16.6f, oy + 15.2f)) {
    drawOval(green, topLeft = Offset(ox + 12.4f, oy + 12.8f), size = Size(7.2f, 5.2f))
  }
}

/** 24-unit mini document glyph, blue rounded square with lines. */
private fun DrawScope.drawMiniDoc(ox: Float = 0f, oy: Float = 0f) {
  val blue = Brush.linearGradient(listOf(Color(0xFF3E9FF6), Color(0xFF1560B8)), start = Offset(ox + 3f, oy + 3f), end = Offset(ox + 21f, oy + 21f))
  drawRoundRect(blue, Offset(ox + 3.6f, oy + 3.6f), Size(16.8f, 16.8f), corner(3.2f), style = Stroke(2.3f))
  for ((y, end) in listOf(8.2f to 16.4f, 11.8f to 16.4f, 15.4f to 13f)) {
    drawLine(blue, Offset(ox + 7.6f, oy + y), Offset(ox + end, oy + y), strokeWidth = 2f, cap = StrokeCap.Round)
  }
}

/** Small 18-22dp glyph for each storage-analysis category. */
@Composable
fun CategoryGlyph(category: AnalysisCategory, modifier: Modifier = Modifier.size(18.dp)) = Canvas(modifier) {
  frame24 {
    when (category) {
      AnalysisCategory.Images -> drawMiniPicture()
      AnalysisCategory.Videos -> drawMiniFilm()
      AnalysisCategory.Audio -> drawMiniNote()
      AnalysisCategory.Documents -> drawMiniDoc()
      AnalysisCategory.Archives -> {
        drawRoundRect(
          brush = vGrad(Color(0xFF8A9BA6), Color(0xFF546E7A), top = 5f, bottom = 20f),
          topLeft = Offset(3.2f, 5.5f),
          size = Size(17.6f, 14f),
          cornerRadius = corner(2.4f),
        )
        drawLine(Color.White, Offset(12f, 6.6f), Offset(12f, 18.4f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(Color(0xFF546E7A), Offset(9f, 9.4f), Offset(15f, 9.4f), strokeWidth = 1.5f)
        drawLine(Color(0xFF546E7A), Offset(9f, 13f), Offset(15f, 13f), strokeWidth = 1.5f)
      }
      AnalysisCategory.Others -> {
        for (x in listOf(6.2f, 12f, 17.8f)) drawCircle(Color(0xFF757575), radius = 1.9f, center = Offset(x, 12.4f))
      }
      AnalysisCategory.Apps -> {
        val green = vGrad(Color(0xFF9BD65A), Color(0xFF5E9C26), top = 4f, bottom = 21f)
        drawLine(green, Offset(9.5f, 7.5f), Offset(7.8f, 4.8f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(green, Offset(14.5f, 7.5f), Offset(16.2f, 4.8f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawArc(green, 180f, 180f, true, Offset(7f, 6.2f), Size(10f, 10f))
        drawCircle(Color.White, radius = 0.8f, center = Offset(10f, 9.6f))
        drawCircle(Color.White, radius = 0.8f, center = Offset(14f, 9.6f))
        drawRoundRect(green, Offset(7f, 14f), Size(10f, 7f), corner(1.6f))
      }
      AnalysisCategory.Apks -> {
        drawRoundRect(
          brush = vGrad(Color(0xFF9CCC65), Color(0xFF689F38), top = 3f, bottom = 21f),
          topLeft = Offset(3f, 3f),
          size = Size(18f, 18f),
          cornerRadius = corner(4f),
        )
        drawArc(Color.White, 180f, 180f, true, Offset(7f, 7f), Size(10f, 9f))
        drawRoundRect(Color.White, Offset(7f, 14.6f), Size(10f, 4.4f), corner(1f))
      }
    }
  }
}

/** Category glyph used in the dark breadcrumb bar of the media pages. */
@Composable
fun MediaKindGlyph(kind: MediaKind, modifier: Modifier = Modifier.size(22.dp)) = Canvas(modifier) {
  frame24 {
    when (kind) {
      MediaKind.Image -> drawMiniPicture()
      MediaKind.Audio -> drawMiniNote()
      MediaKind.Video -> drawMiniFilm()
    }
  }
}

// ---------------------------------------------------------------------------
// Media grid badges (overlay on thumbnails)
// ---------------------------------------------------------------------------

enum class MediaBadge { Camera, Folder, Chat, Play, Music, Generic }

@Composable
fun MediaBadgeGlyph(badge: MediaBadge, modifier: Modifier = Modifier.size(22.dp)) = Canvas(modifier) {
  frame24 {
    when (badge) {
      MediaBadge.Camera -> {
        val white = Color.White
        drawRoundRect(Color(0x66000000), Offset(1.5f, 5.5f), Size(21f, 15f), corner(3.5f))
        drawRoundRect(white, Offset(3f, 7f), Size(18f, 12.5f), corner(2.6f))
        drawRoundRect(white, Offset(7.5f, 4.4f), Size(7f, 4f), corner(1.3f))
        drawCircle(white, radius = 4.2f, center = Offset(12f, 13.2f))
        drawCircle(Color(0xFF2A2A2A), radius = 2.4f, center = Offset(12f, 13.2f))
        drawCircle(Color.White, radius = 0.9f, center = Offset(13f, 12.2f))
      }
      MediaBadge.Folder, MediaBadge.Generic -> {
        val folder = Path().apply {
          moveTo(2.5f, 6f)
          lineTo(8.6f, 6f)
          lineTo(10.8f, 8.4f)
          lineTo(21.5f, 8.4f)
          lineTo(21.5f, 19.5f)
          quadraticTo(21.5f, 20.5f, 20.5f, 20.5f)
          lineTo(3.5f, 20.5f)
          quadraticTo(2.5f, 20.5f, 2.5f, 19.5f)
          close()
        }
        drawPath(folder, Color(0x55000000))
        drawPath(folder, Color.White, style = Stroke(width = 1.8f, join = StrokeJoin.Round))
        drawLine(Color(0xFF2A2A2A), Offset(4.4f, 10.2f), Offset(19.6f, 10.2f), strokeWidth = 1.8f)
      }
      MediaBadge.Chat -> {
        drawCircle(Color(0xFF25D366), radius = 10.8f, center = Offset(12f, 12f))
        drawCircle(Color(0xFF1EAA55), radius = 10.8f, center = Offset(12f, 12f), style = Stroke(width = 1f))
        // Speech bubble
        drawRoundRect(Color.White, Offset(4.8f, 4.8f), Size(14.4f, 11.8f), corner(4.5f))
        val tail = Path().apply {
          moveTo(7f, 15f)
          lineTo(5.4f, 18.8f)
          lineTo(10f, 16.2f)
          close()
        }
        drawPath(tail, Color.White)
        // Tiny handset arc
        drawArc(Color(0xFF25D366), startAngle = 195f, sweepAngle = 150f, useCenter = false, topLeft = Offset(8.2f, 8.2f), size = Size(7.6f, 7.6f), style = Stroke(width = 1.9f, cap = StrokeCap.Round))
      }
      MediaBadge.Play -> {
        drawRoundRect(Color(0x55000000), Offset(1.5f, 1.5f), Size(22f, 22f), corner(5.5f))
        drawRoundRect(Color(0xFFFFD400), Offset(2f, 2f), Size(20f, 20f), corner(5f))
        drawRoundRect(Color(0xFF222222), Offset(2f, 2f), Size(20f, 20f), corner(5f), style = Stroke(width = 1.4f))
        val tri = Path().apply {
          moveTo(9.4f, 7.4f)
          lineTo(16.8f, 12f)
          lineTo(9.4f, 16.6f)
          close()
        }
        drawPath(tri, Color(0xFF222222))
      }
      MediaBadge.Music -> {
        drawCircle(Color(0x55000000), radius = 10.5f, center = Offset(12f, 12f))
        // White note
        drawCircle(Color.White, radius = 2.6f, center = Offset(8f, 16.2f))
        drawCircle(Color.White, radius = 2.6f, center = Offset(16f, 14.2f))
        drawLine(Color.White, Offset(10.4f, 16.2f), Offset(10.4f, 8.4f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(18.4f, 14.2f), Offset(18.4f, 6.4f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(10.4f, 8.8f), Offset(18.4f, 6.8f), strokeWidth = 2.4f, cap = StrokeCap.Round)
      }
    }
  }
}

// ---------------------------------------------------------------------------
// Small UI glyphs
// ---------------------------------------------------------------------------

@Composable
fun MenuGlyph(modifier: Modifier = Modifier, tint: Color = FmAppBarContent) = Canvas(modifier.size(24.dp)) {
  frame24 {
    for (i in 0..2) {
      val y = 6.4f + i * 5.6f
      drawLine(tint, Offset(3.4f, y), Offset(20.6f, y), strokeWidth = 1.9f, cap = StrokeCap.Round)
    }
  }
}

@Composable
fun BackArrowGlyph(modifier: Modifier = Modifier, tint: Color = FmAppBarContent) = Canvas(modifier.size(24.dp)) {
  frame24 {
    drawLine(tint, Offset(20.4f, 12f), Offset(4f, 12f), strokeWidth = 2.1f, cap = StrokeCap.Round)
    drawLine(tint, Offset(10.6f, 5.8f), Offset(4.2f, 12f), strokeWidth = 2.1f, cap = StrokeCap.Round)
    drawLine(tint, Offset(10.6f, 18.2f), Offset(4.2f, 12f), strokeWidth = 2.1f, cap = StrokeCap.Round)
  }
}

@Composable
fun MoreGlyph(modifier: Modifier = Modifier, tint: Color = FmAppBarContent) = Canvas(modifier.size(24.dp)) {
  frame24 {
    for (i in 0..2) {
      drawCircle(tint, radius = 1.5f, center = Offset(12f, 5.6f + i * 6.4f))
    }
  }
}

@Composable
fun SearchGlyph(modifier: Modifier = Modifier, tint: Color = FmAppBarContent) = Canvas(modifier.size(24.dp)) {
  frame24 {
    drawCircle(tint, radius = 6.6f, center = Offset(10.4f, 10.4f), style = Stroke(width = 1.9f))
    drawLine(tint, Offset(15.4f, 15.4f), Offset(20.4f, 20.4f), strokeWidth = 2.1f, cap = StrokeCap.Round)
  }
}

@Composable
fun SortGlyph(modifier: Modifier = Modifier, tint: Color = FmAppBarContent) = Canvas(modifier.size(24.dp)) {
  frame24 {
    val rows = listOf(6.4f to 15f, 12f to 8.6f, 17.6f to 14.4f)
    for ((y, knob) in rows) {
      drawLine(tint, Offset(3.4f, y), Offset(20.6f, y), strokeWidth = 1.7f, cap = StrokeCap.Round)
      drawCircle(tint, radius = 2.1f, center = Offset(knob, y))
    }
  }
}

@Composable
fun CloseGlyph(modifier: Modifier = Modifier, tint: Color = Color.DarkGray) = Canvas(modifier.size(24.dp)) {
  frame24 {
    drawLine(tint, Offset(5.6f, 5.6f), Offset(18.4f, 18.4f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(tint, Offset(18.4f, 5.6f), Offset(5.6f, 18.4f), strokeWidth = 2f, cap = StrokeCap.Round)
  }
}

@Composable
fun ChevronRightGlyph(modifier: Modifier = Modifier, tint: Color = Color(0xFF9E9E9E)) = Canvas(modifier.size(16.dp)) {
  frame24 {
    drawLine(tint, Offset(9f, 5.5f), Offset(15.5f, 12f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    drawLine(tint, Offset(15.5f, 12f), Offset(9f, 18.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
  }
}

/** Red/pink house with a white door, used in the breadcrumb bar. */
@Composable
fun HomeBreadcrumbIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(28.dp)) {
  frame {
    val red = vGrad(Color(0xFFF04A5E), Color(0xFFD02C44), top = 6f, bottom = 58f)
    // Chimney
    drawRoundRect(Color(0xFFB8263C), Offset(43f, 11f), Size(7f, 14f), corner(1.4f))
    // Roof
    val roof = Path().apply {
      moveTo(32f, 5f)
      lineTo(60f, 30f)
      lineTo(53.5f, 30f)
      lineTo(53.5f, 58f)
      lineTo(10.5f, 58f)
      lineTo(10.5f, 30f)
      lineTo(4f, 30f)
      close()
    }
    drawPath(roof, red)
    // Roof edge highlight
    drawLine(Color.White.copy(alpha = 0.22f), Offset(32f, 8f), Offset(55f, 27f), strokeWidth = 1.6f, cap = StrokeCap.Round)
    // Door
    drawRoundRect(Color.White, Offset(26.5f, 37f), Size(11f, 21f), corner(1.6f))
  }
}

/** Small gray drive used as the storage crumb. */
@Composable
fun StorageCrumbIcon(modifier: Modifier = Modifier) = Canvas(modifier.size(22.dp)) {
  frame24 {
    drawRoundRect(
      brush = vGrad(Color(0xFFDCDCDC), Color(0xFFC2C2C2), top = 3.5f, bottom = 19.5f),
      topLeft = Offset(3.5f, 3.8f),
      size = Size(17f, 16.4f),
      cornerRadius = corner(2.4f),
    )
    drawRoundRect(
      brush = vGrad(Color(0xFFB0B0B0), Color(0xFF949494), top = 13f, bottom = 20f),
      topLeft = Offset(3.5f, 13.2f),
      size = Size(17f, 7f),
      cornerRadius = corner(2f),
    )
    drawRoundRect(Color(0xFF6FD35F), Offset(6f, 15.6f), Size(3.8f, 1.8f), corner(0.9f))
  }
}

/** Tiny pie icon inside the "N% used" chip. */
/** Circular clock icon used in the New files breadcrumb bar. */
@Composable
fun ClockCrumbIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFF7B8C9C)) = Canvas(modifier.size(22.dp)) {
  frame24 {
    drawCircle(color = tint, radius = 9.2f, center = Offset(12f, 12f), style = Stroke(width = 1.9f))
    drawLine(color = tint, start = Offset(12f, 12f), end = Offset(12f, 7.2f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(12f, 12f), end = Offset(16.2f, 14.4f), strokeWidth = 1.9f, cap = StrokeCap.Round)
  }
}

/** Plus glyph used for "New" in the browser overflow menu. */
@Composable
fun PlusGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(20.dp)) {
  frame24 {
    drawLine(tint, Offset(12f, 4.5f), Offset(12f, 19.5f), strokeWidth = 2.1f, cap = StrokeCap.Round)
    drawLine(tint, Offset(4.5f, 12f), Offset(19.5f, 12f), strokeWidth = 2.1f, cap = StrokeCap.Round)
  }
}

/** Pie chart glyph used for "Analyze" in the browser overflow menu. */
@Composable
fun AnalyzePieGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(20.dp)) {
  frame24 {
    drawArc(
      color = tint,
      startAngle = 0f,
      sweepAngle = 270f,
      useCenter = true,
      topLeft = Offset(3.5f, 3.5f),
      size = Size(17f, 17f),
    )
    drawArc(
      color = tint,
      startAngle = -80f,
      sweepAngle = 70f,
      useCenter = true,
      topLeft = Offset(5.2f, 2f),
      size = Size(17f, 17f),
    )
  }
}

/** Circular arrow glyph used for "Refresh" in the browser overflow menu. */
@Composable
fun RefreshGlyph(modifier: Modifier = Modifier, tint: Color = Color.White) = Canvas(modifier.size(20.dp)) {
  frame24 {
    drawArc(
      color = tint,
      startAngle = -35f,
      sweepAngle = 295f,
      useCenter = false,
      topLeft = Offset(4.2f, 4.2f),
      size = Size(15.6f, 15.6f),
      style = Stroke(width = 2.1f, cap = StrokeCap.Round),
    )
    val head = Path().apply {
      moveTo(19.6f, 3.8f)
      lineTo(19.8f, 9.6f)
      lineTo(14.0f, 9.2f)
      close()
    }
    drawPath(head, color = tint)
  }
}

/** Artist palette glyph for the Customization entry in Settings. */
@Composable
fun PaletteGlyph(modifier: Modifier = Modifier, tint: Color = Color(0xFF2AB5A2)) = Canvas(modifier.size(22.dp)) {
  frame24 {
    val body = Stroke(width = 1.8f)
    drawCircle(tint, radius = 8.8f, center = Offset(12f, 12f), style = body)
    drawCircle(tint, radius = 1.5f, center = Offset(8.5f, 10.5f))
    drawCircle(tint, radius = 1.5f, center = Offset(11.6f, 7.6f))
    drawCircle(tint, radius = 1.5f, center = Offset(15.6f, 9.6f))
    drawCircle(tint, radius = 1.9f, center = Offset(14.5f, 15.2f))
  }
}

@Composable
fun UsagePieGlyph(modifier: Modifier = Modifier) = Canvas(modifier.size(16.dp)) {
  frame24 {
    val c = Offset(12f, 12f)
    val r = 9f
    drawCircle(Color(0xFFB0B0B0), radius = r, center = c)
    drawArc(Color(0xFF5A5A5A), startAngle = -70f, sweepAngle = 100f, useCenter = true, topLeft = Offset(3f, 3f), size = Size(18f, 18f))
    drawArc(Color(0xFFDADADA), startAngle = -160f, sweepAngle = 80f, useCenter = true, topLeft = Offset(3f, 3f), size = Size(18f, 18f))
    drawLine(Color.White, c, polar(12f, 12f, r, -70f), strokeWidth = 1.2f)
    drawLine(Color.White, c, polar(12f, 12f, r, 30f), strokeWidth = 1.2f)
    drawCircle(Color.White, radius = r, center = c, style = Stroke(1.2f))
  }
}
