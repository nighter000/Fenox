package com.local.filemanager.ui.newfiles

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.DeleteIssue
import com.local.filemanager.data.DeleteResult
import com.local.filemanager.data.FileSharing
import com.local.filemanager.data.RecentFileEntry
import com.local.filemanager.data.ThumbnailLoader
import com.local.filemanager.data.formatSize
import com.local.filemanager.playback.AudioTrack
import com.local.filemanager.playback.audioTitleFromFileName
import com.local.filemanager.ui.common.DeleteDialog
import com.local.filemanager.ui.common.PropertiesDialog
import com.local.filemanager.ui.common.RenameDialog
import com.local.filemanager.ui.common.SelectionActionBar
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.ClockCrumbIcon
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.FileKind
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.HomeBreadcrumbIcon
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBreadcrumbBg
import com.local.filemanager.ui.theme.FmChipBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DateGroup(val label: String, val items: List<RecentFileEntry>)

@Composable
fun NewFilesScreen(
  viewModel: NewFilesViewModel,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  onPlayVideo: (String, String?) -> Unit,
  onPlayAudio: (List<AudioTrack>, Int) -> Unit,
  onOpenPhoto: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(
        message = newFilesEventMessage(context, event),
        duration = SnackbarDuration.Short,
      )
    }
  }

  fun showMessage(text: String) {
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message = text, duration = SnackbarDuration.Short)
    }
  }

  fun shareSelected() {
    val files = state.selectedItems.mapNotNull { it.path }.map(::File).filter { it.isFile }
    if (files.isEmpty()) {
      showMessage(context.getString(R.string.share_no_files))
      return
    }
    val intent = FileSharing.buildShareIntent(context, files)
    if (intent != null && runCatching { context.startActivity(intent) }.isSuccess) {
      viewModel.clearSelection()
    } else {
      showMessage(context.getString(R.string.share_failed))
    }
  }

  fun openSelectedWith() {
    val item = state.selectedItems.singleOrNull() ?: return
    val path = item.path ?: return
    val intent = FileSharing.buildOpenIntent(context, File(path))
    if (intent != null && runCatching { context.startActivity(intent) }.isSuccess) {
      viewModel.clearSelection()
    } else {
      showMessage(context.getString(R.string.open_with_failed))
    }
  }

  fun openEntry(entry: RecentFileEntry) {
    val kind = fileKindFor(entry.name)
    val playbackUri = entry.path?.let { File(it).takeIf(File::exists)?.let { f -> Uri.fromFile(f).toString() } }
      ?: entry.contentUri
    when (kind) {
      FileKind.Video -> onPlayVideo(playbackUri, entry.name)
      FileKind.Audio -> {
        val queue = state.items
          .filter { fileKindFor(it.name) == FileKind.Audio }
          .map { item ->
            val uri = item.path?.let { File(it).takeIf(File::exists)?.let { f -> Uri.fromFile(f).toString() } }
              ?: item.contentUri
            AudioTrack(uri = uri, title = audioTitleFromFileName(item.name))
          }
        val index = queue.indexOfFirst { it.uri == playbackUri }
        if (index >= 0) onPlayAudio(queue, index)
      }
      FileKind.Image -> {
        val file = entry.path?.let(::File)
        if (file != null && file.exists() && file.isFile) {
          onOpenPhoto(entry.path, entry.name)
        } else {
          val opened = openWithSystem(context, entry)
          if (!opened) {
            scope.launch {
              snackbarHostState.showSnackbar(context.getString(R.string.open_with_failed))
            }
          }
        }
      }
      FileKind.Apk -> {
        val file = entry.path?.let(::File)
        val opened = if (file != null && file.exists() && file.isFile) {
          FileSharing.install(context, file)
        } else {
          false
        }
        if (!opened) {
          scope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.install_failed))
          }
        }
      }
      else -> {
        val opened = openWithSystem(context, entry)
        if (!opened) {
          scope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.open_with_failed))
          }
        }
      }
    }
  }

  NewFilesContent(
    state = state,
    snackbarHostState = snackbarHostState,
    onBack = {
      if (state.selectedIds.isNotEmpty()) viewModel.clearSelection() else onBack()
    },
    onNavigateHome = onNavigateHome,
    onRefresh = { viewModel.refresh() },
    onClear = {
      if (state.items.isNotEmpty()) {
        viewModel.clearList()
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.new_files_cleared))
        }
      }
    },
    onOpenEntry = { entry ->
      if (state.selectedIds.isNotEmpty()) viewModel.toggleItem(entry.id) else openEntry(entry)
    },
    onSelectEntry = { viewModel.selectItem(it) },
    onToggleEntry = { viewModel.toggleItem(it) },
    onClearSelection = { viewModel.clearSelection() },
    onCopySelected = { viewModel.copySelected() },
    onCutSelected = { viewModel.cutSelected() },
    onClearClipboard = { viewModel.clearClipboard() },
    onStartRename = { viewModel.startRename(it) },
    onRenameInputChange = { viewModel.setRenameInput(it) },
    onConfirmRename = { viewModel.confirmRename() },
    onDismissRename = { viewModel.dismissRenameDialog() },
    onStartDelete = { viewModel.startDelete() },
    onConfirmDelete = { viewModel.confirmDelete(it) },
    onDismissDelete = { viewModel.dismissDeleteDialog() },
    onShareSelected = { shareSelected() },
    onOpenSelectedWith = { openSelectedWith() },
    onShowProperties = { viewModel.showProperties() },
    onDismissProperties = { viewModel.dismissPropertiesDialog() },
    modifier = modifier,
  )
}

