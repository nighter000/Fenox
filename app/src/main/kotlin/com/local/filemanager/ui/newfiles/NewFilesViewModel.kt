package com.local.filemanager.ui.newfiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.ClipboardMode
import com.local.filemanager.data.DeleteResult
import com.local.filemanager.data.FileClipboard
import com.local.filemanager.data.FileOperations
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.RecentFileEntry
import com.local.filemanager.data.RecycleBin
import com.local.filemanager.data.RenameResult
import com.local.filemanager.data.SettingsStore
import com.local.filemanager.ui.browser.DeleteDialogState
import com.local.filemanager.ui.browser.PropertiesDialogState
import com.local.filemanager.ui.browser.RenameDialogState
import com.local.filemanager.ui.browser.RenameError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** One-off feedback from New Files operations, turned into a snackbar by the screen. */
sealed interface NewFilesEvent {
  data class ClipboardChanged(val cut: Boolean, val count: Int) : NewFilesEvent
  data object ClipboardCleared : NewFilesEvent
  data class Renamed(val newName: String) : NewFilesEvent
  data class Deleted(val result: DeleteResult) : NewFilesEvent
  data object Busy : NewFilesEvent
}

data class NewFilesUiState(
  val items: List<RecentFileEntry> = emptyList(),
  val loading: Boolean = true,
  /** Ids of the rows currently selected in multi-select mode. */
  val selectedIds: Set<Long> = emptySet(),
  /** True while a copy / cut / rename / delete is running in the background. */
  val busy: Boolean = false,
  val renameDialog: RenameDialogState? = null,
  val deleteDialog: DeleteDialogState? = null,
  val propertiesDialog: PropertiesDialogState? = null,
) {
  val selectedItems: List<RecentFileEntry>
    get() = items.filter { it.id in selectedIds }
}

