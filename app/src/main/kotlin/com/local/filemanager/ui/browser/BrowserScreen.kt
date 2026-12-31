package com.local.filemanager.ui.browser

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.CompressOutcome
import com.local.filemanager.data.DeleteIssue
import com.local.filemanager.data.DeleteResult
import com.local.filemanager.data.EntryProperties
import com.local.filemanager.data.FileClipboard
import com.local.filemanager.data.FileClipboardState
import com.local.filemanager.data.FileEntry
import com.local.filemanager.data.FileSharing
import com.local.filemanager.data.PasteIssue
import com.local.filemanager.data.PasteResult
import com.local.filemanager.data.StorageInfo
import com.local.filemanager.data.formatDate
import com.local.filemanager.data.formatSize
import com.local.filemanager.playback.AudioTrack
import com.local.filemanager.playback.fileEntryToTrack
import com.local.filemanager.ui.icons.AnalyzePieGlyph
import com.local.filemanager.ui.icons.BookmarkGlyph
import com.local.filemanager.ui.icons.CheckGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.CompressGlyph
import com.local.filemanager.ui.icons.CopyGlyph
import com.local.filemanager.ui.icons.CutGlyph
import com.local.filemanager.ui.icons.PlusGlyph
import com.local.filemanager.ui.icons.RefreshGlyph
import com.local.filemanager.ui.icons.DeleteGlyph
import com.local.filemanager.ui.icons.FileKind
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.FolderBadge
import com.local.filemanager.ui.icons.FolderRowIcon
import com.local.filemanager.ui.icons.HomeBreadcrumbIcon
import com.local.filemanager.ui.icons.InfoGlyph
import com.local.filemanager.ui.icons.MenuGlyph
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.OpenWithGlyph
import com.local.filemanager.ui.icons.PasteGlyph
import com.local.filemanager.ui.icons.RenameGlyph
import com.local.filemanager.ui.icons.SearchGlyph
import com.local.filemanager.ui.icons.SelectionCheckGlyph
import com.local.filemanager.ui.icons.SettingsGlyph
import com.local.filemanager.ui.icons.ShareGlyph
import com.local.filemanager.ui.icons.SortGlyph
import com.local.filemanager.ui.icons.StorageCrumbIcon
import com.local.filemanager.ui.icons.UsagePieGlyph
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAccentRed
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBarTrack
import com.local.filemanager.ui.theme.FmBreadcrumbBg
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmChipBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmSearchHint
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder
import com.local.filemanager.ui.theme.LocalFmPalette
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BrowserScreen(
  viewModel: BrowserViewModel,
  onNavigateHome: () -> Unit,
  onOpenPath: (path: String, analyze: Boolean) -> Unit,
  onPlayVideo: (uri: String, title: String) -> Unit,
  onPlayAudio: (tracks: List<AudioTrack>, startIndex: Int) -> Unit,
  bookmarkedPaths: List<String>,
  onAddBookmark: (String) -> Unit,
  onRemoveBookmark: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAnalysis: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val clipboard by FileClipboard.state.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(
        message = browserEventMessage(context, event),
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
    val files = state.selectedEntries.filter { !it.isDirectory }.map { File(it.path) }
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
    val entry = state.selectedEntries.singleOrNull() ?: return
    if (entry.isDirectory) return
    val intent = FileSharing.buildOpenIntent(context, File(entry.path))
    if (intent != null && runCatching { context.startActivity(intent) }.isSuccess) {
      viewModel.clearSelection()
    } else {
      showMessage(context.getString(R.string.open_with_failed))
    }
  }

  val isCurrentBookmarked = state.path in bookmarkedPaths
  fun toggleBookmark() {
    if (isCurrentBookmarked) {
      onRemoveBookmark(state.path)
      showMessage(context.getString(R.string.bookmark_removed))
    } else {
      onAddBookmark(state.path)
      showMessage(context.getString(R.string.bookmark_added))
    }
  }

  BrowserContent(
    state = state,
    clipboard = clipboard,
    snackbarHostState = snackbarHostState,
    onOpenPath = { path -> onOpenPath(path, state.analyzeMode) },
    onNavigateHome = onNavigateHome,
    onRefresh = { viewModel.refresh() },
    onQueryChange = { viewModel.setQuery(it) },
    onSortChange = { viewModel.setSort(it) },
    onOpenFile = { entry ->
      when (fileKindFor(entry.name)) {
        FileKind.Video -> onPlayVideo(Uri.fromFile(File(entry.path)).toString(), entry.name)
        FileKind.Audio -> {
          // Queue = the audio files of this folder in the order they are shown.
          val queue = state.entries
            .filter { !it.isDirectory && fileKindFor(it.name) == FileKind.Audio }
            .map { fileEntryToTrack(it) }
          val uri = Uri.fromFile(File(entry.path)).toString()
          val index = queue.indexOfFirst { it.uri == uri }
          if (index >= 0) onPlayAudio(queue, index)
        }
        else -> Unit
      }
    },
    onSelectEntry = { viewModel.selectEntry(it) },
    onToggleEntry = { viewModel.toggleEntry(it) },
    onClearSelection = { viewModel.clearSelection() },
    onCopySelected = { viewModel.copySelected() },
    onCutSelected = { viewModel.cutSelected() },
    onPasteHere = { viewModel.pasteHere() },
    onClearClipboard = { viewModel.clearClipboard() },
    onStartRename = { viewModel.startRename(it) },
    onShareSelected = { shareSelected() },
    onOpenSelectedWith = { openSelectedWith() },
    onRenameInputChange = { viewModel.setRenameInput(it) },
    onConfirmRename = { viewModel.confirmRename() },
    onDismissRename = { viewModel.dismissRenameDialog() },
    isCurrentBookmarked = isCurrentBookmarked,
    onStartDelete = { viewModel.startDelete() },
    onConfirmDelete = { permanently -> viewModel.confirmDelete(permanently) },
    onDismissDelete = { viewModel.dismissDeleteDialog() },
    onToggleBookmark = { toggleBookmark() },
    onCompressSelected = { viewModel.compressSelected() },
    onShowProperties = { viewModel.showProperties() },
    onDismissProperties = { viewModel.dismissPropertiesDialog() },
    onOpenSettings = {
      viewModel.clearSelection()
      onOpenSettings()
    },
    onOpenAnalysis = {
      viewModel.clearSelection()
      viewModel.toggleAnalyzeMode()
    },
    onStartCreate = { isDir -> viewModel.startCreate(isDir) },
    onCreateInputChange = { viewModel.setCreateInput(it) },
    onConfirmCreate = { viewModel.confirmCreate() },
    onDismissCreate = { viewModel.dismissCreateDialog() },
    modifier = modifier,
  )
}