private fun newFilesEventMessage(context: Context, event: NewFilesEvent): String = when (event) {
  is NewFilesEvent.ClipboardChanged -> context.resources.getQuantityString(
    if (event.cut) R.plurals.cut_to_clipboard else R.plurals.copied_to_clipboard,
    event.count,
    event.count,
  )
  NewFilesEvent.ClipboardCleared -> context.getString(R.string.clipboard_cleared)
  NewFilesEvent.Busy -> context.getString(R.string.clipboard_busy)
  is NewFilesEvent.Renamed -> context.getString(R.string.renamed_to, event.newName)
  is NewFilesEvent.Deleted -> newFilesDeleteMessage(context, event.result)
}

private fun newFilesDeleteMessage(context: Context, result: DeleteResult): String {
  if (result.failedCount > 0 && result.deletedCount == 0) {
    return when (result.failed.first().issue) {
      DeleteIssue.PermissionDenied -> context.getString(R.string.delete_error_permission)
      DeleteIssue.Failed -> context.getString(R.string.delete_error_failed)
    }
  }
  val parts = ArrayList<String>()
  if (result.deletedCount > 0) {
    parts += context.resources.getQuantityString(
      R.plurals.trashed_items,
      result.deletedCount,
      result.deletedCount,
    )
  }
  if (result.failedCount > 0) {
    parts += context.getString(R.string.delete_partial_failed, result.failedCount)
  }
  return if (parts.isEmpty()) context.getString(R.string.delete_error_failed) else parts.joinToString(", ")
}

