package com.local.filemanager.ui.viewer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.local.filemanager.R
import com.local.filemanager.data.FileSharing
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.OpenWithGlyph
import com.local.filemanager.ui.icons.ShareGlyph
import java.io.File
import java.util.Locale
import kotlin.math.max

private val imageExtensions = setOf(
  "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "tif", "tiff", "svg", "dng", "raw", "avif",
)

/**
 * All photos living next to [path] in the same folder, sorted by name the same
 * way the folder browser sorts them, so swiping walks the folder in order.
 */
private fun siblingImages(path: String): List<File> {
  val file = File(path)
  val parent = file.parentFile
  val siblings = parent?.listFiles { candidate ->
    candidate.isFile && candidate.extension.lowercase(Locale.ROOT) in imageExtensions
  }
  if (siblings.isNullOrEmpty()) return listOf(file)
  return siblings.sortedBy { it.name.lowercase(Locale.ROOT) }
}

/**
 * Built-in full-screen image viewer: swipe left/right between every photo in
 * the same folder, pinch / double-tap zoom, pan, swipe down to dismiss,
 * share / open-with, and tiled rendering for very large photos.
 * Replaces sending images to the system "open with" chooser.
 */
@Composable
fun PhotoViewerScreen(
  path: String,
  title: String?,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }
  val files = remember(path) { siblingImages(path) }
  val start = remember(files, path) { files.indexOfFirst { it.path == path }.coerceAtLeast(0) }
  val pager = rememberPagerState(initialPage = start) { files.size }
  val position = pager.settledPage
  val current = files[position]
  val file = remember(current.path) { File(current.path) }
  // The current page's zoom is hoisted so the HUD zoom button and swipe lock
  // can react to it; other pages use throw-away zooms.
  val zoom = remember(current.path) { Zoom() }
  val enlarged by remember(zoom) { derivedStateOf { zoom.scale > 1f } }
  var hudVisible by remember { mutableStateOf(true) }

  BackHandler { onBack() }

  // Immersive: hide the system bars and keep the screen on while viewing.
  DisposableEffect(activity) {
    val window = activity?.window
    var controller: WindowInsetsControllerCompat? = null
    if (window != null) {
      window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      controller = WindowCompat.getInsetsController(window, window.decorView).also { c ->
        c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        c.hide(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {
      if (window != null) {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        controller?.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  fun launch(share: Boolean) {
    val intent = if (share) {
      FileSharing.buildShareIntent(context, listOf(file))
    } else {
      FileSharing.buildOpenIntent(context, file)
    }
    try {
      context.startActivity(checkNotNull(intent))
    } catch (_: Exception) {
      val message = if (share) R.string.share_failed else R.string.open_with_failed
      Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
  }

  BoxWithConstraints(modifier.fillMaxSize().background(Color.Black)) {
    val edge = max(constraints.maxWidth, constraints.maxHeight).coerceIn(1440, 2560)

    HorizontalPager(
      state = pager,
      modifier = Modifier.fillMaxSize(),
      key = { files[it].path },
      userScrollEnabled = files.size > 1 && !enlarged,
      pageSpacing = 10.dp,
    ) { index ->
      val source = files[index]
      val state = if (index == position) zoom else remember { Zoom() }
      val active = index == position
      var bitmap by remember(source, edge) { mutableStateOf<ImageBitmap?>(null) }
      var failed by remember(source, edge) { mutableStateOf(false) }

      LaunchedEffect(source, edge) {
        bitmap = null
        failed = false
        val decoded = decodeImage(source, edge)
        bitmap = decoded
        failed = decoded == null
      }

      val image = bitmap
      when {
        failed -> Column(
          modifier = Modifier.align(Alignment.Center).padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = stringResource(R.string.viewer_failed),
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(Modifier.height(8.dp))
          TextButton(onClick = { launch(false) }) {
            Text(stringResource(R.string.action_open_with), color = Color.White)
          }
        }
        image == null -> CircularProgressIndicator(
          modifier = Modifier.align(Alignment.Center).size(42.dp),
          color = Color.White,
          strokeWidth = 3.dp,
        )
        else -> PhotoSurface(
          image = image,
          file = source,
          zoom = state,
          onTap = { hudVisible = !hudVisible },
          onDismiss = onBack,
          onInfo = { hudVisible = true },
          modifier = Modifier.fillMaxSize(),
          active = active,
        )
      }
    }

    AnimatedVisibility(visible = hudVisible, enter = fadeIn(), exit = fadeOut()) {
      Box(Modifier.fillMaxSize()) {
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(104.dp)
            .background(Brush.verticalGradient(listOf(Color(0xB3000000), Color.Transparent))),
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(96.dp)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB3000000)))),
        )
        Row(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .displayCutoutPadding()
            .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack) {
            BackArrowGlyph(tint = Color.White)
          }
          Text(
            text = title ?: file.name,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
          )
          if (files.size > 1) {
            Text(
              text = "${position + 1} / ${files.size}",
              color = Color.White.copy(alpha = 0.75f),
              fontSize = 13.sp,
              maxLines = 1,
            )
          }
          IconButton(onClick = { zoom.reset(if (enlarged) 1f else 2.5f) }) {
            if (enlarged) {
              FitScreenGlyph()
            } else {
              ZoomInGlyph()
            }
          }
          IconButton(onClick = { launch(true) }) {
            ShareGlyph(tint = Color.White)
          }
          IconButton(onClick = { launch(false) }) {
            OpenWithGlyph(tint = Color.White)
          }
        }
        Text(
          text = stringResource(R.string.viewer_hint),
          color = Color.White.copy(alpha = 0.7f),
          fontSize = 12.sp,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .displayCutoutPadding()
            .padding(bottom = 10.dp),
        )
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

/** Magnifier with a plus, drawn to match the app's flat Canvas glyphs. */
@Composable
private fun ZoomInGlyph(modifier: Modifier = Modifier) {
  Canvas(modifier.size(24.dp)) {
    val stroke = 2.2.dp.toPx()
    val c = 10.dp.toPx()
    drawCircle(Color.White, radius = 7.5.dp.toPx(), center = Offset(c, c), style = Stroke(stroke))
    drawLine(
      Color.White, Offset(15.6.dp.toPx(), 15.6.dp.toPx()), Offset(20.6.dp.toPx(), 20.6.dp.toPx()),
      strokeWidth = stroke, cap = StrokeCap.Round,
    )
    drawLine(Color.White, Offset(c, 6.4.dp.toPx()), Offset(c, 13.6.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(6.4.dp.toPx(), c), Offset(13.6.dp.toPx(), c), strokeWidth = stroke, cap = StrokeCap.Round)
  }
}

/** Four corner brackets: "fit to screen". */
@Composable
private fun FitScreenGlyph(modifier: Modifier = Modifier) {
  Canvas(modifier.size(24.dp)) {
    val stroke = 2.2.dp.toPx()
    val o = 2.dp.toPx()
    val i = 8.dp.toPx()
    val j = 16.dp.toPx()
    val k = 22.dp.toPx()
    fun corner(x1: Float, y1: Float, x2: Float, y2: Float) {
      drawLine(Color.White, Offset(x1, y1), Offset(x2, y2), strokeWidth = stroke, cap = StrokeCap.Round)
    }
    corner(o, i, o, o)
    corner(o, o, i, o)
    corner(j, o, k, o)
    corner(k, o, k, i)
    corner(o, j, o, k)
    corner(o, k, i, k)
    corner(j, k, k, k)
    corner(k, k, k, j)
  }
}
