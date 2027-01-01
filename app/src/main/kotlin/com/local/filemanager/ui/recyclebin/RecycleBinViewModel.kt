package com.local.filemanager.ui.recyclebin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.RecycleBin
import com.local.filemanager.data.TrashEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RecycleBinUiState(
  val items: List<TrashEntry> = emptyList(),
  val loading: Boolean = true,
  val busy: Boolean = false,
  /** Ids of the rows currently selected in multi-select mode. */
  val selectedIds: Set<String> = emptySet(),
) {
  val selectedItems: List<TrashEntry>
    get() = items.filter { it.id in selectedIds }
}

class RecycleBinViewModel(private val repository: FileRepository) : ViewModel() {

  private val _state = MutableStateFlow(RecycleBinUiState())
  val state: StateFlow<RecycleBinUiState> = _state.asStateFlow()

  init {
    refresh()
  }

  fun refresh() {
    viewModelScope.launch {
      _state.update { it.copy(loading = true) }
      val entries = withContext(Dispatchers.IO) { RecycleBin.list() }
      _state.value = RecycleBinUiState(items = entries, loading = false)
    }
  }

  // ---- Selection ----

  fun selectItem(id: String) {
    val state = _state.value
    if (state.busy) return
    if (state.items.none { it.id == id }) return
    _state.update { it.copy(selectedIds = it.selectedIds + id) }
  }

  fun toggleItem(id: String) {
    val state = _state.value
    if (state.busy) return
    _state.update {
      val next = it.selectedIds.toMutableSet()
      if (!next.remove(id)) next.add(id)
      it.copy(selectedIds = next)
    }
  }

  fun clearSelection() {
    _state.update { if (it.selectedIds.isEmpty()) it else it.copy(selectedIds = emptySet()) }
  }

  // ---- Actions on the selection ----

  fun restoreSelected(onDone: (Int) -> Unit) {
    val state = _state.value
    if (state.busy) return
    val ids = state.selectedItems.map { it.id }
    if (ids.isEmpty()) return
    _state.update { it.copy(busy = true) }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        val outcome = RecycleBin.restore(ids)
        if (outcome.restoredPaths.isNotEmpty()) {
          repository.notifyFilesChanged(outcome.restoredPaths)
        }
        outcome
      }
      val updated = withContext(Dispatchers.IO) { RecycleBin.list() }
      _state.value = RecycleBinUiState(items = updated, loading = false, busy = false)
      onDone(result.restoredCount)
    }
  }

  fun deleteForeverSelected(onDone: (Int) -> Unit) {
    val state = _state.value
    if (state.busy) return
    val ids = state.selectedItems.map { it.id }
    if (ids.isEmpty()) return
    _state.update { it.copy(busy = true) }
    viewModelScope.launch {
      val count = withContext(Dispatchers.IO + NonCancellable) {
        RecycleBin.deleteForever(ids)
      }
      val updated = withContext(Dispatchers.IO) { RecycleBin.list() }
      _state.value = RecycleBinUiState(items = updated, loading = false, busy = false)
      onDone(count)
    }
  }

  fun restore(entry: TrashEntry, onDone: (Int) -> Unit) {
    if (_state.value.busy) return
    _state.update { it.copy(busy = true) }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        val outcome = RecycleBin.restore(listOf(entry.id))
        if (outcome.restoredPaths.isNotEmpty()) {
          repository.notifyFilesChanged(outcome.restoredPaths)
        }
        outcome
      }
      val updated = withContext(Dispatchers.IO) { RecycleBin.list() }
      _state.value = RecycleBinUiState(items = updated, loading = false, busy = false)
      onDone(result.restoredCount)
    }
  }

  fun deleteForever(entry: TrashEntry, onDone: (Int) -> Unit) {
    if (_state.value.busy) return
    _state.update { it.copy(busy = true) }
    viewModelScope.launch {
      val count = withContext(Dispatchers.IO + NonCancellable) {
        RecycleBin.deleteForever(listOf(entry.id))
      }
      val updated = withContext(Dispatchers.IO) { RecycleBin.list() }
      _state.value = RecycleBinUiState(items = updated, loading = false, busy = false)
      onDone(count)
    }
  }

  fun emptyAll(onDone: (Long) -> Unit) {
    if (_state.value.busy) return
    _state.update { it.copy(busy = true) }
    viewModelScope.launch {
      val freed = withContext(Dispatchers.IO + NonCancellable) { RecycleBin.empty() }
      _state.value = RecycleBinUiState(items = emptyList(), loading = false, busy = false)
      onDone(freed)
    }
  }
}
