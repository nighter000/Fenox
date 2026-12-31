package com.local.filemanager.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.playback.AudioPlaybackState
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary

/**
 * Compact playback bar shown above the bottom of every screen while an audio
 * track is loaded. Tapping it opens the full player; play/pause and next work
 * right from the bar.
 */
@Composable
fun MiniPlayerBar(
  state: AudioPlaybackState,
  onOpen: () -> Unit,
  onTogglePlay: () -> Unit,
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Mini(state, onOpen, onTogglePlay, onNext, modifier)
    return
  }
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = FmCardBg,
    shadowElevation = 8.dp,
  ) {
    // The surface colour extends behind the system navigation bar.
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = FmDivider, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onOpen)
          .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AudioCoverArt(
          artworkUri = state.artworkUri,
          cornerRadius = 6.dp,
          glyphFraction = 0.48f,
          modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = state.title ?: stringResource(R.string.player_unknown_title),
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = FmTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = state.artist ?: stringResource(R.string.player_unknown_artist),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = FmTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.width(4.dp))
        IconButton(
          onClick = onTogglePlay,
          modifier = Modifier.size(44.dp),
        ) {
          if (state.isBuffering) {
            CircularProgressIndicator(
              color = FmTeal,
              strokeWidth = 2.dp,
              modifier = Modifier.size(22.dp),
            )
          } else if (state.isPlaying) {
            PauseGlyph(modifier = Modifier.size(26.dp), tint = FmTextPrimary)
          } else {
            PlayGlyph(modifier = Modifier.size(26.dp), tint = FmTextPrimary)
          }
        }
        IconButton(
          onClick = onNext,
          enabled = state.hasNext,
          modifier = Modifier.size(44.dp),
        ) {
          SkipNextGlyph(
            modifier = Modifier.size(26.dp),
            tint = if (state.hasNext) FmTextPrimary else FmTextSecondary.copy(alpha = 0.45f),
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 70)
@Composable
fun MiniPlayerLightPreview() {
  FileManagerTheme {
    MiniPlayerBar(
      state = AudioPlaybackState(
        hasTrack = true,
        isPlaying = true,
        title = "Midnight City",
        artist = "M83",
        hasNext = true,
      ),
      onOpen = {},
      onTogglePlay = {},
      onNext = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 70)
@Composable
fun MiniPlayerDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    MiniPlayerBar(
      state = AudioPlaybackState(
        hasTrack = true,
        isPlaying = false,
        title = "Midnight City",
        artist = "M83",
        hasNext = true,
      ),
      onOpen = {},
      onTogglePlay = {},
      onNext = {},
    )
  }
}
