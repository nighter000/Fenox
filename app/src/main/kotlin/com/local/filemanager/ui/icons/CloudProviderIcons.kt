package com.local.filemanager.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.data.CloudProvider

private inline fun DrawScope.frame32(block: DrawScope.() -> Unit) {
  val s = size.width / 32f
  scale(scaleX = s, scaleY = s, pivot = Offset.Zero) { block() }
}

/** Branded icon for each provider in the "Add Cloud" dialog and connected list. */
@Composable
fun CloudProviderIcon(provider: CloudProvider, modifier: Modifier = Modifier.size(30.dp)) {
  when (provider) {
    CloudProvider.Dropbox -> DropboxGlyph(modifier)
    CloudProvider.GoogleDrive -> GoogleDriveGlyph(modifier)
    CloudProvider.OneDrive -> OneDriveGlyph(modifier)
    CloudProvider.Box -> BoxGlyph(modifier)
    CloudProvider.Nextcloud -> NextcloudGlyph(modifier)
    CloudProvider.PCloud -> PCloudGlyph(modifier)
    CloudProvider.Yandex -> YandexGlyph(modifier)
  }
}

@Composable
private fun DropboxGlyph(modifier: Modifier) = Canvas(modifier) {
  frame32 {
    val blue = Color(0xFF0061FF)
    fun diamond(cx: Float, cy: Float) {
      val path = Path().apply {
        moveTo(cx, cy - 4.4f)
        lineTo(cx + 6.4f, cy)
        lineTo(cx, cy + 4.4f)
        lineTo(cx - 6.4f, cy)
        close()
      }
      drawPath(path, blue)
    }
    diamond(9.5f, 8.8f)
    diamond(22.5f, 8.8f)
    diamond(9.5f, 17.8f)
    diamond(22.5f, 17.8f)
    diamond(16f, 23.8f)
  }
}

@Composable
private fun GoogleDriveGlyph(modifier: Modifier) = Canvas(modifier) {
  frame32 {
    val yellow = Color(0xFFFBBC04)
    val green = Color(0xFF0F9D58)
    val blue = Color(0xFF4285F4)
    // Right yellow wing
    drawPath(Path().apply {
      moveTo(13.2f, 5f)
      lineTo(18.8f, 5f)
      lineTo(28f, 20.8f)
      lineTo(21.4f, 20.8f)
      close()
    }, yellow)
    // Left green wing
    drawPath(Path().apply {
      moveTo(13.2f, 5f)
      lineTo(16.6f, 10.9f)
      lineTo(7.4f, 26.8f)
      lineTo(4f, 20.8f)
      close()
    }, green)
    // Bottom blue bar
    drawPath(Path().apply {
      moveTo(10.8f, 20.8f)
      lineTo(28f, 20.8f)
      lineTo(24.6f, 26.8f)
      lineTo(7.4f, 26.8f)
      close()
    }, blue)
  }
}

@Composable
private fun OneDriveGlyph(modifier: Modifier) = Canvas(modifier) {
  frame32 {
    drawCircle(Color(0xFF0364B8), radius = 7.4f, center = Offset(12.2f, 17.2f))
    drawCircle(Color(0xFF0078D4), radius = 8.4f, center = Offset(19.2f, 16.5f))
    drawRoundRect(
      color = Color(0xFF28A8EA),
      topLeft = Offset(4.8f, 16.2f),
      size = Size(22.4f, 8.6f),
      cornerRadius = CornerRadius(4.3f, 4.3f),
    )
    drawCircle(Color(0xFF1490DF), radius = 5.6f, center = Offset(22.2f, 18.8f))
  }
}

@Composable
private fun BoxGlyph(modifier: Modifier) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Text(
      text = "box",
      fontSize = 15.sp,
      fontWeight = FontWeight.ExtraBold,
      color = Color(0xFF0061D5),
      letterSpacing = (-0.5).sp,
      maxLines = 1,
    )
  }
}

@Composable
private fun NextcloudGlyph(modifier: Modifier) = Canvas(modifier) {
  frame32 {
    val blue = Color(0xFF0082C9)
    drawCircle(blue, radius = 3.4f, center = Offset(5.6f, 16f), style = Stroke(width = 2.3f))
    drawCircle(blue, radius = 6.2f, center = Offset(16f, 16f), style = Stroke(width = 2.8f))
    drawCircle(blue, radius = 3.4f, center = Offset(26.4f, 16f), style = Stroke(width = 2.3f))
  }
}

@Composable
private fun PCloudGlyph(modifier: Modifier) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(30.dp)) {
      frame32 {
        val cyan = Color(0xFF17BECC)
        drawCircle(cyan, radius = 6.2f, center = Offset(9.2f, 18.5f))
        drawCircle(cyan, radius = 8.2f, center = Offset(16f, 14f))
        drawCircle(cyan, radius = 6f, center = Offset(22.8f, 18.5f))
        drawRoundRect(
          color = cyan,
          topLeft = Offset(3.5f, 16.5f),
          size = Size(25f, 8.2f),
          cornerRadius = CornerRadius(4.1f, 4.1f),
        )
        drawCircle(Color.White, radius = 5.4f, center = Offset(16f, 17.5f), style = Stroke(width = 1.6f))
      }
    }
    Text(
      text = "P",
      fontSize = 10.sp,
      fontWeight = FontWeight.ExtraBold,
      color = Color.White,
      modifier = Modifier,
    )
  }
}

@Composable
private fun YandexGlyph(modifier: Modifier) = Canvas(modifier) {
  frame32 {
    rotate(degrees = -20f, pivot = Offset(16f, 16f)) {
      // Saucer rim
      drawOval(
        color = Color(0xFF5D9CEC),
        topLeft = Offset(3.5f, 13.5f),
        size = Size(25f, 9f),
      )
      // Bottom glow
      drawOval(
        color = Color(0xFFEAF2FF),
        topLeft = Offset(10f, 16.5f),
        size = Size(12f, 4.5f),
      )
      // Top dome
      drawOval(
        color = Color(0xFF263238),
        topLeft = Offset(9f, 9f),
        size = Size(14f, 8.5f),
      )
    }
  }
}