private fun openWithSystem(context: Context, entry: RecentFileEntry): Boolean {
  val file = entry.path?.let(::File)
  if (file != null && file.exists() && file.isFile) {
    val intent = FileSharing.buildOpenIntent(context, file)
    if (intent != null) {
      return runCatching { context.startActivity(intent) }.isSuccess
    }
  }
  return runCatching {
    val uri = Uri.parse(entry.contentUri)
    val target = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, entry.mimeType ?: "*/*")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(target, context.getString(R.string.open_with_title)).apply {
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(chooser)
  }.isSuccess
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewFilesContent(
  state: NewFilesUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  onRefresh: () -> Unit,
  onClear: () -> Unit,
  onOpenEntry: (RecentFileEntry) -> Unit,
  onSelectEntry: (Long) -> Unit = {},
  onToggleEntry: (Long) -> Unit = {},
  onClearSelection: () -> Unit = {},
  onCopySelected: () -> Unit = {},
  onCutSelected: () -> Unit = {},
  onClearClipboard: () -> Unit = {},
  onStartRename: (RecentFileEntry) -> Unit = {},
  onRenameInputChange: (String) -> Unit = {},
  onConfirmRename: () -> Unit = {},
  onDismissRename: () -> Unit = {},
  onStartDelete: () -> Unit = {},
  onConfirmDelete: (Boolean) -> Unit = {},
  onDismissDelete: () -> Unit = {},
  onShareSelected: () -> Unit = {},
  onOpenSelectedWith: () -> Unit = {},
  onShowProperties: () -> Unit = {},
  onDismissProperties: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val selectionMode = state.selectedIds.isNotEmpty()
  val selectedItems = state.selectedItems

  BackHandler(enabled = selectionMode) { onClearSelection() }
  val locale = Locale.getDefault()
  val formatter = remember(locale) { SimpleDateFormat("MMM d, yyyy", locale) }
  val groups = remember(state.items, formatter) {
    val map = LinkedHashMap<String, MutableList<RecentFileEntry>>()
    for (item in state.items) {
      val label = if (item.dateModifiedMs > 0L) formatter.format(Date(item.dateModifiedMs)) else ""
      map.getOrPut(label) { ArrayList() }.add(item)
    }
    map.map { (label, list) -> DateGroup(label, list) }
  }

  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          if (selectionMode) {
            Text(
              text = stringResource(R.string.selected_count, state.selectedIds.size),
              fontSize = 20.sp,
              fontWeight = FontWeight.Medium,
            )
          } else {
            Text(
              text = stringResource(R.string.new_files_title),
              fontSize = 20.sp,
              fontWeight = FontWeight.Medium,
            )
          }
        },
        navigationIcon = {
          if (selectionMode) {
            IconButton(onClick = onClearSelection) {
              CloseGlyph(tint = FmAppBarContent)
            }
          } else {
            IconButton(onClick = onBack) { BackArrowGlyph() }
          }
        },
        actions = {
          if (!selectionMode) {
            IconButton(onClick = { menuExpanded = true }) { MoreGlyph() }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
              DropdownMenuItem(
                text = { Text(stringResource(R.string.refresh)) },
                onClick = {
                  menuExpanded = false
                  onRefresh()
                },
              )
              DropdownMenuItem(
                text = { Text(stringResource(R.string.new_files_clear)) },
                enabled = state.items.isNotEmpty(),
                onClick = {
                  menuExpanded = false
                  onClear()
                },
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = FmAppBar,
          titleContentColor = FmAppBarContent,
          navigationIconContentColor = FmAppBarContent,
          actionIconContentColor = FmAppBarContent,
        ),
      )
    },
    bottomBar = {
      if (selectionMode) {
        val single = selectedItems.singleOrNull()
        SelectionActionBar(
          selectedCount = selectedItems.size,
          canRename = single != null && single.path != null,
          canOpenWith = single != null && single.path != null,
          canShare = selectedItems.any { it.path != null },
          enabled = !state.busy,
          onCopy = onCopySelected,
          onCut = onCutSelected,
          onRename = { single?.let(onStartRename) },
          onDelete = onStartDelete,
          onQuickShare = onShareSelected,
          onOpenWith = onOpenSelectedWith,
          onProperties = onShowProperties,
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      NewFilesBreadcrumbBar(
        hasItems = state.items.isNotEmpty(),
        onNavigateHome = onNavigateHome,
        onClear = onClear,
      )
      HorizontalDivider(color = FmDivider)

      when {
        state.loading && state.items.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = FmTeal, strokeWidth = 3.dp)
              Spacer(Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.loading),
                fontSize = 14.sp,
                color = FmTextSecondary,
              )
            }
          }
        }
        state.items.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              ClockCrumbIcon(modifier = Modifier.size(48.dp), tint = FmTextSecondary.copy(alpha = 0.55f))
              Spacer(Modifier.height(12.dp))
              Text(
                text = stringResource(R.string.new_files_empty),
                fontSize = 15.sp,
                color = FmTextSecondary,
              )
            }
          }
        }
        else -> {
          LazyColumn(modifier = Modifier.fillMaxSize()) {
            groups.forEach { group ->
              if (group.label.isNotEmpty()) {
                item(key = "header-${group.label}") {
                  Text(
                    text = group.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FmTeal,
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                  )
                }
              }
              items(group.items, key = { it.id }) { entry ->
                RecentFileRow(
                  entry = entry,
                  dateLabel = group.label,
                  selected = entry.id in state.selectedIds,
                  onClick = { onOpenEntry(entry) },
                  onLongClick = { onSelectEntry(entry.id) },
                )
                HorizontalDivider(color = FmDivider)
              }
            }
          }
        }
      }
    }
  }

  val renameDialog = state.renameDialog
  if (renameDialog != null) {
    RenameDialog(
      dialog = renameDialog,
      busy = state.busy,
      onNameChange = onRenameInputChange,
      onConfirm = onConfirmRename,
      onDismiss = onDismissRename,
    )
  }

  val deleteDialog = state.deleteDialog
  if (deleteDialog != null) {
    DeleteDialog(
      dialog = deleteDialog,
      busy = state.busy,
      onConfirm = onConfirmDelete,
      onDismiss = onDismissDelete,
    )
  }

  val propertiesDialog = state.propertiesDialog
  if (propertiesDialog != null) {
    PropertiesDialog(
      dialog = propertiesDialog,
      onDismiss = onDismissProperties,
    )
  }
}

