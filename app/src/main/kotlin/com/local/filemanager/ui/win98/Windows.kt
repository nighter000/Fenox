package com.local.filemanager.ui.win98

import android.app.Activity
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Environment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.local.filemanager.*
import com.local.filemanager.R
import com.local.filemanager.RecycleBin
import com.local.filemanager.data.*
import com.local.filemanager.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.Date

internal val DesktopFont = FontFamily(Font(R.font.ms_sans_serif), Font(R.font.ms_sans_serif_bold, FontWeight.Bold))
internal val LocalWindows = staticCompositionLocalOf<Shell?> { null }

internal class Shell(val store: SettingsStore, private val stack: NavBackStack<NavKey>) {
  private var pool: SoundPool? = null
  private val effects = mutableMapOf<Int, Int>()
  var menu by mutableStateOf(false)
  var details by mutableStateOf(true)
  val current get() = stack.lastOrNull()
  val minimized get() = current == Home && stack.size > 1
  val task get() = if (minimized) stack.getOrNull(stack.lastIndex - 1) else current

  fun load(context: Context) {
    pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build().also { sound ->
        for (res in listOf(R.raw.w98_start, R.raw.w98_chimes, R.raw.w98_ding, R.raw.w98_recycle)) {
          effects[res] = sound.load(context, res, 1)
        }
      }
  }

  fun release() {
    pool?.release()
    pool = null
    effects.clear()
  }

  fun play(res: Int = R.raw.w98_start) {
    if (!store.sounds.value) return
    val volume = if (res == R.raw.w98_start) .72f else .35f
    effects[res]?.let { pool?.play(it, volume, volume, 1, 0, 1f) }
  }

  fun sounds(on: Boolean) {
    store.setSounds(on)
    if (on) play(R.raw.w98_chimes) else pool?.autoPause()
  }

  fun open(key: NavKey) {
    menu = false
    if (key == Home) {
      while (stack.size > 1) stack.removeLastOrNull()
    } else if (current != key) stack.add(key)
  }

  fun back() {
    menu = false
    if (stack.size > 1) stack.removeLastOrNull()
  }

  fun minimize() {
    menu = false
    if (current != Home) stack.add(Home) else if (minimized) back()
  }
}

private val palette = LightPalette.copy(
  appBar = Navy, appBarContent = Paper, screenBg = Face, cardBg = Paper, textPrimary = Ink,
  textSecondary = Color(0xff404040), teal = Navy, onTeal = Paper, tileBorder = Shade, divider = Face,
  chipBg = Face, chipBorder = Shade, breadcrumbBg = Face, folderFront = Color(0xffffdf7e),
  folderBack = Color(0xffb28524), mediaBar = Navy, mediaCrumb = Face, mediaBg = Paper,
  mediaCrumbText = Ink, mediaLabel = Ink, mediaSubLabel = Color.DarkGray, mediaTile = Paper,
)
private val classic = lightColorScheme(primary = Navy, onPrimary = Paper, secondary = Navy, onSecondary = Paper,
  background = Teal, surface = Face, onSurface = Ink, onSurfaceVariant = Color.DarkGray,
  primaryContainer = Navy, onPrimaryContainer = Paper, surfaceContainer = Face, outline = Shade)
private val corner = androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
private val square = Shapes(corner, corner, corner, corner, corner)

@Composable
internal fun Windows(store: SettingsStore, stack: NavBackStack<NavKey>, content: @Composable () -> Unit) {
  val context = LocalContext.current
  val win = remember(store, stack) { Shell(store, stack) }
  val key = win.current
  val video = key is VideoPlayer
  val face = MaterialTheme.typography
  DisposableEffect(win) {
    win.load(context.applicationContext)
    onDispose { win.release() }
  }
  LaunchedEffect(key) { win.menu = false }
  CompositionLocalProvider(LocalWindows provides win, LocalFmPalette provides palette,
    LocalMaterialYouColors provides false, LocalIconStyle provides IconStyle.Default, LocalFolderColor provides null) {
    MaterialTheme(colorScheme = classic, shapes = square, typography = face.copy(
      bodyMedium = face.bodyMedium.copy(fontFamily = DesktopFont),
      bodyLarge = face.bodyLarge.copy(fontFamily = DesktopFont),
      labelLarge = face.labelLarge.copy(fontFamily = DesktopFont),
      titleLarge = face.titleLarge.copy(fontFamily = DesktopFont),
      titleMedium = face.titleMedium.copy(fontFamily = DesktopFont),
    )) {
      if (video) content() else Column(Modifier.fillMaxSize().background(Teal).statusBarsPadding()
        .background(Face).navigationBarsPadding().imePadding()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
          content()
          if (win.menu) Start(win)
        }
        Dock(win)
      }
    }
  }
}

