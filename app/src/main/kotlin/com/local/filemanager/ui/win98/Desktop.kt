package com.local.filemanager.ui.win98

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.*
import com.local.filemanager.ui.home.HomeCategory
import com.local.filemanager.ui.home.labelRes
import com.local.filemanager.ui.settings.labelRes
import java.io.File

@Composable
internal fun Desktop(
  stats: HomeStats, access: Boolean, snack: SnackbarHostState, open: (HomeCategory) -> Unit,
  grant: () -> Unit, refresh: () -> Unit, settings: () -> Unit, bookmarks: List<String>,
  visit: (String) -> Unit, remove: (String) -> Unit,
) {
  val win = LocalWindows.current ?: return
  var bookmark by remember { mutableStateOf<String?>(null) }
  val icons = listOf(
    HomeCategory.InternalStorage to R.drawable.w98_my_computer,
    HomeCategory.Downloads to R.drawable.w98_folder,
    HomeCategory.Documents to R.drawable.w98_my_documents,
    HomeCategory.Images to R.drawable.w98_paint,
    HomeCategory.Audio to R.drawable.w98_media_player,
    HomeCategory.Video to R.drawable.w98_video,
    HomeCategory.NewFiles to R.drawable.w98_find_file,
    HomeCategory.Cloud to R.drawable.w98_network,
    HomeCategory.RecycleBin to if (stats.recycleBin.count > 0) R.drawable.w98_recycle_bin_full else R.drawable.w98_recycle_bin,
    HomeCategory.StorageAnalysis to R.drawable.w98_hard_disk_drive,
  )
  Box(Modifier.fillMaxSize().background(Teal)) {
    LazyVerticalGrid(columns = GridCells.Adaptive(104.dp), contentPadding = PaddingValues(8.dp, 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)) {
      if (!access) item(span = { GridItemSpan(maxLineSpan) }) {
        Column(Modifier.fillMaxWidth().background(Face).edge().padding(10.dp)) {
          Label(stringResource(R.string.permission_title), bold = true, lines = 2)
          Label(stringResource(R.string.permission_body), lines = 6)
          Press(stringResource(R.string.permission_grant), grant)
        }
      }
      items(icons) { (category, icon) ->
        val title = stringResource(if (category == HomeCategory.InternalStorage) R.string.w98_computer else labelRes(category))
        Shortcut(title, icon) { open(category) }
      }
      item { Shortcut(stringResource(R.string.w98_panel), R.drawable.w98_settings, click = settings) }
      item { Shortcut(stringResource(R.string.refresh), R.drawable.w98_browse, sprite = 3, click = refresh) }
      items(bookmarks) { path ->
        Shortcut(File(path).name, R.drawable.w98_favorites_folder, { bookmark = path }) { visit(path) }
      }
    }
    Feedback(snack)
  }
  bookmark?.let { path ->
    Prompt(R.drawable.w98_favorites, File(path).name, { bookmark = null }) {
      Label(path, lines = 5)
      Press(stringResource(R.string.action_remove_bookmark), { remove(path); bookmark = null })
    }
  }
}