class NewFilesViewModel(
  private val repository: FileRepository,
  private val settingsStore: SettingsStore,
) : ViewModel() {

  private val _state = MutableStateFlow(NewFilesUiState())
  val state: StateFlow<NewFilesUiState> = _state.asStateFlow()

  private val _events = Channel<NewFilesEvent>(Channel.BUFFERED)
  val events = _events.receiveAsFlow()

  init {
    refresh()
  }

  fun refresh() {
    viewModelScope.launch {
      _state.update { it.copy(loading = true) }
      val entries = withContext(Dispatchers.IO) { repository.loadNewFiles() }
      _state.value = NewFilesUiState(items = entries, loading = false)
    }
  }

  /**
   * Clears the New Files list by recording the current timestamp in preferences.
   * Does not delete any actual files from device storage.
   */
  fun clearList() {
    settingsStore.clearNewFiles()
    _state.value = NewFilesUiState(items = emptyList(), loading = false)
  }

  // ---- Selection & clipboard ----

  fun selectItem(id: Long) {
    val state = _state.value
    if (state.busy || state.renameDialog != null) return
    if (state.items.none { it.id == id }) return
    _state.update { it.copy(selectedIds = it.selectedIds + id) }
  }

  fun toggleItem(id: Long) {
    val state = _state.value
    if (state.busy || state.renameDialog != null) return
    _state.update {
      val next = it.selectedIds.toMutableSet()
      if (!next.remove(id)) next.add(id)
      it.copy(selectedIds = next)
    }
  }

  fun clearSelection() {
    _state.update { if (it.selectedIds.isEmpty()) it else it.copy(selectedIds = emptySet()) }
  }

  fun copySelected() = putSelectionOnClipboard(cut = false)

  fun cutSelected() = putSelectionOnClipboard(cut = true)

  private fun putSelectionOnClipboard(cut: Boolean) {
    val state = _state.value
    if (state.busy) {
      send(NewFilesEvent.Busy)
      return
    }
    val paths = state.selectedItems.mapNotNull { it.path }.filter { File(it).exists() }
    if (paths.isEmpty()) return
    if (cut) FileClipboard.cut(paths) else FileClipboard.copy(paths)
    _state.update { it.copy(selectedIds = emptySet()) }
    send(NewFilesEvent.ClipboardChanged(cut = cut, count = paths.size))
  }

  fun clearClipboard() {
    if (_state.value.busy) {
      send(NewFilesEvent.Busy)
      return
    }
    if (!FileClipboard.state.value.isActive) return
    FileClipboard.clear()
    send(NewFilesEvent.ClipboardCleared)
  }

  // ---- Rename ----

  fun startRename(entry: RecentFileEntry) {
    val state = _state.value
    if (state.busy || state.renameDialog != null) return
    val path = entry.path ?: return
    _state.update {
      it.copy(
        renameDialog = RenameDialogState(
          path = path,
          originalName = entry.name,
          input = entry.name,
        ),
      )
    }
  }

  fun setRenameInput(input: String) {
    _state.update { state ->
      val dialog = state.renameDialog ?: return@update state
      if (dialog.busy) return@update state
      state.copy(renameDialog = dialog.copy(input = input, error = null))
    }
  }

  fun dismissRenameDialog() {
    val state = _state.value
    val dialog = state.renameDialog ?: return
    if (dialog.busy) return
    _state.update { it.copy(renameDialog = null) }
  }

  fun confirmRename() {
    val state = _state.value
    val dialog = state.renameDialog ?: return
    if (state.busy || dialog.busy) return
    val source = File(dialog.path)
    if (!source.exists()) {
      updateRenameError(RenameError.Failed)
      return
    }
    val newName = dialog.input.trim()
    if (newName == dialog.originalName) {
      _state.update { it.copy(renameDialog = null) }
      return
    }
    if (!FileOperations.isValidName(newName)) {
      updateRenameError(RenameError.InvalidName)
      return
    }
    if (File(source.parentFile, newName).exists()) {
      updateRenameError(RenameError.AlreadyExists)
      return
    }
    _state.update {
      it.copy(busy = true, renameDialog = dialog.copy(error = null, busy = true))
    }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        FileOperations.rename(source, newName)
      }
      when (result) {
        is RenameResult.Success -> {
          repository.notifyFilesChanged(listOf(dialog.path, result.file.absolutePath))
          _state.update { it.copy(busy = false, renameDialog = null) }
          refresh()
          send(NewFilesEvent.Renamed(newName))
        }
        RenameResult.Unchanged -> _state.update { it.copy(busy = false, renameDialog = null) }
        RenameResult.InvalidName -> updateRenameError(RenameError.InvalidName)
        RenameResult.AlreadyExists -> updateRenameError(RenameError.AlreadyExists)
        RenameResult.Failed -> updateRenameError(RenameError.Failed)
      }
    }
  }

  private fun updateRenameError(error: RenameError) {
    _state.update { state ->
      val dialog = state.renameDialog ?: return@update state
      state.copy(busy = false, renameDialog = dialog.copy(error = error, busy = false))
    }
  }

  // ---- Delete ----

  fun startDelete() {
    val state = _state.value
    if (state.busy) {
      send(NewFilesEvent.Busy)
      return
    }
    val entries = state.selectedItems
    if (entries.isEmpty()) return
    val paths = entries.mapNotNull { it.path }
    if (paths.isEmpty()) return
    _state.update {
      it.copy(
        deleteDialog = DeleteDialogState(
          paths = paths,
          names = entries.mapNotNull { it.path?.let { path -> it.name } },
          fileCount = paths.size,
          totalSizeBytes = entries.sumOf { it.sizeBytes },
        ),
      )
    }
  }

  fun dismissDeleteDialog() {
    if (_state.value.busy) return
    _state.update { if (it.deleteDialog == null) it else it.copy(deleteDialog = null) }
  }

  fun confirmDelete(permanently: Boolean = false) {
    val state = _state.value
    val dialog = state.deleteDialog ?: return
    if (state.busy) return
    val paths = dialog.paths
    _state.update { it.copy(busy = true, deleteDialog = null, selectedIds = emptySet()) }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        val outcome = if (permanently) {
          FileOperations.delete(paths)
        } else {
          RecycleBin.moveToTrash(paths)
        }
        if (outcome.deletedPaths.isNotEmpty()) {
          FileClipboard.prune(outcome.deletedPaths)
          repository.notifyFilesChanged(outcome.deletedPaths)
        }
        outcome
      }
      _state.update { it.copy(busy = false) }
      refresh()
      send(NewFilesEvent.Deleted(result))
    }
  }

  // ---- Properties ----

  fun showProperties() {
    val state = _state.value
    if (state.busy) {
      send(NewFilesEvent.Busy)
      return
    }
    val paths = state.selectedItems.mapNotNull { it.path }.filter { File(it).exists() }
    if (paths.isEmpty()) return
    _state.update { it.copy(propertiesDialog = PropertiesDialogState(loading = true)) }
    viewModelScope.launch {
      val entries = withContext(Dispatchers.IO) { FileOperations.properties(paths) }
      _state.update { current ->
        if (current.propertiesDialog == null) {
          current
        } else {
          current.copy(propertiesDialog = PropertiesDialogState(entries = entries, loading = false))
        }
      }
    }
  }

  fun dismissPropertiesDialog() {
    _state.update { if (it.propertiesDialog == null) it else it.copy(propertiesDialog = null) }
  }

  private fun send(event: NewFilesEvent) {
    _events.trySend(event)
  }
}