@Composable
private fun Dock(win: Shell) {
  val sounds by win.store.sounds.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val time = remember(context) { android.text.format.DateFormat.getTimeFormat(context) }
  var clock by remember { mutableStateOf(time.format(Date())) }
  LaunchedEffect(time) {
    while (true) {
      delay(60000 - System.currentTimeMillis() % 60000)
      clock = time.format(Date())
    }
  }
  val (icon, name) = when (val key = win.task) {
    is Browser -> R.drawable.w98_folder_open to (key.path?.substringAfterLast('/') ?: stringResource(R.string.internal_storage))
    Settings, CustomizationSettings, LanguageSettings -> R.drawable.w98_settings to stringResource(R.string.settings)
    RecycleBin -> R.drawable.w98_recycle_bin to stringResource(R.string.cat_recycle_bin)
    Analysis -> R.drawable.w98_hard_disk_drive to stringResource(R.string.cat_storage_analysis)
    Cloud, is CloudBrowser -> R.drawable.w98_network to stringResource(R.string.cat_cloud)
    AudioPlayer -> R.drawable.w98_media_player to stringResource(R.string.cat_audio)
    NewFiles -> R.drawable.w98_find_file to stringResource(R.string.cat_new_files)
    is Media -> when (key.kind) {
      "Image" -> R.drawable.w98_paint to stringResource(R.string.cat_images)
      "Video" -> R.drawable.w98_video to stringResource(R.string.cat_video)
      else -> R.drawable.w98_media_player to stringResource(R.string.cat_audio)
    }
    else -> R.drawable.w98_desktop to stringResource(R.string.app_name)
  }
  Spacer(Modifier.fillMaxWidth().height(2.dp).background(Brush.verticalGradient(listOf(Paper, Face))))
  Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp),
    verticalAlignment = Alignment.CenterVertically) {
    Button98({ win.menu = !win.menu }, Modifier.widthIn(max = 125.dp).width(IntrinsicSize.Max), active = win.menu) {
      Spacer(Modifier.width(4.dp))
      Pixel(R.drawable.w98_logo, 27)
      Label(stringResource(R.string.w98_start), Modifier.padding(horizontal = 5.dp), bold = true, size = 16.5f)
    }
    Spacer(Modifier.height(36.dp).width(2.dp).background(Brush.horizontalGradient(listOf(Shade, Paper))))
    Button98({ if (win.task == Home) win.open(Settings) else win.minimize() }, Modifier.weight(1f),
      active = !win.minimized && win.task != Home) {
      Spacer(Modifier.width(4.dp))
      Pixel(icon, 22)
      Label(name, Modifier.weight(1f).padding(horizontal = 6.dp), bold = !win.minimized)
    }
    Row(Modifier.edge(true, true).heightIn(min = 37.dp), verticalAlignment = Alignment.CenterVertically) {
      Button98({ win.sounds(!sounds) }, Modifier.width(44.dp).semantics { toggleableState = ToggleableState(sounds) }, stringResource(R.string.w98_sound), flat = true, sound = 0) {
        Box(contentAlignment = Alignment.Center) {
          Pixel(R.drawable.w98_speaker, 22)
          if (!sounds) Canvas(Modifier.size(24.dp)) {
            drawLine(Color.Red, androidx.compose.ui.geometry.Offset(0f, size.height),
              androidx.compose.ui.geometry.Offset(size.width, 0f), 2.dp.toPx())
          }
        }
      }
      Label(clock, Modifier.widthIn(max = 94.dp).padding(end = 7.dp), size = 14f)
    }
  }
}

@Composable
private fun BoxScope.Start(win: Shell) {
  val context = LocalContext.current
  val favorites by win.store.bookmarks.collectAsStateWithLifecycle()
  BackHandler { win.menu = false }
  Box(Modifier.matchParentSize().clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { win.menu = false })
  Box(Modifier.align(Alignment.BottomStart).padding(start = 3.dp).width(277.dp)
    .background(Face).edge()) {
    Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomStart) {
      Box(Modifier.fillMaxHeight().width(37.dp).background(Brush.verticalGradient(listOf(Color(0xff1084d0), Navy))),
      contentAlignment = Alignment.BottomCenter) {
      Row(Modifier.layout { measurable, c ->
        val p = measurable.measure(androidx.compose.ui.unit.Constraints(maxWidth = c.maxHeight, maxHeight = c.maxWidth))
        layout(p.height, p.width) { p.place((p.height - p.width) / 2, (p.width - p.height) / 2) }
      }.graphicsLayer { rotationZ = -90f }.padding(start = 10.dp)) {
        Label("Fenox", color = Paper, bold = true, size = 25f)
        Label(" 98", color = Paper, size = 25f)
      }
    }
    }
    Column(Modifier.padding(start = 37.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
      @Composable fun Link(id: Int, icon: Int, key: NavKey) {
        Choice(stringResource(id), icon) { win.play(); win.open(key) }
      }
      Link(R.string.w98_desktop, R.drawable.w98_desktop, Home)
      Link(R.string.cat_internal_storage, R.drawable.w98_hard_disk_drive, Browser())
      Link(R.string.cat_downloads, R.drawable.w98_folder, Browser(Environment.getExternalStorageDirectory().resolve(Environment.DIRECTORY_DOWNLOADS).path))
      Link(R.string.cat_new_files, R.drawable.w98_find_file, NewFiles)
      if (favorites.isNotEmpty()) {
        Rule()
        for (path in favorites) Choice(File(path).name, R.drawable.w98_favorites_folder) { win.play(); win.open(Browser(path)) }
      }
      Rule()
      Link(R.string.cat_storage_analysis, R.drawable.w98_my_computer, Analysis)
      Link(R.string.cat_recycle_bin, R.drawable.w98_recycle_bin, RecycleBin)
      Link(R.string.settings, R.drawable.w98_start_settings, Settings)
      Rule()
      Choice(stringResource(R.string.w98_exit), R.drawable.w98_shutdown) {
        win.menu = false
        (context as? Activity)?.finish()
      }
    }
  }
}