private fun browserEventMessage(context: Context, event: BrowserEvent): String = when (event) {
  is BrowserEvent.ClipboardChanged -> context.resources.getQuantityString(
    if (event.cut) R.plurals.cut_to_clipboard else R.plurals.copied_to_clipboard,
    event.count,
    event.count,
  )
  BrowserEvent.ClipboardCleared -> context.getString(R.string.clipboard_cleared)
  BrowserEvent.Busy -> context.getString(R.string.clipboard_busy)
  is BrowserEvent.PasteFinished -> pasteResultMessage(context, event.result)
  is BrowserEvent.Renamed -> context.getString(R.string.renamed_to, event.newName)
  is BrowserEvent.Created -> context.getString(
    if (event.isDirectory) R.string.create_folder_done else R.string.create_file_done,
    event.name,
  )
  is BrowserEvent.Deleted -> deleteResultMessage(context, event.result, event.permanently)
  is BrowserEvent.Compressed -> compressResultMessage(context, event.outcome)
}

private fun deleteResultMessage(context: Context, result: DeleteResult, permanently: Boolean): String {
  if (result.failedCount > 0 && result.deletedCount == 0) {
    return when (result.failed.first().issue) {
      DeleteIssue.PermissionDenied -> context.getString(R.string.delete_error_permission)
      DeleteIssue.Failed -> context.getString(R.string.delete_error_failed)
    }
  }
  val parts = ArrayList<String>()
  if (result.deletedCount > 0) {
    parts += context.resources.getQuantityString(
      if (permanently) R.plurals.deleted_items else R.plurals.trashed_items,
      result.deletedCount,
      result.deletedCount,
    )
  }
  if (result.failedCount > 0) {
    parts += context.getString(R.string.delete_partial_failed, result.failedCount)
  }
  return if (parts.isEmpty()) context.getString(R.string.delete_error_failed) else parts.joinToString(", ")
}

private fun compressResultMessage(context: Context, outcome: CompressOutcome): String {
  val zipPath = outcome.zipPath ?: return context.getString(R.string.compress_failed)
  val done = context.getString(R.string.compress_done, File(zipPath).name)
  return if (outcome.failedCount > 0) {
    done + ", " + context.getString(R.string.paste_partial_failed, outcome.failedCount)
  } else {
    done
  }
}

