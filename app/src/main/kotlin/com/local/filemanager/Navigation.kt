package com.local.filemanager

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import com.local.filemanager.data.CloudStore
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.MediaKind
import com.local.filemanager.data.MediaViewMode
import com.local.filemanager.data.SettingsStore
import com.local.filemanager.data.TransitionMode
import com.local.filemanager.playback.AudioPlayback
import com.local.filemanager.playback.AudioTrack
import com.local.filemanager.ui.analysis.AnalysisScreen
import com.local.filemanager.ui.analysis.AnalysisViewModel
import com.local.filemanager.ui.browser.BrowserScreen
import com.local.filemanager.ui.browser.BrowserViewModel
import com.local.filemanager.ui.cloud.CloudBrowserScreen
import com.local.filemanager.ui.cloud.CloudScreen
import com.local.filemanager.ui.home.HomeScreen
import com.local.filemanager.ui.home.HomeViewModel
import com.local.filemanager.ui.media.MediaScreen
import com.local.filemanager.ui.media.MediaViewModel
import com.local.filemanager.ui.newfiles.NewFilesScreen
import com.local.filemanager.ui.newfiles.NewFilesViewModel
import com.local.filemanager.ui.recyclebin.RecycleBinScreen
import com.local.filemanager.ui.recyclebin.RecycleBinViewModel
import com.local.filemanager.ui.player.AudioPlayerScreen
import com.local.filemanager.ui.player.MiniPlayerBar
import com.local.filemanager.ui.player.VideoPlayerScreen
import com.local.filemanager.ui.player.VideoPlayerViewModel
import com.local.filemanager.ui.settings.CustomizationScreen
import com.local.filemanager.ui.settings.LanguageSettingsScreen
import com.local.filemanager.ui.settings.SettingsScreen
import com.local.filemanager.ui.viewer.PhotoViewerScreen

