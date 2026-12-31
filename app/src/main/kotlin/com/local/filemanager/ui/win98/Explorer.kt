package com.local.filemanager.ui.win98

import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.*
import com.local.filemanager.ui.browser.*
import com.local.filemanager.ui.icons.FileKind
import com.local.filemanager.ui.icons.fileKindFor
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
internal fun Explorer(
  state: BrowserUiState,
  snackbarHostState: SnackbarHostState,
  onOpenPath: (String) -> Unit,
  onNavigateHome: () -> Unit,
  onRefresh: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
  clipboard: FileClipboardState,
  onOpenFile: (FileEntry) -> Unit,
  onSelectEntry: (String) -> Unit,
  onToggleEntry: (String) -> Unit,
  onClearSelection: () -> Unit,
  onCopySelected: () -> Unit,
  onCutSelected: () -> Unit,
  onPasteHere: () -> Unit,
  onClearClipboard: () -> Unit,
  onStartRename: (FileEntry) -> Unit,
  onShareSelected: () -> Unit,
  onOpenSelectedWith: () -> Unit,
  onRenameInputChange: (String) -> Unit,
  onConfirmRename: () -> Unit,
  onDismissRename: () -> Unit,
  isCurrentBookmarked: Boolean,
  onStartDelete: () -> Unit,
  onConfirmDelete: (Boolean) -> Unit,
  onDismissDelete: () -> Unit,
  onToggleBookmark: () -> Unit,
  onCompressSelected: () -> Unit,
  onShowProperties: () -> Unit,
  onDismissProperties: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAnalysis: () -> Unit,
  onStartCreate: (Boolean) -> Unit,
  onCreateInputChange: (String) -> Unit,
  onConfirmCreate: () -> Unit,
  onDismissCreate: () -> Unit,
  modifier: Modifier,
) {
  val win = LocalWindows.current ?: return
  var search by rememberSaveable { mutableStateOf(false) }
  var full by rememberSaveable { mutableStateOf(false) }
  var address by remember { mutableStateOf(false) }
  var pending by remember { mutableStateOf<String?>(null) }
  val count = state.entries.size
  val selected = state.selectedPaths.size
  val selection = selected > 0
  val single = if (selected == 1) state.selectedEntries.singleOrNull() else null
  LaunchedEffect(single, pending) {
    if (pending != null && pending == single?.path) {
      pending = null
      onOpenSelectedWith()
    }
  }
  val ready = !state.busy && state.hasAccess
  val root = Environment.getExternalStorageDirectory().path
  val drive = stringResource(R.string.internal_storage)
  val title = if (state.isRoot) drive else state.folderName
  val trail = state.segments.joinToString("\\") { it.name }
  val path = "C:\\" + trail
  val saved by win.store.bookmarks.collectAsStateWithLifecycle()
  val grid = rememberLazyGridState()
  val focus = remember { FocusRequester() }
  val sort = state.sort
  fun dismiss() {
    search = false
    onQueryChange("")
  }
  fun back() {
    when {
      selection -> onClearSelection()
      search -> dismiss()
      else -> win.back()
    }
  }
  fun up() {
    if (state.isRoot) onNavigateHome()
    else onOpenPath(state.segments.dropLast(1).lastOrNull()?.path ?: root)
  }
  fun newItem(directory: Boolean) { if (ready) onStartCreate(directory) }
  BackHandler(selection || search) { back() }
  LaunchedEffect(search, full) { if (search) focus.requestFocus() }
  LaunchedEffect(state.query, sort) { if (grid.firstVisibleItemIndex != 0) grid.scrollToItem(0) }

  Window(if (state.isRoot) R.drawable.w98_hard_disk_drive else R.drawable.w98_folder_open,
    if (selection) stringResource(R.string.selected_count, selected) else title, onNavigateHome, modifier,
    zoom = { full = !full }, restored = full, snack = snackbarHostState) {
    if (!full) {
      Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        Menu(stringResource(R.string.w98_file)) { close ->
          if (selection) {
            Choice(stringResource(R.string.action_open_with), R.drawable.w98_programs, enabled = single?.isDirectory == false && ready) { close(); onOpenSelectedWith() }
            Choice(stringResource(R.string.action_share), R.drawable.w98_network, enabled = ready) { close(); onShareSelected() }
            Choice(stringResource(R.string.action_compress), R.drawable.w98_folder, enabled = ready) { close(); onCompressSelected() }
            Rule()
            Choice(stringResource(R.string.action_rename), enabled = single != null && ready) { close(); single?.let(onStartRename) }
            Choice(stringResource(R.string.action_delete), R.drawable.w98_recycle_bin, enabled = ready) { close(); onStartDelete() }
            Choice(stringResource(R.string.action_properties), R.drawable.w98_info, enabled = ready) { close(); onShowProperties() }
          } else {
            Choice(stringResource(R.string.action_new_folder), R.drawable.w98_folder, enabled = ready) { close(); newItem(true) }
            Choice(stringResource(R.string.action_new_file), R.drawable.w98_document, enabled = ready) { close(); newItem(false) }
            Choice(stringResource(R.string.action_analyze), R.drawable.w98_hard_disk_drive, state.analyzeMode, ready) { close(); onOpenAnalysis() }
          }
          Rule()
          Choice(stringResource(R.string.settings), R.drawable.w98_settings) { close(); onOpenSettings() }
          Choice(stringResource(R.string.properties_close)) { close(); onNavigateHome() }
        }
        Menu(stringResource(R.string.w98_edit)) { close ->
          Choice(stringResource(R.string.action_cut), enabled = ready && selection) { close(); onCutSelected() }
          Choice(stringResource(R.string.action_copy), enabled = ready && selection) { close(); onCopySelected() }
          Choice(stringResource(R.string.action_paste_here), enabled = ready && clipboard.isActive) { close(); onPasteHere() }
          if (clipboard.isActive) Choice(stringResource(R.string.action_clear_clipboard), enabled = ready) { close(); onClearClipboard() }
          if (selection) Choice(stringResource(R.string.rename_cancel), enabled = ready) { close(); onClearSelection() }
          Rule()
          Choice(stringResource(R.string.search), R.drawable.w98_find_file) { close(); search = true }
        }
        Menu(stringResource(R.string.w98_view)) { close ->
          Choice(stringResource(R.string.w98_icons), checked = !win.details) { close(); win.details = false }
          Choice(stringResource(R.string.w98_details), checked = win.details) { close(); win.details = true }
          Rule()
          SortOption.entries.filter { it != SortOption.CountMost && it != SortOption.CountLeast }.forEach { option ->
            Choice(stringResource(sortLabelRes(option)), checked = sort == option) { close(); onSortChange(option) }
          }
          Rule()
          Choice(stringResource(R.string.refresh)) { close(); onRefresh() }
        }
        Menu(stringResource(R.string.w98_favorites)) { close ->
          Choice(stringResource(if (isCurrentBookmarked) R.string.action_remove_bookmark else R.string.action_add_bookmark),
            R.drawable.w98_favorites, enabled = ready) { close(); onToggleBookmark() }
          if (saved.isNotEmpty()) Rule()
          for (folder in saved) Choice(File(folder).name, R.drawable.w98_folder) { close(); onOpenPath(folder) }
        }
      }
      Rule()
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
      Spacer(Modifier.padding(3.dp).size(3.dp, 29.dp).edge(flat = true))
      Tool(R.string.w98_back, 0, !selection) { back() }
      if (selection) {
        Tool(R.string.action_cut, 21, false, ready, onCutSelected)
        Tool(R.string.action_copy, 22, false, ready, onCopySelected)
        Tool(R.string.action_delete, 26, false, ready, onStartDelete)
        Tool(R.string.action_rename, 9, false, ready && single != null) { single?.let(onStartRename) }
        Tool(R.string.action_properties, 31, false, ready, onShowProperties)
        if (full) Tool(R.string.action_more, 20, false) { full = false }
      } else {
        Tool(R.string.w98_up, 18, false) { up() }
        Tool(R.string.w98_desktop, 4, false, click = onNavigateHome)
        RuleVertical()
        Tool(R.string.search, 33, false) { if (search) dismiss() else search = true }
        if (clipboard.isActive) Tool(R.string.action_paste_here, 23, false, ready, onPasteHere)
        Tool(R.string.refresh, 3, false, click = onRefresh)
        Tool(R.string.w98_view, if (win.details) 36 else 39, false) { win.details = !win.details }
      }
    }
    if (search) {
      Row(Modifier.padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Field(state.query, onQueryChange, stringResource(R.string.search_hint), Modifier.weight(1f).focusRequester(focus))
        Tool(R.string.clear_search, 26, false) { dismiss() }
      }
    } else if (!full) {
      Rule()
      Box {
        Row(Modifier.heightIn(min = 46.dp).fillMaxWidth().clickable { win.play(); address = true }.padding(4.dp),
          verticalAlignment = Alignment.CenterVertically) {
          Label(stringResource(R.string.w98_address), Modifier.padding(end = 7.dp), size = 14f)
          Row(Modifier.weight(1f).edge(true).background(Paper).heightIn(min = 30.dp).padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Pixel(if (state.isRoot) R.drawable.w98_hard_disk_drive else R.drawable.w98_folder_open, 20)
            Label(path, Modifier.weight(1f).padding(horizontal = 5.dp).horizontalScroll(rememberScrollState(Int.MAX_VALUE)))
            Box(Modifier.background(Face).edge().size(26.dp), contentAlignment = Alignment.Center) {
              Canvas(Modifier.size(11.dp, 6.dp)) {
                drawPath(Path().apply { lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }, Ink)
              }
            }
          }
        }
        if (address) Popup(onDismissRequest = { address = false }, properties = PopupProperties(focusable = true)) {
          Column(Modifier.widthIn(max = 295.dp).width(IntrinsicSize.Max).background(Paper).edge(true)
            .heightIn(max = 354.dp).verticalScroll(rememberScrollState())) {
            Choice(stringResource(R.string.w98_desktop), R.drawable.w98_desktop) { address = false; win.play(); onNavigateHome() }
            Choice(drive, R.drawable.w98_hard_disk_drive) { address = false; win.play(); if (!state.isRoot) onOpenPath(root) }
            for (part in state.segments) Choice(part.name, R.drawable.w98_folder_open) {
              address = false; win.play(); if (part.path != state.path) onOpenPath(part.path)
            }
          }
        }
      }
    }
    if (state.busy || state.analyzing) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Navy, trackColor = Face)
    Column(Modifier.weight(1f).fillMaxWidth().edge(true).background(Paper)) {
      if (win.details) Row(Modifier.background(Face)) {
        Header(R.string.w98_name, Modifier.weight(1f), sort, SortOption.NameAsc, SortOption.NameDesc, onSortChange)
        Header(R.string.properties_size, Modifier.width(90.dp), sort, SortOption.SizeLargest, SortOption.SizeSmallest, onSortChange)
        Header(R.string.properties_modified, Modifier.width(96.dp), sort, SortOption.DateNewest, SortOption.DateOldest, onSortChange)
      }
      if (!state.hasAccess || state.error != null || state.entries.isEmpty()) {
        val message = when {
          !state.hasAccess -> stringResource(R.string.permission_denied)
          state.error != null -> stringResource(R.string.error_listing, state.error)
          state.loading -> stringResource(R.string.loading)
          state.query.isNotBlank() -> stringResource(R.string.no_search_results, state.query)
          else -> stringResource(R.string.empty_folder)
        }
        Label(message, Modifier.padding(12.dp), lines = 6)
      } else LazyVerticalGrid(if (win.details) GridCells.Fixed(1) else GridCells.Adaptive(97.dp), state = grid) {
        items(state.entries, key = { it.path }) { file ->
          val toggle = { if (selection) onToggleEntry(file.path) else onSelectEntry(file.path) }
          val size = when {
            !file.isDirectory -> formatSize(file.sizeBytes)
            state.analyzeMode && file.path in state.analyzedSizes -> formatSize(state.analyzedSizes.getValue(file.path))
            else -> pluralStringResource(R.plurals.items_count, file.itemCount, file.itemCount)
          }
          Entry(file, size, file.path in state.selectedPaths, win.details, ready, toggle) {
            win.play()
            when {
              selection -> toggle()
              file.isDirectory -> onOpenPath(file.path)
              fileKindFor(file.name) in listOf(FileKind.Audio, FileKind.Video) -> onOpenFile(file)
              else -> { pending = file.path; onSelectEntry(file.path) }
            }
          }
        }
      }
    }
    if (clipboard.isActive && !selection) {
      Row(Modifier.fillMaxWidth()) {
        Button98(onPasteHere, Modifier.weight(1f), enabled = ready) {
          Pixel(R.drawable.w98_browse, 20, 23)
          Label(stringResource(R.string.action_paste_here), Modifier.padding(start = 8.dp))
        }
        Button98(onClearClipboard, Modifier.width(48.dp), stringResource(R.string.action_clear_clipboard), enabled = ready) {
          Pixel(R.drawable.w98_browse, 20, 26)
        }
      }
    }
    Status(if (selection) stringResource(R.string.selected_count, selected)
      else pluralStringResource(R.plurals.items_count, count, count),
      stringResource(R.string.w98_free, formatSize(state.storage.freeBytes)))
  }
  val rename = state.renameDialog
  val create = state.createDialog
  if (rename != null || create != null) {
    val naming = rename != null
    val folder = rename?.isDirectory ?: (create?.isDirectory == true)
    val input = rename?.input ?: create?.input.orEmpty()
    val error = rename?.error ?: create?.error
    val close = if (naming) onDismissRename else onDismissCreate
    val submit = if (naming) onConfirmRename else onConfirmCreate
    val titleId = if (naming) R.string.rename_title else if (folder) R.string.create_folder_title else R.string.create_file_title
    val request = remember { FocusRequester() }
    Prompt(if (folder) R.drawable.w98_folder else R.drawable.w98_document, stringResource(titleId), close) {
      val hint = stringResource(if (naming) R.string.rename_label else R.string.create_label)
      Label(hint)
      Field(input, if (naming) onRenameInputChange else onCreateInputChange, hint,
        Modifier.fillMaxWidth().focusRequester(request), ready)
      LaunchedEffect(Unit) { request.requestFocus() }
      if (error != null) Label(when (error) {
        RenameError.InvalidName -> stringResource(R.string.rename_error_invalid)
        RenameError.AlreadyExists -> stringResource(R.string.rename_error_exists, input.trim())
        RenameError.Failed -> stringResource(if (naming) R.string.rename_error_failed else R.string.create_error_failed)
      }, color = Color(0xff800000), lines = 4)
      Actions(ready, close, submit)
    }
  }
  state.deleteDialog?.let { dialog ->
    var forever by remember(dialog) { mutableStateOf(false) }
    Prompt(R.drawable.w98_recycle_bin, stringResource(R.string.delete_title), onDismissDelete) {
      LaunchedEffect(Unit) { win.play(R.raw.w98_ding) }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Pixel(R.drawable.w98_warning, 36)
        Label(dialog.singleName?.let { stringResource(R.string.delete_message_single, it) }
          ?: stringResource(R.string.delete_message_multiple, dialog.paths.size), lines = 6)
      }
      Label(stringResource(R.string.delete_summary, dialog.folderCount, dialog.fileCount, formatSize(dialog.totalSizeBytes)), lines = 4)
      Check(stringResource(R.string.delete_permanently), forever, { if (ready) forever = it })
      Actions(ready, onDismissDelete) {
        if (!forever) win.play(R.raw.w98_recycle)
        onConfirmDelete(forever)
      }
    }
  }
  state.propertiesDialog?.let { dialog ->
    Prompt(R.drawable.w98_info, stringResource(R.string.action_properties), onDismissProperties) {
      if (dialog.loading) Label(stringResource(R.string.loading))
      for (item in dialog.entries) {
        Label(item.name, bold = true, lines = 3)
        Label(item.path, lines = 5)
        Rule()
        Label(stringResource(R.string.properties_type) + "   " +
          stringResource(if (item.isDirectory) R.string.properties_type_folder else R.string.properties_type_file))
        Label(stringResource(R.string.properties_size) + "   " + formatSize(item.sizeBytes))
        if (item.isDirectory) Label(stringResource(R.string.properties_contains_value, item.fileCount, item.folderCount))
        Label(DateFormat.getDateTimeInstance().format(Date(item.lastModified)), lines = 2)
      }
      Press(stringResource(R.string.rename_confirm), onDismissProperties, Modifier.align(Alignment.End))
    }
  }
}

