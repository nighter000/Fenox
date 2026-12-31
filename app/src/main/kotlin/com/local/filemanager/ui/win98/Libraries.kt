package com.local.filemanager.ui.win98

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.local.filemanager.R
import com.local.filemanager.data.*
import com.local.filemanager.ui.browser.SortOption
import com.local.filemanager.ui.browser.sortLabelRes
import com.local.filemanager.ui.media.MediaThumbnail
import com.local.filemanager.ui.media.MediaUiState
import com.local.filemanager.ui.newfiles.NewFilesUiState
import com.local.filemanager.ui.recyclebin.RecycleBinUiState
import java.text.DateFormat
import java.util.Date

@Composable
private fun total(count: Int) = pluralStringResource(R.plurals.items_count, count, count)

@Composable
private fun Action(text: Int, click: () -> Unit, enabled: Boolean = true) {
  Button98(click, Modifier.width(IntrinsicSize.Max), flat = true, enabled = enabled) {
    Label(stringResource(text), Modifier.padding(horizontal = 8.dp))
  }
}

@Composable
internal fun Gallery(
  state: MediaUiState, snack: SnackbarHostState, back: () -> Unit, home: () -> Unit, open: (String) -> Unit,
  up: () -> Unit, refresh: () -> Unit, query: (String) -> Unit, sort: (SortOption) -> Unit, play: (MediaItem) -> Unit,
  columns: Int, resize: (Int) -> Unit, mode: MediaViewMode, view: (MediaViewMode) -> Unit,
) {
  val win = LocalWindows.current ?: return
  var search by rememberSaveable { mutableStateOf(false) }
  val bucket = state.selectedBucket
  val grid = mode == MediaViewMode.Grid
  val (icon, name, empty) = when (state.kind) {
    MediaKind.Image -> Triple(R.drawable.w98_paint, R.string.cat_images, R.string.media_no_images)
    MediaKind.Video -> Triple(R.drawable.w98_video, R.string.cat_video, R.string.media_no_videos)
    MediaKind.Audio -> Triple(R.drawable.w98_media_player, R.string.cat_audio, R.string.media_no_audio)
  }
  val count = if (bucket == null) state.buckets.size else state.items.size
  fun dismiss() { search = false; query("") }
  fun previous() {
    if (search) dismiss() else if (bucket != null) up() else back()
  }
  BackHandler(search) { dismiss() }
  Window(icon, bucket?.name ?: stringResource(name), back, snack = snack) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
      Tool(R.string.w98_back, 0, true, click = ::previous)
      Tool(R.string.w98_desktop, 4, click = home)
      Tool(R.string.search, 33) { if (search) dismiss() else search = true }
      Tool(R.string.refresh, 3, click = refresh)
      Menu(stringResource(R.string.w98_view)) { close ->
        Choice(stringResource(R.string.w98_icons), checked = grid) { close(); view(MediaViewMode.Grid) }
        Choice(stringResource(R.string.w98_details), checked = !grid) { close(); view(MediaViewMode.List) }
        if (state.kind != MediaKind.Image && grid) {
          Rule()
          for (n in SettingsStore.MIN_GRID_COLUMNS..SettingsStore.MAX_GRID_COLUMNS) {
            Choice(stringResource(R.string.media_grid_columns, n), checked = n == columns) { close(); resize(n) }
          }
        }
      }
      Menu(stringResource(R.string.sort)) { close ->
        for (option in SortOption.entries) {
          if (bucket != null && (option == SortOption.CountMost || option == SortOption.CountLeast)) continue
          Choice(stringResource(sortLabelRes(option)), checked = state.sort == option) { close(); sort(option) }
        }
      }
    }
    if (search) Field(state.query, query, stringResource(R.string.media_search_hint), Modifier.fillMaxWidth())
    Box(Modifier.weight(1f).fillMaxWidth().edge(true).background(Paper)) {
      if (count == 0) {
        Label(when {
          !state.hasAccess -> stringResource(R.string.permission_denied)
          state.loading -> stringResource(R.string.loading)
          state.query.isNotEmpty() -> stringResource(R.string.no_search_results, state.query)
          bucket != null -> stringResource(R.string.media_empty_bucket)
          else -> stringResource(empty)
        }, Modifier.padding(12.dp), lines = 5)
      } else key(bucket?.id, mode, state.query) {
        LazyVerticalGrid(GridCells.Fixed(if (grid) columns else 1), contentPadding = PaddingValues(4.dp)) {
          items(count) { i ->
            val group = if (bucket == null) state.buckets[i] else null
            val item = group?.cover ?: state.items[i]
            val text = group?.let { stringResource(R.string.media_bucket_title, it.name, it.count) } ?: item.name
            val cell = Modifier.fillMaxWidth().clickable {
              win.play()
              if (group != null) open(group.id) else play(item)
            }.padding(5.dp)
            if (grid) Column(cell) {
              Box(Modifier.aspectRatio(1f).background(Face).edge()) {
                MediaThumbnail(item, state.kind, item.bucketId, 320, Modifier.fillMaxSize())
                if (group != null) Box(Modifier.align(Alignment.BottomStart).padding(2.dp)) { Pixel(R.drawable.w98_folder, 23) }
                else if (item.durationMs > 0) Label(formatDuration(item.durationMs),
                  Modifier.align(Alignment.BottomEnd).background(Navy).padding(2.dp), Paper, size = 13f)
              }
              Label(text, Modifier.fillMaxWidth().padding(top = 4.dp), lines = 2, center = true, size = 14f)
            } else Row(cell.heightIn(min = 46.dp), verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(9.dp)) {
              if (group != null) Pixel(R.drawable.w98_folder, 32)
              else if (state.kind == MediaKind.Audio && item.albumArtUri == null) Pixel(icon, 32)
              else MediaThumbnail(item, state.kind, item.bucketId, 160, Modifier.size(44.dp).edge(true))
              Label(text, Modifier.weight(1f), lines = 2)
              Label(when {
                group != null -> formatSize(group.sizeBytes)
                item.durationMs > 0 -> formatDuration(item.durationMs)
                else -> formatSize(item.sizeBytes)
              }, size = 14f)
            }
          }
        }
      }
    }
    Status(total(count), stringResource(name))
  }
}