@Composable
fun MainNavigation(settingsStore: SettingsStore) {
  val backStack = rememberNavBackStack(Home)
  val context = LocalContext.current
  val appContext = context.applicationContext
  val cloudStore = CloudStore.get(appContext)
  val activity = context as? Activity
  val currentKey = backStack.lastOrNull()
  val playback by AudioPlayback.state.collectAsStateWithLifecycle()
  val transitionMode by settingsStore.transitionMode.collectAsStateWithLifecycle()

  // The mini player follows the user everywhere except the full players.
  val showMiniPlayer =
    playback.hasTrack && currentKey != AudioPlayer && currentKey !is VideoPlayer && currentKey !is PhotoViewer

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
        transitionSpec = { transitionMode.screenTransition() },
        popTransitionSpec = { transitionMode.screenTransition() },
        predictivePopTransitionSpec = { transitionMode.screenTransition() },
        entryProvider =
          entryProvider {
            entry<Home> {
              val vm: HomeViewModel = viewModel { HomeViewModel(FileRepository(appContext)) }
              val bookmarks by settingsStore.bookmarks.collectAsStateWithLifecycle()
              HomeScreen(
                onOpenFolder = { path -> backStack.add(Browser(path)) },
                onOpenAnalysis = { backStack.add(Analysis) },
                onOpenMedia = { kind -> backStack.add(Media(kind.name)) },
                onOpenNewFiles = { backStack.add(NewFiles) },
                onOpenRecycleBin = { backStack.add(RecycleBin) },
                onOpenCloud = { backStack.add(Cloud) },
                onOpenSettings = { backStack.add(Settings) },
                viewModel = vm,
                bookmarks = bookmarks,
                onOpenBookmark = { path -> backStack.add(Browser(path)) },
                onRemoveBookmark = settingsStore::removeBookmark,
              )
            }
            entry<Browser> { key ->
              val vm: BrowserViewModel =
                viewModel(key = "browser-${key.path ?: "root"}-${key.analyze}") {
                  BrowserViewModel(FileRepository(appContext), key.path, startInAnalyzeMode = key.analyze)
                }
              val bookmarks by settingsStore.bookmarks.collectAsStateWithLifecycle()
              BrowserScreen(
                viewModel = vm,
                onNavigateHome = { goHome() },
                onOpenPath = { path, analyze -> backStack.add(Browser(path, analyze)) },
                onPlayVideo = { uri, title -> backStack.add(VideoPlayer(uri, title)) },
                onPlayAudio = { tracks, index -> playAudio(tracks, index) },
                onOpenPhoto = { path, title -> backStack.add(PhotoViewer(path, title)) },
                bookmarkedPaths = bookmarks,
                onAddBookmark = { path -> settingsStore.addBookmark(path) },
                onRemoveBookmark = { path -> settingsStore.removeBookmark(path) },
                onOpenSettings = { backStack.add(Settings) },
                onOpenAnalysis = { backStack.add(Analysis) },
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
              val gridColumns by settingsStore.mediaGridColumns.collectAsStateWithLifecycle()
              val viewModes by settingsStore.mediaViewModes.collectAsStateWithLifecycle()
              val defaultMode = if (kind == MediaKind.Audio) MediaViewMode.List else MediaViewMode.Grid
              MediaScreen(
                viewModel = vm,
                onBack = { goBack() },
                onNavigateHome = { goHome() },
                onPlayVideo = { uri, title -> backStack.add(VideoPlayer(uri, title)) },
                onPlayAudio = { tracks, index -> playAudio(tracks, index) },
                onOpenPhoto = { path, title -> backStack.add(PhotoViewer(path, title)) },
                gridColumns = gridColumns,
                onGridColumnsChange = settingsStore::setMediaGridColumns,
                viewMode = viewModes[kind] ?: defaultMode,
                onViewModeChange = { mode -> settingsStore.setMediaViewMode(kind, mode) },
              )
            }
            entry<NewFiles> {
              val vm: NewFilesViewModel = viewModel {
                NewFilesViewModel(FileRepository(appContext), settingsStore)
              }
              NewFilesScreen(
                viewModel = vm,
                onBack = { goBack() },
                onNavigateHome = { goHome() },
                onPlayVideo = { uri, title -> backStack.add(VideoPlayer(uri, title)) },
                onPlayAudio = { tracks, index -> playAudio(tracks, index) },
                onOpenPhoto = { path, title -> backStack.add(PhotoViewer(path, title)) },
              )
            }
            entry<RecycleBin> {
              val vm: RecycleBinViewModel = viewModel { RecycleBinViewModel(FileRepository(appContext)) }
              RecycleBinScreen(
                viewModel = vm,
                onBack = { goBack() },
                onNavigateHome = { goHome() },
              )
            }
            entry<Cloud> {
              CloudScreen(
                cloudStore = cloudStore,
                onOpenAccount = { id -> backStack.add(CloudBrowser(id)) },
                onBack = { goBack() },
              )
            }
            entry<CloudBrowser> { key ->
              CloudBrowserScreen(
                cloudStore = cloudStore,
                accountId = key.accountId,
                onBack = { goBack() },
              )
            }
            entry<Settings> {
              val themeMode by settingsStore.themeMode.collectAsStateWithLifecycle()
              val appLanguage by settingsStore.appLanguage.collectAsStateWithLifecycle()
              SettingsScreen(
                themeMode = themeMode,
                appLanguage = appLanguage,
                onSelectTheme = settingsStore::setThemeMode,
                onOpenCustomization = { backStack.add(CustomizationSettings) },
                onOpenLanguages = { backStack.add(LanguageSettings) },
                onBack = { goBack() },
              )
            }
            entry<CustomizationSettings> {
              val themeMode by settingsStore.themeMode.collectAsStateWithLifecycle()
              val themeStyle by settingsStore.themeStyle.collectAsStateWithLifecycle()
              val windows98Colors by settingsStore.windows98Colors.collectAsStateWithLifecycle()
              val iconStyle by settingsStore.iconStyle.collectAsStateWithLifecycle()
              val settingsTransition by settingsStore.transitionMode.collectAsStateWithLifecycle()
              val folderColorArgb by settingsStore.folderColorArgb.collectAsStateWithLifecycle()
              val materialYouColors by settingsStore.materialYouColors.collectAsStateWithLifecycle()
              CustomizationScreen(
                themeStyle = themeStyle,
                windows98Colors = windows98Colors,
                darkTheme = themeMode == com.local.filemanager.data.ThemeMode.Dark,
                iconStyle = iconStyle,
                transitionMode = settingsTransition,
                folderColorArgb = folderColorArgb,
                materialYouColors = materialYouColors,
                onSelectThemeStyle = settingsStore::setThemeStyle,
                onSetWindows98Color = settingsStore::setWindows98Color,
                onResetWindows98Colors = settingsStore::resetWindows98Colors,
                onSelectIconStyle = settingsStore::setIconStyle,
                onSelectTransition = settingsStore::setTransitionMode,
                onSelectFolderColor = settingsStore::setFolderColorArgb,
                onToggleMaterialYouColors = settingsStore::setMaterialYouColors,
                onBack = { goBack() },
              )
            }
            entry<LanguageSettings> {
              val appLanguage by settingsStore.appLanguage.collectAsStateWithLifecycle()
              LanguageSettingsScreen(
                appLanguage = appLanguage,
                onSelectLanguage = settingsStore::setAppLanguage,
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
            entry<PhotoViewer> { key ->
              PhotoViewerScreen(path = key.path, title = key.title, onBack = { goBack() })
            }
          },
      )
    }

    val instant = transitionMode == TransitionMode.Instant
    AnimatedVisibility(
      visible = showMiniPlayer,
      enter = if (instant) EnterTransition.None else slideInVertically { it } + fadeIn(),
      exit = if (instant) ExitTransition.None else slideOutVertically { it } + fadeOut(),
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

private const val SCREEN_FADE_MILLIS = 180

/** Screen transition chosen in Settings: a short cross-fade, or none at all to save CPU. */
private fun TransitionMode.screenTransition(): ContentTransform = when (this) {
  TransitionMode.Fade -> fadeIn(tween(SCREEN_FADE_MILLIS)) togetherWith fadeOut(tween(SCREEN_FADE_MILLIS))
  TransitionMode.Instant -> EnterTransition.None togetherWith ExitTransition.None
}