@Composable
internal fun Actions(ready: Boolean, close: () -> Unit, submit: () -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
    Press(stringResource(R.string.rename_confirm), submit, enabled = ready)
    Press(stringResource(R.string.rename_cancel), close, enabled = ready)
  }
}

@Composable
internal fun Tool(id: Int, index: Int, text: Boolean = false, enabled: Boolean = true, click: () -> Unit) {
  val name = stringResource(id)
  Button98(click, if (text) Modifier.widthIn(max = 106.dp).width(IntrinsicSize.Max) else Modifier.width(46.dp),
    if (text) null else name, enabled = enabled, flat = true) {
    Pixel(R.drawable.w98_browse, 25, index)
    if (text) Label(name, Modifier.padding(start = 4.dp, end = 7.dp), size = 14f)
  }
}

@Composable
private fun RuleVertical() {
  Spacer(Modifier.size(2.dp, 28.dp).background(Brush.horizontalGradient(listOf(Shade, Paper))))
}

@Composable
private fun Header(id: Int, modifier: Modifier, sort: SortOption, first: SortOption, second: SortOption, change: (SortOption) -> Unit) {
  Button98({ change(if (sort == first) second else first) }, modifier) {
    Label(stringResource(id), Modifier.weight(1f).padding(start = 5.dp), size = 14f)
    if (sort == first || sort == second) {
      Canvas(Modifier.padding(end = 6.dp).size(10.dp, 6.dp)) {
        val asc = sort == SortOption.NameAsc || sort == SortOption.SizeSmallest || sort == SortOption.DateOldest
        val y = if (asc) size.height else 0f
        drawPath(Path().apply { moveTo(0f, y); lineTo(size.width, y); lineTo(size.width / 2, size.height - y); close() }, Color.DarkGray)
      }
    }
  }
}

