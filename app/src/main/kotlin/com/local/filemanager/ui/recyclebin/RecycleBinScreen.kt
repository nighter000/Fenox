package com.local.filemanager.ui.recyclebin

import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.local.filemanager.data.TrashEntry
import com.local.filemanager.data.formatDate
import com.local.filemanager.data.formatSize
import com.local.filemanager.ui.common.SelectionAction
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.FolderRowIcon
import com.local.filemanager.ui.icons.HomeBreadcrumbIcon
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.RecycleBinIcon
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAccentRed
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBreadcrumbBg
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmChipBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun RecycleBinScreen(
  viewModel: RecycleBinViewModel,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

  RecycleBinContent(
    state = state,
    snackbarHostState = snackbarHostState,
    onBack = {
      if (state.selectedIds.isNotEmpty()) viewModel.clearSelection() else onBack()
    },
    onNavigateHome = onNavigateHome,
    onRefresh = { viewModel.refresh() },
    onRestore = { entry ->
      viewModel.restore(entry) { count ->
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.recycle_bin_restored, count))
        }
      }
    },
    onDeleteForever = { entry ->
      viewModel.deleteForever(entry) { count ->
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.recycle_bin_deleted_forever, count))
        }
      }
    },
    onRestoreSelected = {
      viewModel.restoreSelected { count ->
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.recycle_bin_restored, count))
        }
      }
    },
    onDeleteForeverSelected = {
      viewModel.deleteForeverSelected { count ->
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.recycle_bin_deleted_forever, count))
        }
      }
    },
    onSelectItem = { viewModel.selectItem(it) },
    onToggleItem = { viewModel.toggleItem(it) },
    onClearSelection = { viewModel.clearSelection() },
    onEmptyAll = {
      viewModel.emptyAll { freed ->
        scope.launch {
          snackbarHostState.showSnackbar(
            context.getString(R.string.recycle_bin_emptied, formatSize(freed))
          )
        }
      }
    },
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecycleBinContent(
  state: RecycleBinUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  onRefresh: () -> Unit,
  onRestore: (TrashEntry) -> Unit,
  onDeleteForever: (TrashEntry) -> Unit,
  onRestoreSelected: () -> Unit = {},
  onDeleteForeverSelected: () -> Unit = {},
  onSelectItem: (String) -> Unit = {},
  onToggleItem: (String) -> Unit = {},
  onClearSelection: () -> Unit = {},
  onEmptyAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  var confirmEmpty by remember { mutableStateOf(false) }
  var confirmItemDelete by remember { mutableStateOf<TrashEntry?>(null) }
  val selectionMode = state.selectedIds.isNotEmpty()
  val selectedItems = state.selectedItems

  BackHandler(enabled = selectionMode) { onClearSelection() }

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
              text = stringResource(R.string.cat_recycle_bin),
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
                text = { Text(stringResource(R.string.recycle_bin_empty_btn)) },
                enabled = state.items.isNotEmpty() && !state.busy,
                onClick = {
                  menuExpanded = false
                  confirmEmpty = true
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
                label = stringResource(R.string.recycle_bin_restore),
                enabled = !state.busy && selectedItems.isNotEmpty(),
                onClick = onRestoreSelected,
                modifier = Modifier.weight(1f),
              ) { tint ->
                Icon(
                  painter = painterResource(R.drawable.ic_my_restore),
                  contentDescription = null,
                  tint = tint,
                  modifier = Modifier.size(22.dp),
                )
              }
              SelectionAction(
                label = stringResource(R.string.recycle_bin_delete_forever),
                enabled = !state.busy && selectedItems.isNotEmpty(),
                onClick = onDeleteForeverSelected,
                modifier = Modifier.weight(1f),
              ) { tint ->
                Icon(
                  painter = painterResource(R.drawable.ic_my_recycle_bin),
                  contentDescription = null,
                  tint = tint,
                  modifier = Modifier.size(21.dp),
                )
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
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
        Icon(
          painter = painterResource(R.drawable.ic_my_recycle_bin),
          contentDescription = null,
          tint = FmTextSecondary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.weight(1f))
        val canEmpty = state.items.isNotEmpty() && !state.busy
        Surface(
          onClick = { confirmEmpty = true },
          enabled = canEmpty,
          shape = RoundedCornerShape(3.dp),
          color = FmChipBg.copy(alpha = if (canEmpty) 1f else 0.55f),
          border = BorderStroke(1.dp, FmChipBorder.copy(alpha = if (canEmpty) 1f else 0.5f)),
        ) {
          Text(
            text = stringResource(R.string.recycle_bin_empty_btn),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
            color = FmTextPrimary.copy(alpha = if (canEmpty) 1f else 0.45f),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }
      HorizontalDivider(color = FmDivider)

      when {
        state.loading && state.items.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = FmTeal, strokeWidth = 3.dp)
          }
        }
        state.items.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              RecycleBinIcon(modifier = Modifier.size(56.dp), hasItems = false)
              Spacer(Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.recycle_bin_empty_state),
                fontSize = 15.sp,
                color = FmTextSecondary,
              )
            }
          }
        }
        else -> {
          val rootPath = remember { Environment.getExternalStorageDirectory().absolutePath }
          LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.items, key = { it.id }) { entry ->
              TrashItemRow(
                entry = entry,
                rootPath = rootPath,
                enabled = !state.busy,
                selected = entry.id in state.selectedIds,
                onClick = { if (selectionMode) onToggleItem(entry.id) else onRestore(entry) },
                onRestore = { onRestore(entry) },
                onLongClick = { onSelectItem(entry.id) },
                onDeleteForever = { confirmItemDelete = entry },
              )
              HorizontalDivider(color = FmDivider)
            }
          }
        }
      }
    }
  }

  if (confirmEmpty) {
    AlertDialog(
      onDismissRequest = { confirmEmpty = false },
      containerColor = FmCardBg,
      titleContentColor = FmTextPrimary,
      textContentColor = FmTextSecondary,
      shape = RoundedCornerShape(8.dp),
      title = {
        Text(
          text = stringResource(R.string.recycle_bin_empty_confirm_title),
          fontSize = 19.sp,
          fontWeight = FontWeight.SemiBold,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.recycle_bin_empty_confirm_message, state.items.size),
          fontSize = 14.5.sp,
          lineHeight = 20.sp,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            confirmEmpty = false
            onEmptyAll()
          },
        ) {
          Text(
            text = stringResource(R.string.recycle_bin_empty_btn),
            color = FmAccentRed,
            fontWeight = FontWeight.SemiBold,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmEmpty = false }) {
          Text(stringResource(R.string.delete_cancel), color = FmTextSecondary)
        }
      },
    )
  }

  confirmItemDelete?.let { entry ->
    AlertDialog(
      onDismissRequest = { confirmItemDelete = null },
      containerColor = FmCardBg,
      titleContentColor = FmTextPrimary,
      textContentColor = FmTextSecondary,
      shape = RoundedCornerShape(8.dp),
      title = {
        Text(
          text = stringResource(R.string.recycle_bin_item_confirm_title),
          fontSize = 19.sp,
          fontWeight = FontWeight.SemiBold,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.recycle_bin_item_confirm_message, entry.name),
          fontSize = 14.5.sp,
          lineHeight = 20.sp,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            confirmItemDelete = null
            onDeleteForever(entry)
          },
        ) {
          Text(
            text = stringResource(R.string.delete_ok),
            color = FmAccentRed,
            fontWeight = FontWeight.SemiBold,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmItemDelete = null }) {
          Text(stringResource(R.string.delete_cancel), color = FmTextSecondary)
        }
      },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrashItemRow(
  entry: TrashEntry,
  rootPath: String,
  enabled: Boolean,
  selected: Boolean = false,
  onClick: () -> Unit,
  onRestore: () -> Unit,
  onLongClick: (() -> Unit)? = null,
  onDeleteForever: () -> Unit,
) {
  val parentPath = File(entry.originalPath).parent?.removePrefix(rootPath)?.ifEmpty { "/" } ?: "/"
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(if (selected) FmTeal.copy(alpha = 0.12f) else Color.Transparent)
      .combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick)
      .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (entry.isDirectory) {
      FolderRowIcon(modifier = Modifier.size(42.dp))
    } else {
      FileRowIcon(modifier = Modifier.size(42.dp), kind = fileKindFor(entry.name))
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = entry.name,
        fontSize = 15.5.sp,
        color = FmTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.recycle_bin_original_location, parentPath),
        fontSize = 12.sp,
        color = FmTextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(1.dp))
      Row(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = formatSize(entry.sizeBytes),
          fontSize = 12.sp,
          color = FmTextSecondary,
        )
        if (entry.deletedAtMs > 0L) {
          Spacer(Modifier.width(10.dp))
          Text(
            text = formatDate(entry.deletedAtMs),
            fontSize = 12.sp,
            color = FmTextSecondary,
          )
        }
      }
    }
    IconButton(onClick = onRestore, enabled = enabled) {
      Icon(
        painter = painterResource(R.drawable.ic_my_restore),
        contentDescription = stringResource(R.string.recycle_bin_restore),
        tint = FmTeal,
        modifier = Modifier.size(22.dp),
      )
    }
    IconButton(onClick = onDeleteForever, enabled = enabled) {
      Icon(
        painter = painterResource(R.drawable.ic_my_recycle_bin),
        contentDescription = stringResource(R.string.recycle_bin_delete_forever),
        tint = FmAccentRed,
        modifier = Modifier.size(21.dp),
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun RecycleBinScreenDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    RecycleBinContent(
      state = RecycleBinUiState(
        loading = false,
        items = listOf(
          TrashEntry("1", "old_photo.jpg", "/storage/emulated/0/DCIM/Camera/old_photo.jpg", "", false, 200_704L, 1798569600000L),
          TrashEntry("2", "Notes", "/storage/emulated/0/Documents/Notes", "", true, 14_336L, 1798560000000L),
        ),
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onRefresh = {},
      onRestore = {},
      onDeleteForever = {},
      onEmptyAll = {},
    )
  }
}
