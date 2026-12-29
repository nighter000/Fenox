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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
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
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.CopyGlyph
import com.local.filemanager.ui.icons.CutGlyph
import com.local.filemanager.ui.icons.FileKind
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.FolderBadge
import com.local.filemanager.ui.icons.FolderRowIcon
import com.local.filemanager.ui.icons.HomeBreadcrumbIcon
import com.local.filemanager.ui.icons.MenuGlyph
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.OpenWithGlyph
import com.local.filemanager.ui.icons.PasteGlyph
import com.local.filemanager.ui.icons.RenameGlyph
import com.local.filemanager.ui.icons.SearchGlyph
import com.local.filemanager.ui.icons.SelectionCheckGlyph
import com.local.filemanager.ui.icons.ShareGlyph
import com.local.filemanager.ui.icons.SortGlyph
import com.local.filemanager.ui.icons.StorageCrumbIcon
import com.local.filemanager.ui.icons.UsagePieGlyph
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FileManagerTheme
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
import com.local.filemanager.ui.theme.LocalFmPalette
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun BrowserScreen(
  viewModel: BrowserViewModel,
  onNavigateHome: () -> Unit,
  onOpenPath: (String) -> Unit,
  onPlayVideo: (uri: String, title: String) -> Unit,
  onPlayAudio: (tracks: List<AudioTrack>, startIndex: Int) -> Unit,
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

  BrowserContent(
    state = state,
    clipboard = clipboard,
    snackbarHostState = snackbarHostState,
    onOpenPath = onOpenPath,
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
  modifier: Modifier = Modifier,
) {
  var searchActive by rememberSaveable { mutableStateOf(false) }
  var sortExpanded by remember { mutableStateOf(false) }
  var moreExpanded by remember { mutableStateOf(false) }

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
                IconButton(onClick = { moreExpanded = true }) {
                  MoreGlyph()
                }
                DropdownMenu(expanded = moreExpanded, onDismissRequest = { moreExpanded = false }) {
                  if (clipboard.isActive) {
                    DropdownMenuItem(
                      text = { Text(stringResource(R.string.action_paste_here)) },
                      enabled = !state.busy,
                      onClick = {
                        moreExpanded = false
                        onPasteHere()
                      },
                    )
                    DropdownMenuItem(
                      text = { Text(stringResource(R.string.action_clear_clipboard)) },
                      enabled = !state.busy,
                      onClick = {
                        moreExpanded = false
                        onClearClipboard()
                      },
                    )
                  }
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.refresh)) },
                    onClick = {
                      moreExpanded = false
                      onRefresh()
                    },
                  )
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
          onCopy = onCopySelected,
          onCut = onCutSelected,
          onRename = { selectedEntries.singleOrNull()?.let(onStartRename) },
          onShare = onShareSelected,
          onOpenWith = onOpenSelectedWith,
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
      if (state.busy) {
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
}

@Composable
private fun SelectionActionBar(
  selectedEntries: List<FileEntry>,
  enabled: Boolean,
  onCopy: () -> Unit,
  onCut: () -> Unit,
  onRename: () -> Unit,
  onShare: () -> Unit,
  onOpenWith: () -> Unit,
) {
  val single = selectedEntries.singleOrNull()
  val canCopyCut = enabled && selectedEntries.isNotEmpty()
  val canRename = enabled && single != null
  val canShare = enabled && selectedEntries.any { !it.isDirectory }
  val canOpenWith = enabled && single != null && !single.isDirectory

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
          icon = { tint -> CopyGlyph(modifier = Modifier.size(22.dp), tint = tint) },
        )
        SelectionAction(
          label = stringResource(R.string.action_cut),
          enabled = canCopyCut,
          onClick = onCut,
          icon = { tint -> CutGlyph(modifier = Modifier.size(22.dp), tint = tint) },
        )
        SelectionAction(
          label = stringResource(R.string.action_rename),
          enabled = canRename,
          onClick = onRename,
          icon = { tint -> RenameGlyph(modifier = Modifier.size(22.dp), tint = tint) },
        )
        SelectionAction(
          label = stringResource(R.string.action_share),
          enabled = canShare,
          onClick = onShare,
          icon = { tint -> ShareGlyph(modifier = Modifier.size(22.dp), tint = tint) },
        )
        SelectionAction(
          label = stringResource(R.string.action_open_with),
          enabled = canOpenWith,
          onClick = onOpenWith,
          icon = { tint -> OpenWithGlyph(modifier = Modifier.size(22.dp), tint = tint) },
        )
      }
    }
  }
}

@Composable
private fun RowScope.SelectionAction(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  icon: @Composable (Color) -> Unit,
) {
  val tint = if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.4f)
  Column(
    modifier = Modifier
      .weight(1f)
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
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val highlight = FmTeal.copy(alpha = if (LocalFmPalette.current.isDark) 0.24f else 0.12f)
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
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = entry.name,
        fontSize = 17.sp,
        color = FmTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = if (entry.isDirectory) {
          pluralStringResource(R.plurals.items_count, entry.itemCount, entry.itemCount)
        } else {
          formatSize(entry.sizeBytes)
        },
        fontSize = 13.sp,
        color = FmTextSecondary,
      )
    }
    Spacer(Modifier.width(8.dp))
    if (selectionMode) {
      SelectionCheckGlyph(selected = selected)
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

private fun sortLabelRes(option: SortOption): Int = when (option) {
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
