package com.local.filemanager.ui.newfiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.RecentFileEntry
import com.local.filemanager.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class NewFilesUiState(
  val items: List<RecentFileEntry> = emptyList(),
  val loading: Boolean = true,
)

class NewFilesViewModel(
  private val repository: FileRepository,
  private val settingsStore: SettingsStore,
) : ViewModel() {

  private val _state = MutableStateFlow(NewFilesUiState())
  val state: StateFlow<NewFilesUiState> = _state.asStateFlow()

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
}