private fun pasteResultMessage(context: Context, result: PasteResult): String {
  if (result.failedCount > 0 && result.pastedCount == 0 && result.unchanged.isEmpty()) {
    return when (result.failed.first().issue) {
      PasteIssue.NotFound -> context.getString(R.string.paste_error_not_found)
      PasteIssue.IntoItself -> context.getString(R.string.paste_error_into_itself)
      PasteIssue.PermissionDenied -> context.getString(R.string.paste_error_permission)
      PasteIssue.Failed -> context.getString(R.string.paste_error_failed)
    }
  }
  val parts = ArrayList<String>()
  if (result.pastedCount > 0) {
    parts += context.resources.getQuantityString(
      if (result.cut) R.plurals.paste_moved_done else R.plurals.paste_copied_done,
      result.pastedCount,
      result.pastedCount,
    )
  }
  if (result.failedCount > 0) {
    parts += context.getString(R.string.paste_partial_failed, result.failedCount)
  }
  if (result.unchanged.isNotEmpty()) {
    parts += context.getString(R.string.paste_unchanged, result.unchanged.size)
  }
  return if (parts.isEmpty()) context.getString(R.string.paste_error_failed) else parts.joinToString(", ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BrowserContent(
  state: BrowserUiState,
  snackbarHostState: SnackbarHostState,
  onOpenPath: (String) -> Unit,
  onNavigateHome: () -> Unit,
  onRefresh: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
  clipboard: FileClipboardState = FileClipboardState(),
  onOpenFile: (FileEntry) -> Unit = {},
  onSelectEntry: (String) -> Unit = {},
  onToggleEntry: (String) -> Unit = {},
  onClearSelection: () -> Unit = {},
  onCopySelected: () -> Unit = {},
  onCutSelected: () -> Unit = {},
  onPasteHere: () -> Unit = {},
  onClearClipboard: () -> Unit = {},
  onStartRename: (FileEntry) -> Unit = {},
  onShareSelected: () -> Unit = {},
  onOpenSelectedWith: () -> Unit = {},
  onRenameInputChange: (String) -> Unit = {},
  onConfirmRename: () -> Unit = {},
  onDismissRename: () -> Unit = {},
  isCurrentBookmarked: Boolean = false,
  onStartDelete: () -> Unit = {},
  onConfirmDelete: (Boolean) -> Unit = {},
  onDismissDelete: () -> Unit = {},
  onToggleBookmark: () -> Unit = {},
  onCompressSelected: () -> Unit = {},
  onShowProperties: () -> Unit = {},
  onDismissProperties: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onOpenAnalysis: () -> Unit = {},
  onStartCreate: (Boolean) -> Unit = {},
  onCreateInputChange: (String) -> Unit = {},
  onConfirmCreate: () -> Unit = {},
  onDismissCreate: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Explorer(
      state, snackbarHostState, onOpenPath, onNavigateHome,
      onRefresh, onQueryChange, onSortChange, clipboard,
      onOpenFile, onSelectEntry, onToggleEntry, onClearSelection,
      onCopySelected, onCutSelected, onPasteHere, onClearClipboard,
      onStartRename, onShareSelected, onOpenSelectedWith, onRenameInputChange,
      onConfirmRename, onDismissRename, isCurrentBookmarked, onStartDelete,
      onConfirmDelete, onDismissDelete, onToggleBookmark, onCompressSelected,
      onShowProperties, onDismissProperties, onOpenSettings, onOpenAnalysis,
      onStartCreate, onCreateInputChange, onConfirmCreate, onDismissCreate,
      modifier,
    )
    return
  }
  var searchActive by rememberSaveable { mutableStateOf(false) }
  var sortExpanded by remember { mutableStateOf(false) }
  var moreExpanded by remember { mutableStateOf(false) }
  var newSubmenuExpanded by remember { mutableStateOf(false) }

  val selectionMode = state.selectedPaths.isNotEmpty()
  val selectedEntries = state.selectedEntries

  BackHandler(enabled = selectionMode) { onClearSelection() }
  BackHandler(enabled = !selectionMode && searchActive) {
    onQueryChange("")
    searchActive = false
  }

  Scaffold(
    modifier = modifier,
    containerColor = FmCardBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          when {
            selectionMode -> {
              Text(
                text = stringResource(R.string.selected_count, state.selectedPaths.size),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            searchActive -> {
              BasicTextField(
                value = state.query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = FmAppBarContent, fontSize = 17.sp),
                cursorBrush = SolidColor(FmAppBarContent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                  Box {
                    if (state.query.isEmpty()) {
                      Text(
                        text = stringResource(R.string.search_hint),
                        color = FmSearchHint,
                        fontSize = 16.sp,
                      )
                    }
                    innerTextField()
                  }
                },
              )
            }
            else -> {
              Text(
                text = if (state.isRoot) stringResource(R.string.internal_storage) else state.folderName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          if (selectionMode) {
            IconButton(onClick = onClearSelection) {
              CloseGlyph(tint = FmAppBarContent)
            }
          } else {
            IconButton(onClick = onNavigateHome) {
              MenuGlyph()
            }
          }
        },
        actions = {
          when {
            selectionMode -> Unit
            searchActive -> {
              IconButton(
                onClick = {
                  onQueryChange("")
                  searchActive = false
                }
              ) {
                CloseGlyph(tint = FmAppBarContent)
              }
            }
            else -> {
              if (clipboard.isActive) {
                IconButton(onClick = onPasteHere, enabled = !state.busy) {
                  PasteGlyph(tint = if (state.busy) FmAppBarContent.copy(alpha = 0.4f) else FmAppBarContent)
                }
              }
              IconButton(onClick = { searchActive = true }) {
                SearchGlyph()
              }
              Box {
                IconButton(onClick = { sortExpanded = true }) {
                  SortGlyph()
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                  SortOption.entries
                    .filter { it != SortOption.CountMost && it != SortOption.CountLeast }
                    .forEach { option ->
                      DropdownMenuItem(
                        text = {
                          Text(
                            text = stringResource(sortLabelRes(option)),
                            fontWeight = if (option == state.sort) FontWeight.SemiBold else FontWeight.Normal,
                          )
                        },
                        onClick = {
                          sortExpanded = false
                          onSortChange(option)
                        },
                      )
                    }
                }
              }
              Box {
                IconButton(onClick = { moreExpanded = true; newSubmenuExpanded = false }) {
                  MoreGlyph()
                }
                DropdownMenu(
                  expanded = moreExpanded,
                  onDismissRequest = {
                    moreExpanded = false
                    newSubmenuExpanded = false
                  },
                ) {
                  if (newSubmenuExpanded) {
                    DropdownMenuItem(
                      leadingIcon = { FolderRowIcon(modifier = Modifier.size(22.dp)) },
                      text = { Text(stringResource(R.string.action_new_folder), fontSize = 15.sp) },
                      enabled = !state.busy && state.hasAccess,
                      onClick = {
                        moreExpanded = false
                        newSubmenuExpanded = false
                        onStartCreate(true)
                      },
                    )
                    DropdownMenuItem(
                      leadingIcon = { FileRowIcon(modifier = Modifier.size(22.dp), kind = FileKind.Other) },
                      text = { Text(stringResource(R.string.action_new_file), fontSize = 15.sp) },
                      enabled = !state.busy && state.hasAccess,
                      onClick = {
                        moreExpanded = false
                        newSubmenuExpanded = false
                        onStartCreate(false)
                      },
                    )
                  } else {
                    if (clipboard.isActive) {
                      DropdownMenuItem(
                        leadingIcon = { PasteGlyph(modifier = Modifier.size(20.dp), tint = FmTextPrimary) },
                        text = { Text(stringResource(R.string.action_paste_here), fontSize = 15.sp) },
                        enabled = !state.busy,
                        onClick = {
                          moreExpanded = false
                          onPasteHere()
                        },
                      )
                      DropdownMenuItem(
                        leadingIcon = { CloseGlyph(modifier = Modifier.size(18.dp), tint = FmTextPrimary) },
                        text = { Text(stringResource(R.string.action_clear_clipboard), fontSize = 15.sp) },
                        enabled = !state.busy,
                        onClick = {
                          moreExpanded = false
                          onClearClipboard()
                        },
                      )
                      HorizontalDivider(color = FmDivider)
                    }
                    DropdownMenuItem(
                      leadingIcon = { PlusGlyph(tint = FmTextPrimary) },
                      trailingIcon = { ChevronRightGlyph(modifier = Modifier.size(14.dp), tint = FmTextSecondary) },
                      text = { Text(stringResource(R.string.action_new), fontSize = 15.sp) },
                      enabled = !state.busy && state.hasAccess,
                      onClick = { newSubmenuExpanded = true },
                    )
                    DropdownMenuItem(
                      leadingIcon = { AnalyzePieGlyph(tint = if (state.analyzeMode) FmTeal else FmTextPrimary) },
                      trailingIcon = {
                        if (state.analyzeMode) {
                          CheckGlyph(modifier = Modifier.size(18.dp), tint = FmTeal)
                        }
                      },
                      text = {
                        Text(
                          text = stringResource(R.string.action_analyze),
                          fontSize = 15.sp,
                          color = if (state.analyzeMode) FmTeal else Color.Unspecified,
                          fontWeight = if (state.analyzeMode) FontWeight.SemiBold else FontWeight.Normal,
                        )
                      },
                      onClick = {
                        moreExpanded = false
                        onOpenAnalysis()
                      },
                    )
                    DropdownMenuItem(
                      leadingIcon = { RefreshGlyph(tint = FmTextPrimary) },
                      text = { Text(stringResource(R.string.refresh), fontSize = 15.sp) },
                      onClick = {
                        moreExpanded = false
                        onRefresh()
                      },
                    )
                  }
                }
              }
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
        SelectionActionBar(
          selectedEntries = selectedEntries,
          enabled = !state.busy,
          isBookmarked = isCurrentBookmarked,
          onCopy = onCopySelected,
          onCut = onCutSelected,
          onRename = { selectedEntries.singleOrNull()?.let(onStartRename) },
          onDelete = onStartDelete,
          onQuickShare = onShareSelected,
          onOpenWith = onOpenSelectedWith,
          onToggleBookmark = onToggleBookmark,
          onCompress = onCompressSelected,
          onProperties = onShowProperties,
          onOpenSettings = onOpenSettings,
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      BreadcrumbBar(
        state = state,
        onNavigateHome = onNavigateHome,
        onSegmentClick = onOpenPath,
      )
      if (state.busy || state.analyzing) {
        LinearProgressIndicator(
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
          color = FmTeal,
          trackColor = FmBarTrack,
        )
      }
      when {
        !state.hasAccess -> CenteredMessage(stringResource(R.string.permission_denied))
        state.loading && state.entries.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
        state.error != null -> CenteredMessage(stringResource(R.string.error_listing, state.error))
        state.entries.isEmpty() -> CenteredMessage(
          if (state.query.isNotBlank()) {
            stringResource(R.string.no_search_results, state.query)
          } else {
            stringResource(R.string.empty_folder)
          }
        )
        else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
          items(state.entries, key = { it.path }) { entry ->
            FileRow(
              entry = entry,
              selectionMode = selectionMode,
              selected = entry.path in state.selectedPaths,
              analyzeMode = state.analyzeMode,
              analyzedSizeBytes = state.analyzedSizes[entry.path],
              analyzedMaxBytes = state.analyzedMaxBytes,
              totalStorageBytes = state.storage.totalBytes,
              onClick = {
                if (!state.busy) {
                  when {
                    selectionMode -> onToggleEntry(entry.path)
                    entry.isDirectory -> onOpenPath(entry.path)
                    else -> onOpenFile(entry)
                  }
                }
              },
              onLongClick = {
                if (!state.busy) {
                  if (selectionMode) onToggleEntry(entry.path) else onSelectEntry(entry.path)
                }
              },
            )
            HorizontalDivider(
              color = FmDivider,
              thickness = 1.dp,
              modifier = Modifier.padding(start = 70.dp),
            )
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

  val createDialog = state.createDialog
  if (createDialog != null) {
    CreateDialog(
      dialog = createDialog,
      busy = state.busy,
      onNameChange = onCreateInputChange,
      onConfirm = onConfirmCreate,
      onDismiss = onDismissCreate,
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
private fun SelectionActionBar(
  selectedEntries: List<FileEntry>,
  enabled: Boolean,
  isBookmarked: Boolean,
  onCopy: () -> Unit,
  onCut: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onQuickShare: () -> Unit,
  onOpenWith: () -> Unit,
  onToggleBookmark: () -> Unit,
  onCompress: () -> Unit,
  onProperties: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val single = selectedEntries.singleOrNull()
  val hasSelection = selectedEntries.isNotEmpty()
  val canCopyCut = enabled && hasSelection
  val canRename = enabled && single != null
  val canDelete = enabled && hasSelection
  val canShare = enabled && selectedEntries.any { !it.isDirectory }
  val canOpenWith = enabled && single != null && !single.isDirectory
  val canCompress = enabled && hasSelection
  var moreExpanded by remember { mutableStateOf(false) }

  Surface(color = FmCardBg) {
    Column {
      HorizontalDivider(color = FmDivider, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .height(62.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SelectionAction(
          label = stringResource(R.string.action_copy),
          enabled = canCopyCut,
          onClick = onCopy,
          modifier = Modifier.weight(1f),
        ) { tint -> CopyGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_cut),
          enabled = canCopyCut,
          onClick = onCut,
          modifier = Modifier.weight(1f),
        ) { tint -> CutGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_rename),
          enabled = canRename,
          onClick = onRename,
          modifier = Modifier.weight(1f),
        ) { tint -> RenameGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_delete),
          enabled = canDelete,
          onClick = onDelete,
          modifier = Modifier.weight(1f),
        ) { tint -> DeleteGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          SelectionAction(
            label = stringResource(R.string.action_more),
            enabled = enabled,
            onClick = { moreExpanded = true },
            modifier = Modifier.fillMaxSize(),
          ) { tint -> MoreGlyph(modifier = Modifier.size(22.dp), tint = tint) }
          SelectionMoreMenu(
            expanded = moreExpanded,
            onDismissRequest = { moreExpanded = false },
          ) {
            MoreMenuItem(
              label = stringResource(R.string.action_quick_share),
              enabled = canShare,
              onClick = {
                moreExpanded = false
                onQuickShare()
              },
            ) { tint -> ShareGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(
                if (isBookmarked) R.string.action_remove_bookmark else R.string.action_add_bookmark
              ),
              enabled = enabled,
              onClick = {
                moreExpanded = false
                onToggleBookmark()
              },
            ) { tint -> BookmarkGlyph(modifier = Modifier.size(20.dp), tint = tint, filled = isBookmarked) }
            MoreMenuItem(
              label = stringResource(R.string.action_compress),
              enabled = canCompress,
              onClick = {
                moreExpanded = false
                onCompress()
              },
            ) { tint -> CompressGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(R.string.action_properties),
              enabled = canCompress,
              onClick = {
                moreExpanded = false
                onProperties()
              },
            ) { tint -> InfoGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(R.string.action_open_with),
              enabled = canOpenWith,
              onClick = {
                moreExpanded = false
                onOpenWith()
              },
            ) { tint -> OpenWithGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(R.string.settings),
              enabled = true,
              onClick = {
                moreExpanded = false
                onOpenSettings()
              },
            ) { tint -> SettingsGlyph(modifier = Modifier.size(20.dp), tint = tint) }
          }
        }
      }
    }
  }
}

/**
 * Popup menu for the More button. Sits flush on top of the selection bar, right-aligned with
 * the More column, and uses the app's own card color instead of Material's tinted surface.
 */
@Composable
private fun SelectionMoreMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (!expanded) return
  val positionProvider = remember { SelectionMenuPositionProvider() }
  Popup(
    popupPositionProvider = positionProvider,
    onDismissRequest = onDismissRequest,
    properties = PopupProperties(focusable = true),
  ) {
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = FmCardBg,
      contentColor = FmTextPrimary,
      tonalElevation = 0.dp,
      shadowElevation = 6.dp,
      border = BorderStroke(1.dp, FmTileBorder),
    ) {
      Column(
        modifier = Modifier
          .padding(vertical = 6.dp)
          .width(IntrinsicSize.Max)
          .widthIn(min = 176.dp)
          .verticalScroll(rememberScrollState()),
        content = content,
      )
    }
  }
}

/** Anchors the menu to the top edge of the bar (no gap) and to the right edge of the More button. */
private class SelectionMenuPositionProvider : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val x = (anchorBounds.right - popupContentSize.width)
      .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
    val y = (anchorBounds.top - popupContentSize.height).coerceAtLeast(0)
    return IntOffset(x, y)
  }
}

@Composable
private fun MoreMenuItem(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  icon: @Composable (Color) -> Unit,
) {
  val contentColor = if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.38f)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(46.dp)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
      icon(contentColor)
    }
    Spacer(Modifier.width(14.dp))
    Text(
      text = label,
      fontSize = 14.5.sp,
      color = contentColor,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
private fun SelectionAction(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: @Composable (Color) -> Unit,
) {
  val tint = if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.4f)
  Column(
    modifier = modifier
      .fillMaxHeight()
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    icon(tint)
    Spacer(Modifier.height(4.dp))
    Text(
      text = label,
      fontSize = 11.sp,
      lineHeight = 13.sp,
      color = if (enabled) FmTextSecondary else FmTextSecondary.copy(alpha = 0.45f),
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun DeleteDialog(
  dialog: DeleteDialogState,
  busy: Boolean,
  onConfirm: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val single = dialog.singleName
  var permanentlyDelete by remember(dialog.paths) { mutableStateOf(false) }
  AlertDialog(
    onDismissRequest = { if (!busy) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.delete_title),
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (single != null) {
            stringResource(R.string.delete_message_single, single)
          } else {
            stringResource(R.string.delete_message_multiple, dialog.paths.size)
          },
          fontSize = 15.sp,
          lineHeight = 21.sp,
          color = FmTextSecondary,
        )
        Text(
          text = stringResource(
            R.string.delete_summary,
            dialog.folderCount,
            dialog.fileCount,
            formatSize(dialog.totalSizeBytes),
          ),
          fontSize = 13.sp,
          color = FmTextSecondary,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable(enabled = !busy) { permanentlyDelete = !permanentlyDelete }
            .padding(vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = permanentlyDelete,
            onCheckedChange = { permanentlyDelete = it },
            enabled = !busy,
            colors = CheckboxDefaults.colors(
              checkedColor = FmTeal,
              uncheckedColor = FmTextSecondary,
              checkmarkColor = Color.White,
            ),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.delete_permanently),
            fontSize = 14.5.sp,
            color = if (permanentlyDelete) Color(0xFF4FC3F7) else FmTeal,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(permanentlyDelete) }, enabled = !busy) {
        Text(
          text = stringResource(R.string.delete_ok),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !busy) {
        Text(
          text = stringResource(R.string.delete_cancel),
          fontSize = 14.sp,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
  )
}

@Composable
private fun PropertiesDialog(
  dialog: PropertiesDialogState,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.action_properties),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
      )
    },
    text = {
      if (dialog.loading) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), color = FmTeal, strokeWidth = 2.5.dp)
          Spacer(Modifier.width(12.dp))
          Text(stringResource(R.string.loading), fontSize = 14.sp, color = FmTextSecondary)
        }
      } else {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          dialog.entries.forEachIndexed { index, entry ->
            if (index > 0) {
              HorizontalDivider(color = FmDivider, modifier = Modifier.padding(vertical = 10.dp))
            }
            PropertySection(entry)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = stringResource(R.string.properties_close),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = FmTeal,
        )
      }
    },
  )
}

@Composable
private fun PropertySection(entry: EntryProperties) {
  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Text(
      text = entry.name,
      fontSize = 15.sp,
      fontWeight = FontWeight.SemiBold,
      color = FmTextPrimary,
    )
    PropertyRow(
      label = stringResource(R.string.properties_type),
      value = stringResource(
        if (entry.isDirectory) R.string.properties_type_folder else R.string.properties_type_file
      ),
    )
    PropertyRow(
      label = stringResource(R.string.properties_size),
      value = formatSize(entry.sizeBytes),
    )
    if (entry.isDirectory) {
      PropertyRow(
        label = stringResource(R.string.properties_contains),
        value = stringResource(R.string.properties_contains_value, entry.fileCount, entry.folderCount),
      )
    }
    PropertyRow(
      label = stringResource(R.string.properties_modified),
      value = formatDateTime(entry.lastModified),
    )
    PropertyRow(
      label = stringResource(R.string.properties_path),
      value = entry.path,
    )
  }
}

@Composable
private fun PropertyRow(label: String, value: String) {
  Row {
    Text(
      text = label,
      fontSize = 13.sp,
      color = FmTextSecondary,
      modifier = Modifier.width(78.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = value,
      fontSize = 13.sp,
      lineHeight = 18.sp,
      color = FmTextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}

private fun formatDateTime(millis: Long): String =
  SimpleDateFormat("yyyy/M/d HH:mm", Locale.getDefault()).format(Date(millis))

@Composable
private fun CreateDialog(
  dialog: CreateDialogState,
  busy: Boolean,
  onNameChange: (String) -> Unit,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboard = LocalSoftwareKeyboardController.current
  val inspection = LocalInspectionMode.current

  LaunchedEffect(Unit) {
    if (!inspection) {
      focusRequester.requestFocus()
      keyboard?.show()
    }
  }

  AlertDialog(
    onDismissRequest = { if (!busy) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(
          if (dialog.isDirectory) R.string.create_folder_title else R.string.create_file_title
        ),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
      )
    },
    text = {
      Column {
        OutlinedTextField(
          value = dialog.input,
          onValueChange = onNameChange,
          singleLine = true,
          enabled = !busy,
          isError = dialog.error != null,
          label = { Text(stringResource(R.string.create_label)) },
          textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { if (!busy) onConfirm() }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = FmTextPrimary,
            unfocusedTextColor = FmTextPrimary,
            disabledTextColor = FmTextSecondary,
            cursorColor = FmTeal,
            focusedBorderColor = FmTeal,
            unfocusedBorderColor = FmChipBorder,
            focusedLabelColor = FmTeal,
            unfocusedLabelColor = FmTextSecondary,
            errorBorderColor = FmAccentRed,
            errorLabelColor = FmAccentRed,
            errorCursorColor = FmAccentRed,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        )
        dialog.error?.let { err ->
          Spacer(Modifier.height(6.dp))
          Text(
            text = when (err) {
              RenameError.InvalidName -> stringResource(R.string.rename_error_invalid)
              RenameError.AlreadyExists -> stringResource(R.string.rename_error_exists, dialog.input.trim())
              RenameError.Failed -> stringResource(R.string.create_error_failed)
            },
            fontSize = 12.5.sp,
            color = FmAccentRed,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onConfirm, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_confirm),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_cancel),
          fontSize = 14.sp,
          color = if (busy) FmTextSecondary.copy(alpha = 0.5f) else FmTextSecondary,
        )
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RenameDialog(
  dialog: RenameDialogState,
  busy: Boolean,
  onNameChange: (String) -> Unit,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboard = LocalSoftwareKeyboardController.current
  val inspection = LocalInspectionMode.current
  // Start with the base name highlighted (like File Manager+), so typing replaces
  // "photo" in "photo.jpg" while keeping the extension.
  var value by remember(dialog.path) {
    val name = dialog.originalName
    val dot = name.lastIndexOf('.')
    val selectEnd = if (!dialog.isDirectory && dot > 0) dot else name.length
    mutableStateOf(TextFieldValue(dialog.input, selection = TextRange(0, selectEnd)))
  }

  LaunchedEffect(Unit) {
    if (!inspection) {
      focusRequester.requestFocus()
      keyboard?.show()
    }
  }

  AlertDialog(
    onDismissRequest = { if (!busy) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.rename_title),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
      )
    },
    text = {
      Column {
        OutlinedTextField(
          value = value,
          onValueChange = { updated ->
            value = updated
            if (updated.text != dialog.input) onNameChange(updated.text)
          },
          singleLine = true,
          enabled = !busy,
          isError = dialog.error != null,
          label = { Text(stringResource(R.string.rename_label)) },
          textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { if (!busy) onConfirm() }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = FmTextPrimary,
            unfocusedTextColor = FmTextPrimary,
            disabledTextColor = FmTextSecondary,
            cursorColor = FmTeal,
            focusedBorderColor = FmTeal,
            unfocusedBorderColor = FmChipBorder,
            disabledBorderColor = FmDivider,
            focusedLabelColor = FmTeal,
            unfocusedLabelColor = FmTextSecondary,
            errorBorderColor = MaterialTheme.colorScheme.error,
            errorLabelColor = MaterialTheme.colorScheme.error,
            errorCursorColor = MaterialTheme.colorScheme.error,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        )
        val error = dialog.error
        if (error != null) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = when (error) {
              RenameError.InvalidName -> stringResource(R.string.rename_error_invalid)
              RenameError.AlreadyExists -> stringResource(R.string.rename_error_exists, value.text.trim())
              RenameError.Failed -> stringResource(R.string.rename_error_failed)
            },
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onConfirm, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_confirm),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (busy) FmTextSecondary.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_cancel),
          fontSize = 14.sp,
          color = if (busy) FmTextSecondary.copy(alpha = 0.5f) else FmTextSecondary,
        )
      }
    },
  )
}

@Composable
private fun CenteredMessage(text: String) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = text, fontSize = 15.sp, color = FmTextSecondary)
  }
}

