package com.local.filemanager.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.local.filemanager.R
import com.local.filemanager.data.formatDuration
import com.local.filemanager.playback.AudioPlayback
import com.local.filemanager.playback.AudioPlaybackState
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBarTrack
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary

/**
 * Full audio player HUD: cover art, title/artist, seek bar, previous/next,
 * shuffle and repeat. Playback itself lives in PlaybackService, so leaving
 * this screen keeps the music going and shows the mini player instead.
 */
@Composable
fun AudioPlayerScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by AudioPlayback.state.collectAsStateWithLifecycle()
  AudioPlayerContent(
    state = state,
    onBack = onBack,
    onTogglePlay = AudioPlayback::togglePlayPause,
    onPrevious = AudioPlayback::skipPrevious,
    onNext = AudioPlayback::skipNext,
    onSeek = AudioPlayback::seekTo,
    onToggleShuffle = AudioPlayback::toggleShuffle,
    onCycleRepeat = AudioPlayback::cycleRepeat,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AudioPlayerContent(
  state: AudioPlaybackState,
  onBack: () -> Unit,
  onTogglePlay: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Deck(state, onBack, onTogglePlay, onPrevious, onNext, onSeek, onToggleShuffle, onCycleRepeat)
    return
  }
  // Seek-bar scrubbing; non-null while the thumb is being dragged (0..1).
  var scrubFraction by remember { mutableStateOf<Float?>(null) }

  val hasTrack = state.hasTrack
  val duration = state.durationMs
  val position = scrubFraction?.let { (it * duration).toLong() } ?: state.positionMs
  val progress = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
  val repeatOne = state.repeatMode == Player.REPEAT_MODE_ONE
  val repeatActive = state.repeatMode != Player.REPEAT_MODE_OFF
  val prevEnabled = hasTrack && state.hasPrevious
  val nextEnabled = hasTrack && state.hasNext

  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.player_now_playing),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Cover art fills the free space, kept square so it also fits in landscape.
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(top = 14.dp, bottom = 18.dp),
        contentAlignment = Alignment.Center,
      ) {
        val side = minOf(maxWidth, maxHeight)
        AudioCoverArt(
          artworkUri = if (hasTrack) state.artworkUri else null,
          cornerRadius = 16.dp,
          modifier = Modifier.size(side),
        )
      }

      Text(
        text = if (hasTrack) {
          state.title ?: stringResource(R.string.player_unknown_title)
        } else {
          stringResource(R.string.player_nothing_playing)
        },
        fontSize = 21.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = FmTextPrimary,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = if (hasTrack) {
          listOfNotNull(
            state.artist ?: stringResource(R.string.player_unknown_artist),
            state.album,
          ).joinToString(" · ")
        } else {
          ""
        },
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        color = FmTextSecondary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .fillMaxWidth()
          .height(20.dp),
      )

      Spacer(Modifier.height(10.dp))

      Slider(
        value = scrubFraction ?: progress,
        onValueChange = { value ->
          if (hasTrack && duration > 0L) scrubFraction = value
        },
        onValueChangeFinished = {
          val fraction = scrubFraction
          if (fraction != null && duration > 0L) onSeek((fraction * duration).toLong())
          scrubFraction = null
        },
        enabled = hasTrack && duration > 0L,
        colors = SliderDefaults.colors(
          thumbColor = FmTeal,
          activeTrackColor = FmTeal,
          inactiveTrackColor = FmBarTrack,
          disabledThumbColor = FmBarTrack,
          disabledActiveTrackColor = FmBarTrack,
          disabledInactiveTrackColor = FmBarTrack,
        ),
        modifier = Modifier.fillMaxWidth(),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatDuration(position),
          fontSize = 12.5.sp,
          color = FmTextSecondary,
        )
        Text(
          text = if (duration > 0L) formatDuration(duration) else "--:--",
          fontSize = 12.5.sp,
          color = FmTextSecondary,
        )
      }

      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onToggleShuffle,
          enabled = hasTrack,
          modifier = Modifier.size(48.dp),
        ) {
          ShuffleGlyph(
            modifier = Modifier.size(25.dp),
            tint = if (state.shuffle) FmTeal else controlTint(hasTrack),
          )
        }
        IconButton(
          onClick = onPrevious,
          enabled = prevEnabled,
          modifier = Modifier.size(56.dp),
        ) {
          SkipPreviousGlyph(
            modifier = Modifier.size(34.dp),
            tint = controlTint(prevEnabled),
          )
        }
        Box(
          modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(if (hasTrack) FmTeal else FmBarTrack)
            .clickable(enabled = hasTrack, onClick = onTogglePlay),
          contentAlignment = Alignment.Center,
        ) {
          when {
            hasTrack && state.isBuffering -> CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.5.dp,
              modifier = Modifier.size(30.dp),
            )
            state.isPlaying -> PauseGlyph(modifier = Modifier.size(34.dp))
            else -> PlayGlyph(modifier = Modifier.size(34.dp))
          }
        }
        IconButton(
          onClick = onNext,
          enabled = nextEnabled,
          modifier = Modifier.size(56.dp),
        ) {
          SkipNextGlyph(
            modifier = Modifier.size(34.dp),
            tint = controlTint(nextEnabled),
          )
        }
        IconButton(
          onClick = onCycleRepeat,
          enabled = hasTrack,
          modifier = Modifier.size(48.dp),
        ) {
          RepeatGlyph(
            modifier = Modifier.size(25.dp),
            tint = if (repeatActive) FmTeal else controlTint(hasTrack),
            one = repeatOne,
          )
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun controlTint(enabled: Boolean): Color =
  if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.45f)

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

private val previewPlayingState = AudioPlaybackState(
  connected = true,
  hasTrack = true,
  isPlaying = true,
  positionMs = 61_000L,
  durationMs = 243_000L,
  title = "Midnight City",
  artist = "M83",
  album = "Hurry Up, We're Dreaming",
  repeatMode = Player.REPEAT_MODE_ALL,
  hasNext = true,
  hasPrevious = true,
)

private val previewEmptyState = AudioPlaybackState()

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun AudioPlayerLightPreview() {
  FileManagerTheme {
    AudioPlayerContent(
      state = previewPlayingState,
      onBack = {},
      onTogglePlay = {},
      onPrevious = {},
      onNext = {},
      onSeek = {},
      onToggleShuffle = {},
      onCycleRepeat = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun AudioPlayerDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    AudioPlayerContent(
      state = previewPlayingState.copy(shuffle = true, repeatMode = Player.REPEAT_MODE_ONE),
      onBack = {},
      onTogglePlay = {},
      onPrevious = {},
      onNext = {},
      onSeek = {},
      onToggleShuffle = {},
      onCycleRepeat = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun AudioPlayerEmptyPreview() {
  FileManagerTheme {
    AudioPlayerContent(
      state = previewEmptyState,
      onBack = {},
      onTogglePlay = {},
      onPrevious = {},
      onNext = {},
      onSeek = {},
      onToggleShuffle = {},
      onCycleRepeat = {},
    )
  }
}
