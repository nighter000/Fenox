package com.local.filemanager.ui.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.MediaBucket
import com.local.filemanager.data.MediaItem
import com.local.filemanager.data.MediaKind
import com.local.filemanager.ui.browser.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MediaUiState(
  val kind: MediaKind,
  val loading: Boolean = true,
  val hasAccess: Boolean = true,
  /** Buckets after sorting & search filtering. */
  val buckets: List<MediaBucket> = emptyList(),
  val selectedBucket: MediaBucket? = null,
  /** Items of [selectedBucket] after sorting & search filtering. */
  val items: List<MediaItem> = emptyList(),
  val query: String = "",
  val sort: SortOption = SortOption.DateNewest,
)

class MediaViewModel(
  private val repository: FileRepository,
  val kind: MediaKind,
) : ViewModel() {

  private var rawBuckets: List<MediaBucket> = emptyList()
  private var loaded = false

  private val _uiState = MutableStateFlow(MediaUiState(kind = kind))
  val uiState: StateFlow<MediaUiState> = _uiState.asStateFlow()

  init {
    load()
  }

  /** Reload when storage access changed (e.g. granted on the Home screen) or a previous load failed. */
  fun onResume() {
    val access = repository.hasStorageAccess()
    val state = _uiState.value
    if (state.hasAccess != access || (!loaded && !state.loading)) {
      load()
    }
  }

  fun refresh() = load()

  fun setQuery(query: String) {
    val state = _uiState.value
    _uiState.value = state.copy(
      query = query,
      buckets = sortBuckets(rawBuckets, state.sort, query),
      items = state.selectedBucket?.let { sortItems(it.items, state.sort, query) } ?: emptyList(),
    )
  }

  fun setSort(sort: SortOption) {
    val state = _uiState.value
    _uiState.value = state.copy(
      sort = sort,
      buckets = sortBuckets(rawBuckets, sort, state.query),
      items = state.selectedBucket?.let { sortItems(it.items, sort, state.query) } ?: emptyList(),
    )
  }

  fun openBucket(bucketId: String) {
    val bucket = rawBuckets.firstOrNull { it.id == bucketId } ?: return
    val state = _uiState.value
    _uiState.value = state.copy(
      selectedBucket = bucket,
      items = sortItems(bucket.items, state.sort, state.query),
    )
  }

  fun closeBucket() {
    val state = _uiState.value
    if (state.selectedBucket == null) return
    _uiState.value = state.copy(
      selectedBucket = null,
      items = emptyList(),
      query = "",
      buckets = sortBuckets(rawBuckets, state.sort, ""),
    )
  }

  private fun load() {
    viewModelScope.launch {
      val hasAccess = repository.hasStorageAccess()
      _uiState.value = _uiState.value.copy(loading = true, hasAccess = hasAccess)
      if (!hasAccess) {
        rawBuckets = emptyList()
        _uiState.value = _uiState.value.copy(
          loading = false,
          buckets = emptyList(),
          selectedBucket = null,
          items = emptyList(),
        )
        return@launch
      }
      val buckets = withContext(Dispatchers.IO) {
        runCatching { repository.loadMediaBuckets(kind) }.getOrDefault(emptyList())
      }
      rawBuckets = buckets
      loaded = true
      val state = _uiState.value
      val selected = state.selectedBucket?.let { old -> buckets.firstOrNull { it.id == old.id } }
      _uiState.value = state.copy(
        loading = false,
        hasAccess = true,
        selectedBucket = selected,
        buckets = sortBuckets(buckets, state.sort, state.query),
        items = selected?.let { sortItems(it.items, state.sort, state.query) } ?: emptyList(),
      )
    }
  }

  private fun sortBuckets(buckets: List<MediaBucket>, sort: SortOption, query: String): List<MediaBucket> {
    val needle = query.trim()
    val filtered = if (needle.isEmpty()) buckets else buckets.filter { it.name.contains(needle, ignoreCase = true) }
    val byName = Comparator<MediaBucket> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
    val comparator: Comparator<MediaBucket> = when (sort) {
      SortOption.NameAsc -> byName
      SortOption.NameDesc -> byName.reversed()
      SortOption.DateNewest -> compareByDescending { it.latestModified }
      SortOption.DateOldest -> compareBy { it.latestModified }
      SortOption.SizeLargest -> compareByDescending { it.sizeBytes }
      SortOption.SizeSmallest -> compareBy { it.sizeBytes }
      SortOption.CountMost -> compareByDescending { it.count }
      SortOption.CountLeast -> compareBy { it.count }
    }
    return filtered.sortedWith(comparator.then(byName))
  }

  private fun sortItems(items: List<MediaItem>, sort: SortOption, query: String): List<MediaItem> {
    val needle = query.trim()
    val filtered = if (needle.isEmpty()) items else items.filter { it.name.contains(needle, ignoreCase = true) }
    val byName = Comparator<MediaItem> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
    val comparator: Comparator<MediaItem> = when (sort) {
      SortOption.NameAsc -> byName
      SortOption.NameDesc -> byName.reversed()
      SortOption.DateNewest -> compareByDescending { it.dateModified }
      SortOption.DateOldest -> compareBy { it.dateModified }
      SortOption.SizeLargest -> compareByDescending { it.sizeBytes }
      SortOption.SizeSmallest -> compareBy { it.sizeBytes }
      SortOption.CountMost, SortOption.CountLeast -> compareByDescending { it.dateModified }
    }
    return filtered.sortedWith(comparator.then(byName))
  }
}