internal fun image(name: String, directory: Boolean = false): Int = if (directory) R.drawable.w98_folder else when (fileKindFor(name)) {
  FileKind.Audio -> R.drawable.w98_media_player
  FileKind.Video -> R.drawable.w98_video
  FileKind.Image -> when (name.substringAfterLast('.').lowercase()) {
    "jpg", "jpeg" -> R.drawable.w98_image_jpeg
    "png" -> R.drawable.w98_image_png
    "bmp" -> R.drawable.w98_paint_file
    else -> R.drawable.w98_image_other
  }
  FileKind.Apk -> R.drawable.w98_programs
  FileKind.Text -> R.drawable.w98_notepad_file
  FileKind.Document -> if (name.substringAfterLast('.').lowercase() in listOf("html", "htm")) R.drawable.w98_html else R.drawable.w98_doc
  FileKind.Presentation, FileKind.Spreadsheet -> R.drawable.w98_doc
  FileKind.Archive -> R.drawable.w98_programs_folder
  else -> when (name.substringAfterLast('.').lowercase()) {
    "chm" -> R.drawable.w98_chm
    else -> R.drawable.w98_document
  }
}

@Composable
private fun Entry(
  file: FileEntry, size: String, picked: Boolean, details: Boolean, enabled: Boolean, hold: () -> Unit, click: () -> Unit,
) {
  val source = remember { MutableInteractionSource() }
  val down by source.collectIsPressedAsState()
  val focus by source.collectIsFocusedAsState()
  val lit = picked || down || focus
  val color = if (lit) Paper else Ink
  val surface = if (lit) Navy else Color.Transparent
  val icon = image(file.name, file.isDirectory)
  val modifier = Modifier.fillMaxWidth().semantics { selected = picked }
    .combinedClickable(source, null, enabled = enabled, onLongClick = hold, onClick = click)
  if (details) {
    val date = remember(file.lastModified) { DateFormat.getDateInstance(DateFormat.SHORT).format(Date(file.lastModified)) }
    Row(modifier.heightIn(min = 49.dp).background(surface), verticalAlignment = Alignment.CenterVertically) {
      Spacer(Modifier.width(6.dp))
      Pixel(icon, 25)
      Label(file.name, Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 4.dp), color, lines = 2)
      Label(size, Modifier.width(90.dp).padding(horizontal = 4.dp), color, lines = 2, size = 13.75f)
      Label(date, Modifier.width(96.dp).padding(horizontal = 4.dp), color, size = 13.75f)
    }
  } else Column(modifier.padding(5.dp, 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Pixel(icon, 42)
    Label(file.name, Modifier.padding(top = 5.dp).background(surface).padding(2.dp), color, lines = 3, center = true)
  }
}
