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
)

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