@Composable
internal fun Recent(
  state: NewFilesUiState, snack: SnackbarHostState, back: () -> Unit, refresh: () -> Unit, clear: () -> Unit, open: (RecentFileEntry) -> Unit,
) {
  val win = LocalWindows.current ?: return
  Window(R.drawable.w98_find_file, stringResource(R.string.new_files_title), back, snack = snack) {
    Row(Modifier.horizontalScroll(rememberScrollState())) {
      Tool(R.string.w98_back, 0, true, click = back)
      Tool(R.string.refresh, 3, true, click = refresh)
      Action(R.string.new_files_clear, clear, state.items.isNotEmpty())
    }
    val dates = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    LazyColumn(Modifier.fillMaxWidth().weight(1f).edge(true).background(Paper)) {
      if (state.items.isEmpty()) item {
        Label(stringResource(if (state.loading) R.string.loading else R.string.new_files_empty), Modifier.padding(10.dp))
      }
      items(state.items) { item ->
        Row(Modifier.fillMaxWidth().clickable { win.play(); open(item) }.padding(9.dp),
          verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Pixel(image(item.name), 32)
          Column(Modifier.weight(1f)) {
            Label(item.name, lines = 2)
            Label(dates.format(Date(item.dateModifiedMs)), color = Color.DarkGray, size = 14f)
          }
          Label(formatSize(item.sizeBytes), size = 14f)
        }
      }
    }
    Status(total(state.items.size))
  }
}

@Composable
internal fun Bin(
  state: RecycleBinUiState, snack: SnackbarHostState, back: () -> Unit, refresh: () -> Unit,
  restore: (TrashEntry) -> Unit, delete: (TrashEntry) -> Unit, empty: () -> Unit,
) {
  val win = LocalWindows.current ?: return
  var selected by remember { mutableStateOf<TrashEntry?>(null) }
  var all by remember { mutableStateOf(false) }
  val ready = !state.busy
  Window(if (state.items.isEmpty()) R.drawable.w98_recycle_bin else R.drawable.w98_recycle_bin_full,
    stringResource(R.string.cat_recycle_bin), back, snack = snack) {
    Row(Modifier.horizontalScroll(rememberScrollState())) {
      Tool(R.string.w98_back, 0, true, click = back)
      Tool(R.string.refresh, 3, true, click = refresh)
      Action(R.string.recycle_bin_empty_btn, { all = true }, ready && state.items.isNotEmpty())
    }
    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    LazyColumn(Modifier.fillMaxWidth().weight(1f).edge(true).background(Paper)) {
      if (state.items.isEmpty()) item {
        Label(stringResource(if (state.loading) R.string.loading else R.string.recycle_bin_empty_state), Modifier.padding(10.dp), lines = 3)
      }
      items(state.items, key = { it.id }) { item ->
        Column(Modifier.padding(9.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pixel(image(item.name, item.isDirectory), 32)
            Column(Modifier.weight(1f)) {
              Label(item.name, bold = true, lines = 2)
              Label(stringResource(R.string.recycle_bin_original_location, item.originalPath), lines = 3, size = 14f)
            }
          }
          Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Press(stringResource(R.string.recycle_bin_restore), { restore(item) }, enabled = ready)
            Press(stringResource(R.string.recycle_bin_delete_forever), { selected = item }, enabled = ready)
          }
          Rule()
        }
      }
    }
    Status(total(state.items.size), formatSize(state.items.sumOf { it.sizeBytes }))
  }
  val target = selected
  if (all || target != null) {
    fun cancel() { all = false; selected = null }
    Prompt(R.drawable.w98_warning, stringResource(if (all) R.string.recycle_bin_empty_confirm_title else R.string.recycle_bin_item_confirm_title), ::cancel) {
      LaunchedEffect(Unit) { win.play(R.raw.w98_ding) }
      Label(if (target != null) stringResource(R.string.recycle_bin_item_confirm_message, target.name)
        else stringResource(R.string.recycle_bin_empty_confirm_message, state.items.size), lines = 8)
      Actions(ready, ::cancel) {
        win.play(R.raw.w98_recycle)
        if (target == null) empty() else delete(target)
        cancel()
      }
    }
  }
}
