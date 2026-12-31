package com.local.filemanager.ui.win98

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.local.filemanager.R
import com.local.filemanager.data.formatDuration
import com.local.filemanager.playback.AudioPlaybackState
import com.local.filemanager.ui.player.*

@Composable
private fun Transport(state: AudioPlaybackState, action: () -> Unit) {
  Button98(action, Modifier.width(54.dp), stringResource(if (state.isPlaying) R.string.player_pause else R.string.player_play),
    enabled = state.hasTrack, sound = 0) {
    if (state.isPlaying) PauseGlyph(tint = Ink) else PlayGlyph(tint = Ink)
  }
}

@Composable
private fun Next(state: AudioPlaybackState, action: () -> Unit) {
  Button98(action, Modifier.width(46.dp), stringResource(R.string.player_next), enabled = state.hasNext, sound = 0) {
    SkipNextGlyph(tint = Ink)
  }
}

@Composable
internal fun Mini(state: AudioPlaybackState, open: () -> Unit, play: () -> Unit, next: () -> Unit, modifier: Modifier) {
  Row(modifier.fillMaxWidth().background(Face).edge(flat = true).padding(2.dp),
    verticalAlignment = Alignment.CenterVertically) {
    Button98(open, Modifier.weight(1f), sound = 0) {
      Pixel(R.drawable.w98_media_player, 23)
      Label(state.title ?: stringResource(R.string.player_unknown_title), Modifier.weight(1f).padding(horizontal = 5.dp))
      Label(formatDuration(state.positionMs), Modifier.edge(true).background(Ink).padding(4.dp), Color.Green, size = 14f)
    }
    Transport(state, play)
    Next(state, next)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Deck(
  state: AudioPlaybackState, back: () -> Unit, play: () -> Unit, previous: () -> Unit, next: () -> Unit,
  seek: (Long) -> Unit, shuffle: () -> Unit, repeat: () -> Unit,
) {
  val duration = state.durationMs.coerceAtLeast(0)
  var drag by remember(state.title, duration) { mutableStateOf<Float?>(null) }
  val progress = drag ?: (state.positionMs.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f)
  val title = if (state.hasTrack) state.title ?: stringResource(R.string.player_unknown_title)
    else stringResource(R.string.player_nothing_playing)
  Window(R.drawable.w98_media_player, stringResource(R.string.player_now_playing), back) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Box(Modifier.widthIn(max = 346.dp).fillMaxWidth().aspectRatio(1f).edge(true).background(Ink),
        contentAlignment = Alignment.Center) {
        if (state.artworkUri == null) Pixel(R.drawable.w98_media_player, 88)
        else AudioCoverArt(state.artworkUri, Modifier.fillMaxSize(), cornerRadius = 0.dp)
      }
      if (state.isBuffering) LinearProgressIndicator(Modifier.fillMaxWidth())
      Column(Modifier.fillMaxWidth().edge(true).background(Paper).padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Label(title, bold = true, lines = 3, size = 17f)
        if (state.hasTrack) Label(listOfNotNull(state.artist ?: stringResource(R.string.player_unknown_artist), state.album)
          .joinToString(" / "), lines = 3)
      }
      Slider(progress, { drag = it }, enabled = duration > 0, onValueChangeFinished = {
        drag?.let { seek((it * duration).toLong()) }
        drag = null
      }, thumb = { Spacer(Modifier.size(17.dp, 32.dp).background(Face).edge()) },
        track = { Spacer(Modifier.fillMaxWidth().height(6.dp).edge(true).background(Shade)) })
      Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
        Button98(previous, Modifier.width(46.dp), stringResource(R.string.player_previous), enabled = state.hasPrevious, sound = 0) {
          SkipPreviousGlyph(tint = Ink)
        }
        Transport(state, play)
        Next(state, next)
        Spacer(Modifier.width(14.dp))
        Button98(shuffle, Modifier.width(46.dp), stringResource(R.string.player_shuffle), state.shuffle, state.hasTrack, sound = 0) {
          ShuffleGlyph(tint = Ink)
        }
        Button98(repeat, Modifier.width(46.dp), stringResource(R.string.player_repeat),
          state.repeatMode != Player.REPEAT_MODE_OFF, state.hasTrack, sound = 0) {
          RepeatGlyph(tint = Ink, one = state.repeatMode == Player.REPEAT_MODE_ONE)
        }
      }
      Status(stringResource(R.string.cat_audio), formatDuration((progress * duration).toLong()) + " / " + formatDuration(duration))
    }
  }
}