@Composable
private fun BreadcrumbBar(
  state: BrowserUiState,
  onNavigateHome: () -> Unit,
  onSegmentClick: (String) -> Unit,
) {
  Surface(color = FmBreadcrumbBg) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(44.dp)
        .padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onNavigateHome, modifier = Modifier.size(36.dp)) {
          HomeBreadcrumbIcon()
        }
        ChevronRightGlyph()
        if (state.segments.isEmpty()) {
          Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            StorageCrumbIcon()
          }
        } else {
          state.segments.forEachIndexed { index, segment ->
            if (index > 0) ChevronRightGlyph()
            Text(
              text = segment.name,
              fontSize = 13.sp,
              color = FmTextPrimary,
              maxLines = 1,
              modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .clickable { onSegmentClick(segment.path) }
                .padding(horizontal = 5.dp, vertical = 6.dp),
            )
          }
        }
      }
      Spacer(Modifier.width(6.dp))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmChipBg,
        border = BorderStroke(1.dp, FmChipBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          UsagePieGlyph()
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.storage_used_percent, state.storage.usedPercent),
            fontSize = 11.sp,
            color = FmTextPrimary,
            maxLines = 1,
          )
        }
      }
    }
  }
  HorizontalDivider(color = FmDivider, thickness = 1.dp)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
  entry: FileEntry,
  selected: Boolean,
  selectionMode: Boolean,
  analyzeMode: Boolean = false,
  analyzedSizeBytes: Long? = null,
  analyzedMaxBytes: Long = 0L,
  totalStorageBytes: Long = 0L,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val isDark = LocalFmPalette.current.isDark
  val highlight = FmTeal.copy(alpha = if (isDark) 0.24f else 0.12f)
  val effectiveSize = analyzedSizeBytes ?: if (entry.isDirectory) 0L else entry.sizeBytes
  val dirFraction = if (analyzeMode && analyzedMaxBytes > 0L) {
    (effectiveSize.toFloat() / analyzedMaxBytes.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }
  val storagePercent = if (analyzeMode && totalStorageBytes > 0L) {
    (effectiveSize.toDouble() / totalStorageBytes.toDouble()) * 100.0
  } else {
    0.0
  }
  val storageFraction = (storagePercent / 100.0).toFloat().coerceIn(0f, 1f)
  val barGreen = if (isDark) Color(0xFF426B00) else Color(0xFF8BC34A).copy(alpha = 0.34f)
  val barBlue = if (isDark) Color(0xFF0277BD) else Color(0xFF03A9F4).copy(alpha = 0.42f)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(if (selected) highlight else FmCardBg)
      .combinedClickable(
        onClick = onClick,
        onLongClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
      )
      .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (entry.isDirectory) {
      FolderRowIcon(badge = badgeFor(entry.name))
    } else {
      FileRowIcon(kind = fileKindFor(entry.name))
    }
    Spacer(Modifier.width(10.dp))
    Box(
      modifier = Modifier
        .weight(1f)
        .height(44.dp),
    ) {
      if (analyzeMode && dirFraction > 0f) {
        // Proportional green bar (relative to largest item in this folder)
        Box(
          modifier = Modifier
            .fillMaxWidth(dirFraction)
            .fillMaxHeight()
            .background(barGreen),
        )
        // Small blue slice on the left edge (share of total device storage)
        if (storageFraction > 0f) {
          Box(
            modifier = Modifier
              .fillMaxWidth(storageFraction.coerceAtLeast(0.01f).coerceAtMost(dirFraction))
              .fillMaxHeight()
              .background(barBlue),
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = entry.name,
            fontSize = 17.sp,
            color = FmTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(1.dp))
          val subtitle = when {
            analyzeMode && entry.isDirectory -> {
              val sizeText = if (analyzedSizeBytes != null) formatSize(analyzedSizeBytes) else "…"
              "${pluralStringResource(R.plurals.items_count, entry.itemCount, entry.itemCount)} ($sizeText)"
            }
            entry.isDirectory -> pluralStringResource(R.plurals.items_count, entry.itemCount, entry.itemCount)
            else -> formatSize(entry.sizeBytes)
          }
          Text(
            text = subtitle,
            fontSize = 13.sp,
            color = FmTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.width(8.dp))
        if (selectionMode) {
          SelectionCheckGlyph(selected = selected)
        } else if (analyzeMode) {
          Text(
            text = if (analyzedSizeBytes != null) {
              String.format(Locale.US, "%.2f%%", storagePercent)
            } else {
              "…"
            },
            fontSize = 13.sp,
            color = FmTextSecondary,
            maxLines = 1,
          )
        } else {
          Text(
            text = formatDate(entry.lastModified),
            fontSize = 13.sp,
            color = FmTextSecondary,
            maxLines = 1,
          )
        }
      }
    }
  }
}

