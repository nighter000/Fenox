package com.local.filemanager.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.provider.Settings
import android.view.TextureView
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.formatDuration
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.theme.FmTeal
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class DragSide { None, Brightness, Volume }

private data class DragHint(val kind: DragSide, val value: Float)

/** Double-tap feedback, shown on the side of the screen that was tapped. */
private data class SeekHint(val forward: Boolean, val text: String)

/**
 * Built-in video player: full-screen playback with an auto-hiding HUD,
 * double-tap ±10s, vertical swipe for brightness (left half) / volume (right half)
 * and a rotate button.
 */
@Composable
fun VideoPlayerScreen(
  viewModel: VideoPlayerViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }
  val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

  // HUD visibility: any interaction re-arms the auto-hide timer.
  var hudVisible by remember { mutableStateOf(true) }
  var interaction by remember { mutableIntStateOf(0) }

  // Seek-bar scrubbing; non-null while the thumb is being dragged (0..1).
  var scrubFraction by remember { mutableStateOf<Float?>(null) }
  val scrubbing = scrubFraction != null

  // Transient overlays for double-tap seek and swipe brightness/volume.
  var seekHint by remember { mutableStateOf<SeekHint?>(null) }
  var dragHint by remember { mutableStateOf<DragHint?>(null) }

  var brightness by remember { mutableFloatStateOf(readInitialBrightness(activity)) }
  var volume by remember { mutableFloatStateOf(viewModel.state.value.volume) }
  var dragSide by remember { mutableStateOf(DragSide.None) }

  fun touch() {
    interaction++
  }

  // Auto-hide the HUD while playing.
  LaunchedEffect(hudVisible, interaction, state.isPlaying, scrubbing) {
    if (hudVisible && state.isPlaying && !scrubbing) {
      delay(3500L)
      hudVisible = false
    }
  }

  // Always show the HUD when playback ends or fails.
  LaunchedEffect(state.hasEnded, state.error) {
    if (state.hasEnded || state.error) hudVisible = true
  }

  LaunchedEffect(seekHint) {
    if (seekHint != null) {
      delay(650L)
      seekHint = null
    }
  }

  LaunchedEffect(dragHint) {
    if (dragHint != null) {
      delay(900L)
      dragHint = null
    }
  }

  // Immersive playback: hide system bars, keep the screen on, and restore everything on exit.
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
        window.attributes = window.attributes.apply {
          screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      }
    }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }

  Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
    // Letterboxed video surface.
    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      val aspect = state.videoAspect
      val containerAspect = if (maxHeight > 0.dp) maxWidth / maxHeight else 16f / 9f
      val surfaceModifier = if (aspect >= containerAspect) {
        Modifier.fillMaxWidth().aspectRatio(aspect)
      } else {
        Modifier.fillMaxHeight().aspectRatio(aspect)
      }
      AndroidView(
        factory = { ctx ->
          TextureView(ctx).apply {
            // Do NOT set a background color on the video view (and use TextureView
            // so video renders inside Compose's layer without SurfaceView hole-punch glitches).
            viewModel.attachSurface(this)
          }
        },
        onRelease = { view -> viewModel.detachSurface(view) },
        modifier = surfaceModifier,
      )
    }

    // Gesture layer: single tap toggles HUD, double tap seeks ±10s,
    // vertical swipe adjusts brightness (left half) or volume (right half).
    Box(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectTapGestures(
            onTap = {
              hudVisible = !hudVisible
              if (hudVisible) interaction++
            },
            onDoubleTap = { offset ->
              val forward = offset.x >= size.width / 2f
              viewModel.seekBy(if (forward) 10_000L else -10_000L)
              seekHint = SeekHint(forward, if (forward) "+10s" else "−10s")
            },
          )
        }
        .pointerInput(Unit) {
          detectVerticalDragGestures(
            onDragStart = { offset ->
              dragSide = if (offset.x < size.width / 2f) DragSide.Brightness else DragSide.Volume
              if (hudVisible) interaction++
            },
            onDragEnd = { dragSide = DragSide.None },
            onDragCancel = { dragSide = DragSide.None },
          ) { change, dragAmount ->
            change.consume()
            val span = size.height.coerceAtLeast(1) * 0.65f
            val delta = -dragAmount / span
            when (dragSide) {
              DragSide.Brightness -> {
                brightness = (brightness + delta).coerceIn(0.01f, 1f)
                activity?.window?.let { window ->
                  window.attributes = window.attributes.apply { screenBrightness = brightness }
                }
                dragHint = DragHint(DragSide.Brightness, brightness)
              }
              DragSide.Volume -> {
                volume = (volume + delta).coerceIn(0f, 1f)
                viewModel.setVolume(volume)
                dragHint = DragHint(DragSide.Volume, volume)
              }
              DragSide.None -> Unit
            }
          }
        },
    )

    // Buffering indicator.
    if (state.isBuffering && !state.error) {
      CircularProgressIndicator(
        color = Color.White,
        strokeWidth = 3.dp,
        modifier = Modifier.align(Alignment.Center).size(46.dp),
      )
    }

    // Double-tap seek feedback, anchored on the tapped side so it never
    // covers the center play button.
    seekHint?.let { hint ->
      Box(
        modifier = Modifier
          .align(if (hint.forward) Alignment.CenterEnd else Alignment.CenterStart)
          .padding(horizontal = 64.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0x99000000))
            .padding(horizontal = 22.dp, vertical = 12.dp),
        ) {
          Text(
            text = hint.text,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    // Brightness / volume swipe feedback.
    dragHint?.let { hint ->
      DragHintOverlay(hint = hint, modifier = Modifier.align(Alignment.Center))
    }

    // Playback failure message.
    if (state.error) {
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.player_video_error),
          color = Color.White,
          fontSize = 18.sp,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
        )
        state.errorDetail?.let { detail ->
          Spacer(Modifier.height(8.dp))
          Text(
            text = detail,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // Auto-hiding HUD.
    AnimatedVisibility(
      visible = hudVisible,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        // Scrims for legibility over bright video.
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
            .height(140.dp)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB3000000)))),
        )

        // Top bar: back, title, rotate.
        Row(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .displayCutoutPadding()
            .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = { touch(); onBack() }) {
            BackArrowGlyph(tint = Color.White)
          }
          Text(
            text = viewModel.title ?: stringResource(R.string.player_video_title),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 4.dp),
          )
          IconButton(
            onClick = {
              touch()
              // Force the orientation explicitly so the button also works when
              // the system's auto-rotate setting is off.
              activity?.requestedOrientation = if (landscape) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
              } else {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
              }
            },
          ) {
            RotateGlyph()
          }
        }

        // Center play / pause / replay button.
        if (!state.error) {
          Box(modifier = Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            Box(
              modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(Color(0x66000000))
                .clickable {
                  touch()
                  if (state.hasEnded) viewModel.replay() else viewModel.togglePlayPause()
                },
              contentAlignment = Alignment.Center,
            ) {
              when {
                state.hasEnded -> ReplayGlyph(modifier = Modifier.size(36.dp))
                state.isPlaying -> PauseGlyph(modifier = Modifier.size(36.dp))
                else -> PlayGlyph(modifier = Modifier.size(36.dp))
              }
            }
          }
        }

        // Bottom bar: seek bar with times.
        if (!state.error) {
          val duration = state.durationMs
          val position = scrubFraction?.let { (it * duration).toLong() } ?: state.positionMs
          val progress = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
          Row(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .displayCutoutPadding()
              .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = formatDuration(position),
              color = Color.White,
              fontSize = 12.sp,
              maxLines = 1,
              modifier = Modifier.width(52.dp),
            )
            Slider(
              value = scrubFraction ?: progress,
              onValueChange = { value ->
                if (duration > 0L) {
                  scrubFraction = value
                  interaction++
                }
              },
              onValueChangeFinished = {
                val fraction = scrubFraction
                if (fraction != null && duration > 0L) {
                  viewModel.seekTo((fraction * duration).toLong())
                }
                scrubFraction = null
                interaction++
              },
              colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.28f),
              ),
              modifier = Modifier.weight(1f),
            )
            Text(
              text = if (duration > 0L) formatDuration(duration) else "--:--",
              color = Color.White,
              fontSize = 12.sp,
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier.width(52.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DragHintOverlay(hint: DragHint, modifier: Modifier = Modifier) {
  val isBrightness = hint.kind == DragSide.Brightness
  val label = if (isBrightness) stringResource(R.string.player_brightness) else stringResource(R.string.player_volume)
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Color(0xB3000000))
      .padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (isBrightness) {
      BrightnessGlyph(modifier = Modifier.size(30.dp))
    } else {
      VolumeGlyph(muted = hint.value <= 0.001f, modifier = Modifier.size(30.dp))
    }
    Spacer(Modifier.height(9.dp))
    Box(
      modifier = Modifier
        .width(130.dp)
        .height(4.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(Color(0x55FFFFFF)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(hint.value.coerceIn(0f, 1f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(2.dp))
          .background(FmTeal),
      )
    }
    Spacer(Modifier.height(7.dp))
    Text(
      text = "$label  ${(hint.value * 100f).roundToInt()}%",
      color = Color.White,
      fontSize = 13.sp,
      maxLines = 1,
    )
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

/** Current window brightness, falling back to the system brightness setting. */
private fun readInitialBrightness(activity: Activity?): Float {
  val windowValue = activity?.window?.attributes?.screenBrightness ?: -1f
  if (windowValue >= 0f) return windowValue.coerceIn(0.01f, 1f)
  val system = try {
    Settings.System.getInt(activity?.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
  } catch (_: Exception) {
    128
  }
  return (system / 255f).coerceIn(0.01f, 1f)
}