@Composable
private fun NewFilesBreadcrumbBar(
  hasItems: Boolean,
  onNavigateHome: () -> Unit,
  onClear: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(FmBreadcrumbBg)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    HomeBreadcrumbIcon(
      modifier = Modifier
        .size(28.dp)
        .clip(RoundedCornerShape(4.dp))
        .clickable(onClick = onNavigateHome),
    )
    ChevronRightGlyph(tint = FmTextSecondary)
    ClockCrumbIcon(modifier = Modifier.size(22.dp))
    Spacer(Modifier.weight(1f))
    Surface(
      onClick = onClear,
      enabled = hasItems,
      shape = RoundedCornerShape(3.dp),
      color = FmChipBg.copy(alpha = if (hasItems) 1f else 0.55f),
      border = BorderStroke(1.dp, FmChipBorder.copy(alpha = if (hasItems) 1f else 0.5f)),
    ) {
      Text(
        text = stringResource(R.string.new_files_clear),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
        color = FmTextPrimary.copy(alpha = if (hasItems) 1f else 0.45f),
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentFileRow(
  entry: RecentFileEntry,
  dateLabel: String,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)? = null,
  selected: Boolean = false,
) {
  val kind = remember(entry.name) { fileKindFor(entry.name) }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(if (selected) FmTeal.copy(alpha = 0.12f) else Color.Transparent)
      .combinedClickable(onClick = onClick, onLongClick = onLongClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RecentFileLeading(entry = entry, kind = kind)
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = entry.name,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        color = FmTextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(3.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = formatSize(entry.sizeBytes),
          fontSize = 12.5.sp,
          color = FmTextSecondary,
          maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        if (dateLabel.isNotEmpty()) {
          Text(
            text = dateLabel,
            fontSize = 12.5.sp,
            color = FmTextSecondary,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun RecentFileLeading(entry: RecentFileEntry, kind: FileKind) {
  val wantsThumbnail = kind == FileKind.Image || kind == FileKind.Video
  if (!wantsThumbnail || LocalInspectionMode.current) {
    FileRowIcon(modifier = Modifier.size(44.dp), kind = kind)
    return
  }
  val context = LocalContext.current
  val sizePx = with(LocalDensity.current) { 44.dp.roundToPx() }.coerceAtLeast(64)
  val key = ThumbnailLoader.cacheKey(entry.contentUri, sizePx)
  var bitmap by remember(key) { mutableStateOf<ImageBitmap?>(ThumbnailLoader.cached(key)) }

  LaunchedEffect(key) {
    if (bitmap == null) {
      bitmap = ThumbnailLoader.load(context, entry.contentUri, sizePx)
    }
  }

  val loaded = bitmap
  if (loaded != null) {
    Image(
      bitmap = loaded,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(44.dp)
        .clip(RoundedCornerShape(3.dp)),
    )
  } else {
    FileRowIcon(modifier = Modifier.size(44.dp), kind = kind)
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
fun NewFilesScreenDarkPreview() {
  val now = 1798569600000L
  FileManagerTheme(darkTheme = true) {
    NewFilesContent(
      state = NewFilesUiState(
        loading = false,
        items = listOf(
          RecentFileEntry(1, "", "Screenshot_2026-12-29-18-32-29-997_lockscreen-edit.jpg", null, 265_216L, now, "image/jpeg"),
          RecentFileEntry(2, "", "deep.txt", null, 5L, now - 1000, "text/plain"),
          RecentFileEntry(3, "", "file1.txt", null, 4L, now - 2000, "text/plain"),
          RecentFileEntry(4, "", "child.txt", null, 6L, now - 3000, "text/plain"),
          RecentFileEntry(5, "", "deleteMe.txt", null, 4L, now - 4000, "text/plain"),
        ),
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onRefresh = {},
      onClear = {},
      onOpenEntry = {},
    )
  }
}