@Composable
private fun Shortcut(title: String, icon: Int, hold: (() -> Unit)? = null, sprite: Int = -1, click: () -> Unit) {
  val win = LocalWindows.current
  val source = remember { MutableInteractionSource() }
  val down by source.collectIsPressedAsState()
  val focus by source.collectIsFocusedAsState()
  Column(Modifier.fillMaxWidth().combinedClickable(source, null, role = Role.Button, onLongClick = hold,
    onClick = { win?.play(); click() }).padding(3.dp, 6.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Pixel(icon, 48, sprite)
    Label(title, Modifier.background(if (down || focus) Navy else Color.Transparent).padding(4.dp, 1.dp),
      color = Paper, center = true, lines = 3, size = 15f)
  }
}

@Composable
internal fun ControlPanel(
  version: String, language: AppLanguage, select: (ThemeMode) -> Unit, customize: () -> Unit,
  languages: () -> Unit, close: () -> Unit,
) {
  val win = LocalWindows.current ?: return
  val sounds by win.store.sounds.collectAsStateWithLifecycle()
  var tab by rememberSaveable { mutableIntStateOf(0) }
  Window(R.drawable.w98_settings, stringResource(R.string.w98_panel), close) {
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp)) {
      Row(Modifier.horizontalScroll(rememberScrollState())) {
        for ((i, title) in listOf(R.string.settings_appearance, R.string.w98_sound, R.string.settings_about).withIndex()) {
          Button98({ tab = i }, Modifier.width(IntrinsicSize.Max), active = tab == i) {
            Label(stringResource(title), Modifier.padding(horizontal = 8.dp))
          }
        }
      }
      Column(Modifier.fillMaxWidth().edge(flat = true).padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (tab) {
          0 -> {
            Box(Modifier.fillMaxWidth().height(136.dp).edge(true).background(Teal)) {
              Column(Modifier.align(Alignment.TopStart).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Pixel(R.drawable.w98_my_computer, 30)
                Label("Fenox", color = Paper, size = 12f)
              }
              Column(Modifier.align(Alignment.Center).width(138.dp).background(Face).edge().padding(2.dp)) {
                Label("Windows 98", Modifier.fillMaxWidth().background(Navy).padding(3.dp), Paper, bold = true, size = 12f)
                Row(Modifier.fillMaxWidth().height(45.dp).edge(true).background(Paper),
                  verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                  Pixel(R.drawable.w98_folder)
                  Pixel(R.drawable.w98_notepad)
                  Pixel(R.drawable.w98_paint)
                }
              }
              Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(10.dp).background(Face).edge(flat = true))
            }
            Label(stringResource(R.string.settings_appearance), bold = true)
            Column(Modifier.fillMaxWidth().edge(true).background(Paper)) {
              for ((mode, title) in listOf(ThemeMode.Win98 to R.string.w98_theme,
                ThemeMode.Light to R.string.settings_theme_light, ThemeMode.Dark to R.string.settings_theme_dark)) {
                val on = mode == ThemeMode.Win98
                Row(Modifier.fillMaxWidth().background(if (on) Navy else Paper)
                  .selectable(on, role = Role.RadioButton) { win.play(); select(mode) }
                  .heightIn(min = 45.dp).padding(horizontal = 9.dp),
                  verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                  Pixel(if (on) R.drawable.w98_my_computer else R.drawable.w98_themes, 23)
                  Label(stringResource(title), color = if (on) Paper else Ink)
                }
              }
            }
            Check(stringResource(R.string.w98_sound), sounds, win::sounds, Modifier.fillMaxWidth())
            Rule()
            Choice(stringResource(R.string.settings_customization), R.drawable.w98_themes) { win.play(); customize() }
            Choice(stringResource(R.string.settings_language) + "  (" + stringResource(language.labelRes()) + ")",
              R.drawable.w98_zone_internet) { win.play(); languages() }
          }
          1 -> {
            Pixel(R.drawable.w98_speaker, 48)
            Check(stringResource(R.string.w98_sound), sounds, win::sounds)
            Press(stringResource(R.string.w98_sound_test), { win.play(R.raw.w98_chimes) }, enabled = sounds)
          }
          else -> {
            Pixel(R.drawable.w98_my_computer, 48)
            Label("Fenox", bold = true, size = 21f)
            Label(stringResource(R.string.settings_version, version))
            Label(stringResource(R.string.settings_made_by))
            Label(stringResource(R.string.settings_privacy), lines = 4)
          }
        }
      }
    }
    Row(Modifier.fillMaxWidth().padding(9.dp, 0.dp), horizontalArrangement = Arrangement.End) {
      Press(stringResource(R.string.rename_confirm), close)
    }
  }
}
