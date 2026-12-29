package com.local.filemanager.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.local.filemanager.data.ThumbnailLoader

/**
 * Album cover with a themed placeholder when no artwork is available.
 * Used by both the full audio player and the mini player bar.
 */
@Composable
fun AudioCoverArt(
  artworkUri: String?,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 14.dp,
  glyphFraction: Float = 0.40f,
) {
  val context = LocalContext.current
  val inspection = LocalInspectionMode.current
  val uri = artworkUri?.takeIf { it.isNotBlank() }
  val key = uri?.let { ThumbnailLoader.cacheKey(it, COVER_SIZE_PX) }
  var bitmap by remember(key) {
    mutableStateOf(if (key != null) ThumbnailLoader.cached(key) else null)
  }
  LaunchedEffect(key, inspection) {
    // Previews have no media decoders, so keep the placeholder there.
    if (!inspection && bitmap == null && uri != null) {
      bitmap = ThumbnailLoader.load(context, uri, COVER_SIZE_PX)
    }
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .background(Brush.linearGradient(listOf(Color(0xFF2F6F7E), Color(0xFF17363F)))),
    contentAlignment = Alignment.Center,
  ) {
    val bmp = bitmap
    if (bmp != null) {
      Image(
        bitmap = bmp,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val glyphSize = minOf(maxWidth, maxHeight) * glyphFraction
        NoteGlyph(
          modifier = Modifier.size(glyphSize),
          tint = Color.White.copy(alpha = 0.88f),
        )
      }
    }
  }
}

private const val COVER_SIZE_PX = 512
