package com.local.filemanager.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.AnalysisStats
import com.local.filemanager.data.CacheEntry
import com.local.filemanager.data.FileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AnalysisUiState(
  val loading: Boolean = true,
  val stats: AnalysisStats? = null,
  val hasAccess: Boolean = true,
)

class AnalysisViewModel(private val repository: FileRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(AnalysisUiState())
  val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

  private val _clearedEvents = MutableSharedFlow<Long>(extraBufferCapacity = 1)
  val clearedEvents: SharedFlow<Long> = _clearedEvents.asSharedFlow()

  private var loaded = false

  init {
    load(force = false)
  }

  /** Initial load, reload after permission changes, and retry if a previous scan failed. */
  fun onResume() {
    val access = repository.hasStorageAccess()
    val state = _uiState.value
    if (state.hasAccess != access || (!loaded && !state.loading)) {
      load(force = state.stats != null)
    }
  }

  fun refresh() = load(force = true)

  private fun load(force: Boolean) {
    viewModelScope.launch {
      val hasAccess = repository.hasStorageAccess()
      _uiState.value = _uiState.value.copy(loading = true, hasAccess = hasAccess)
      if (!hasAccess) {
        val storage = withContext(Dispatchers.IO) { repository.storageInfo() }
        _uiState.value = AnalysisUiState(
          loading = false,
          stats = AnalysisStats(storage = storage),
          hasAccess = false,
        )
        return@launch
      }
      val stats = withContext(Dispatchers.IO) {
        runCatching { repository.loadAnalysis(force) }.getOrNull()
      }
      loaded = stats != null
      _uiState.value = AnalysisUiState(loading = false, stats = stats, hasAccess = true)
    }
  }

  fun clearCache(entry: CacheEntry) {
    viewModelScope.launch {
      val freed = withContext(Dispatchers.IO) {
        runCatching { repository.clearCache(listOf(entry)) }.getOrDefault(0L)
      }
      _clearedEvents.tryEmit(freed)
      val stats = withContext(Dispatchers.IO) {
        runCatching { repository.loadAnalysis(force = true) }.getOrNull()
      }
      if (stats != null) {
        _uiState.value = _uiState.value.copy(stats = stats)
      }
    }
  }
}
