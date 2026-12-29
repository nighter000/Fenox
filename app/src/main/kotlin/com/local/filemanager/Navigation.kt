package com.local.filemanager

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.MediaKind
import com.local.filemanager.data.SettingsStore
import com.local.filemanager.playback.AudioPlayback
import com.local.filemanager.playback.AudioTrack
import com.local.filemanager.ui.analysis.AnalysisScreen
import com.local.filemanager.ui.analysis.AnalysisViewModel
import com.local.filemanager.ui.browser.BrowserScreen
import com.local.filemanager.ui.browser.BrowserViewModel
import com.local.filemanager.ui.home.HomeScreen
import com.local.filemanager.ui.home.HomeViewModel
import com.local.filemanager.ui.media.MediaScreen
import com.local.filemanager.ui.media.MediaViewModel
import com.local.filemanager.ui.player.AudioPlayerScreen
import com.local.filemanager.ui.player.MiniPlayerBar
import com.local.filemanager.ui.player.VideoPlayerScreen
import com.local.filemanager.ui.player.VideoPlayerViewModel
import com.local.filemanager.ui.settings.SettingsScreen

@Composable
fun MainNavigation(settingsStore: SettingsStore) {
  val backStack = rememberNavBackStack(Home)
  val context = LocalContext.current
  val appContext = context.applicationContext
  val activity = context as? Activity
  val currentKey = backStack.lastOrNull()
  val playback by AudioPlayback.state.collectAsStateWithLifecycle()

  // The mini player follows the user everywhere except the full players.
  val showMiniPlayer = playback.hasTrack && currentKey != AudioPlayer && currentKey !is VideoPlayer

  fun goBack() {
    if (backStack.size > 1) backStack.removeLastOrNull() else activity?.finish()
  }

  fun goHome() {
    while (backStack.size > 1) backStack.removeLastOrNull()
  }

  fun openAudioPlayer() {
    if (backStack.lastOrNull() != AudioPlayer) backStack.add(AudioPlayer)
  }

  fun playAudio(tracks: List<AudioTrack>, startIndex: Int) {
    AudioPlayback.playQueue(tracks, startIndex)
    openAudioPlayer()
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier = Modifier
        .weight(1f)
        // The mini player's surface already sits behind the navigation bar.
        .then(
          if (showMiniPlayer) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier
        ),
    ) {
      NavDisplay(
        backStack = backStack,
        modifier = Modifier.fillMaxSize(),
        onBack = { goBack() },
        entryProvider =
          entryProvider {
            entry<Home> {
              val vm: HomeViewModel = viewModel { HomeViewModel(FileRepository(appContext)) }
              HomeScreen(
                onOpenFolder = { path -> backStack.add(Browser(path)) },
                onOpenAnalysis = { backStack.add(Analysis) },
                onOpenMedia = { kind -> backStack.add(Media(kind.name)) },
                onOpenSettings = { backStack.add(Settings) },
                viewModel = vm,
              )
            }
            entry<Browser> { key ->
              val vm: BrowserViewModel =
                viewModel(key = "browser-${key.path ?: "root"}") {
                  BrowserViewModel(FileRepository(appContext), key.path)
                }
              BrowserScreen(
                viewModel = vm,
                onNavigateHome = { goHome() },
                onOpenPath = { path -> backStack.add(Browser(path)) },
                onPlayVideo = { uri, title -> backStack.add(VideoPlayer(uri, title)) },
                onPlayAudio = { tracks, index -> playAudio(tracks, index) },
              )
            }
            entry<Analysis> {
              val vm: AnalysisViewModel = viewModel { AnalysisViewModel(FileRepository(appContext)) }
              AnalysisScreen(
                viewModel = vm,
                onBack = { goBack() },
              )
            }
            entry<Media> { key ->
              val kind = runCatching { MediaKind.valueOf(key.kind) }.getOrDefault(MediaKind.Video)
              val vm: MediaViewModel =
                viewModel(key = "media-${kind.name}") { MediaViewModel(FileRepository(appContext), kind) }
              MediaScreen(
                viewModel = vm,
                onBack = { goBack() },
                onNavigateHome = { goHome() },
                onPlayVideo = { uri, title -> backStack.add(VideoPlayer(uri, title)) },
                onPlayAudio = { tracks, index -> playAudio(tracks, index) },
              )
            }
            entry<Settings> {
              val themeMode by settingsStore.themeMode.collectAsStateWithLifecycle()
              SettingsScreen(
                themeMode = themeMode,
                onSelectTheme = settingsStore::setThemeMode,
                onBack = { goBack() },
              )
            }
            entry<VideoPlayer> { key ->
              val vm: VideoPlayerViewModel =
                viewModel(key = "video-${key.uri}") {
                  VideoPlayerViewModel(appContext, key.uri, key.title)
                }
              VideoPlayerScreen(
                viewModel = vm,
                onBack = { goBack() },
              )
            }
            entry<AudioPlayer> {
              AudioPlayerScreen(onBack = { goBack() })
            }
          },
      )
    }

    AnimatedVisibility(
      visible = showMiniPlayer,
      enter = slideInVertically { it } + fadeIn(),
      exit = slideOutVertically { it } + fadeOut(),
    ) {
      MiniPlayerBar(
        state = playback,
        onOpen = { openAudioPlayer() },
        onTogglePlay = { AudioPlayback.togglePlayPause() },
        onNext = { AudioPlayback.skipNext() },
      )
    }
  }
}