private fun badgeFor(folderName: String): FolderBadge {
  val name = folderName.lowercase()
  return when {
    name == "dcim" || name == "camera" -> FolderBadge.Camera
    name == "download" || name == "downloads" -> FolderBadge.Download
    name == "movies" || name == "movie" || name == "video" || name == "videos" -> FolderBadge.Film
    name == "music" || name == "audio" || name == "recordings" || name == "podcasts" -> FolderBadge.Music
    name == "pictures" || name == "screenshots" || name == "images" || name == "photos" -> FolderBadge.Picture
    name == "documents" || name == "docs" || name == "document" -> FolderBadge.Document
    name == "alarms" || name == "notifications" || name == "ringtones" -> FolderBadge.Bell
    name == "applications" || name == "apps" -> FolderBadge.Apps
    else -> FolderBadge.None
  }
}

internal fun sortLabelRes(option: SortOption): Int = when (option) {
  SortOption.NameAsc -> R.string.sort_name_asc
  SortOption.NameDesc -> R.string.sort_name_desc
  SortOption.DateNewest -> R.string.sort_date_newest
  SortOption.DateOldest -> R.string.sort_date_oldest
  SortOption.SizeLargest -> R.string.sort_size_largest
  SortOption.SizeSmallest -> R.string.sort_size_smallest
  SortOption.CountMost -> R.string.sort_count_most
  SortOption.CountLeast -> R.string.sort_count_least
}

private val previewState = BrowserUiState(
  path = "/storage/emulated/0",
  isRoot = true,
  folderName = "",
  segments = emptyList(),
  entries = listOf(
    FileEntry("Movies", "/storage/emulated/0/Movies", true, 0L, 1598400000000L, 2),
    FileEntry("Music", "/storage/emulated/0/Music", true, 0L, 1598400000000L, 6),
    FileEntry("Notifications", "/storage/emulated/0/Notifications", true, 0L, 1570665600000L, 2),
    FileEntry("Pictures", "/storage/emulated/0/Pictures", true, 0L, 1598400000000L, 7),
    FileEntry("Ringtones", "/storage/emulated/0/Ringtones", true, 0L, 1553817600000L, 2),
    FileEntry("Alarms", "/storage/emulated/0/Alarms", true, 0L, 1598400000000L, 0),
    FileEntry("Android", "/storage/emulated/0/Android", true, 0L, 1598400000000L, 4),
    FileEntry("DCIM", "/storage/emulated/0/DCIM", true, 0L, 1598400000000L, 1),
    FileEntry("Download", "/storage/emulated/0/Download", true, 0L, 1598400000000L, 3),
    FileEntry("image.jpg", "/storage/emulated/0/image.jpg", false, 1_594_488L, 1598400000000L),
    FileEntry("music.mp3", "/storage/emulated/0/music.mp3", false, 1_594_488L, 1598400000000L),
    FileEntry("presentation.odp", "/storage/emulated/0/presentation.odp", false, 1_594_488L, 1598400000000L),
    FileEntry("sheets.ods", "/storage/emulated/0/sheets.ods", false, 1_594_488L, 1598400000000L),
    FileEntry("text.txt", "/storage/emulated/0/text.txt", false, 1_594_488L, 1598400000000L),
    FileEntry("backup.zip", "/storage/emulated/0/backup.zip", false, 25_594_488L, 1598400000000L),
  ),
  storage = StorageInfo(14_354_169_036L, 31_782_408_806L, 17_428_239_770L),
  loading = false,
  hasAccess = true,
)

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun BrowserScreenPreview() {
  FileManagerTheme {
    BrowserContent(
      state = previewState,
      snackbarHostState = remember { SnackbarHostState() },
      clipboard = FileClipboardState(),
      onOpenPath = {},
      onNavigateHome = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun BrowserSelectionPreview() {
  FileManagerTheme {
    BrowserContent(
      state = previewState.copy(
        selectedPaths = setOf("/storage/emulated/0/Movies", "/storage/emulated/0/music.mp3"),
      ),
      snackbarHostState = remember { SnackbarHostState() },
      clipboard = FileClipboardState(),
      onOpenPath = {},
      onNavigateHome = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun BrowserDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    BrowserContent(
      state = previewState.copy(renameDialog = RenameDialogState("/storage/emulated/0/text.txt", "text.txt", "notes.txt")),
      snackbarHostState = remember { SnackbarHostState() },
      clipboard = FileClipboardState(),
      onOpenPath = {},
      onNavigateHome = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
    )
  }
}
