package com.local.filemanager.ui.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.ClipboardMode
import com.local.filemanager.data.DeleteResult
import com.local.filemanager.data.FileClipboard
import com.local.filemanager.data.FileOperations
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.MediaBucket
import com.local.filemanager.data.MediaItem
import com.local.filemanager.data.MediaKind
import com.local.filemanager.data.PasteIssue
import com.local.filemanager.data.PasteResult
import com.local.filemanager.data.RecycleBin
import com.local.filemanager.data.RenameResult
import com.local.filemanager.ui.browser.DeleteDialogState
import com.local.filemanager.ui.browser.PropertiesDialogState
import com.local.filemanager.ui.browser.RenameDialogState
import com.local.filemanager.ui.browser.RenameError
import com.local.filemanager.ui.browser.SortOption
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

/** One-off feedback from media file operations, turned into a snackbar by the screen. */
sealed interface MediaEvent {
  data class ClipboardChanged(val cut: Boolean, val count: Int) : MediaEvent
  data object ClipboardCleared : MediaEvent
  data class PasteFinished(val result: PasteResult) : MediaEvent
  data class Renamed(val newName: String) : MediaEvent
  data class Deleted(val result: DeleteResult) : MediaEvent
  data object Busy : MediaEvent
}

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
  /** Ids of the items currently selected in multi-select mode. */
  val selectedIds: Set<Long> = emptySet(),
  /** Ids of the folder-buckets currently selected in multi-select mode (bucket grid). */
  val selectedBucketIds: Set<String> = emptySet(),
  /** True while a copy / cut / paste / rename / delete is running in the background. */
  val busy: Boolean = false,
  val renameDialog: RenameDialogState? = null,
  val deleteDialog: DeleteDialogState? = null,
  val propertiesDialog: PropertiesDialogState? = null,
) {
  val selectedItems: List<MediaItem>
    get() = items.filter { it.id in selectedIds }

  val selectedBuckets: List<MediaBucket>
    get() = buckets.filter { it.id in selectedBucketIds }

  val selectedCount: Int
    get() = selectedIds.size + selectedBucketIds.size

  /** Folder that the open bucket lives in, used as the paste destination. */
  val pasteDestination: File?
    get() = selectedBucket?.items?.firstNotNullOfOrNull { it.path }?.let { File(it).parentFile }
}

class MediaViewModel(
  private val repository: FileRepository,
  val kind: MediaKind,
) : ViewModel() {

  private var rawBuckets: List<MediaBucket> = emptyList()
  private var loaded = false

  private val _uiState = MutableStateFlow(MediaUiState(kind = kind))
  val uiState: StateFlow<MediaUiState> = _uiState.asStateFlow()

  private val _events = Channel<MediaEvent>(Channel.BUFFERED)
  val events = _events.receiveAsFlow()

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
      selectedIds = emptySet(),
      selectedBucketIds = emptySet(),
    )
  }

  fun closeBucket() {
    val state = _uiState.value
    if (state.selectedBucket == null) return
    _uiState.value = state.copy(
      selectedBucket = null,
      items = emptyList(),
      query = "",
      selectedIds = emptySet(),
      selectedBucketIds = emptySet(),
      buckets = sortBuckets(rawBuckets, state.sort, ""),
    )
  }

  // ---- Selection & clipboard ----

  fun selectItem(id: Long) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    if (state.items.none { it.id == id }) return
    _uiState.update { it.copy(selectedIds = it.selectedIds + id) }
  }

  fun toggleItem(id: Long) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    _uiState.update {
      val next = it.selectedIds.toMutableSet()
      if (!next.remove(id)) next.add(id)
      it.copy(selectedIds = next)
    }
  }

  fun selectBucket(id: String) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    if (state.buckets.none { it.id == id }) return
    _uiState.update { it.copy(selectedBucketIds = it.selectedBucketIds + id) }
  }

  fun toggleBucket(id: String) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    _uiState.update {
      val next = it.selectedBucketIds.toMutableSet()
      if (!next.remove(id)) next.add(id)
      it.copy(selectedBucketIds = next)
    }
  }

  fun clearSelection() {
    _uiState.update {
      if (it.selectedIds.isEmpty() && it.selectedBucketIds.isEmpty()) {
        it
      } else {
        it.copy(selectedIds = emptySet(), selectedBucketIds = emptySet())
      }
    }
  }

  /** The folder on disk that holds a bucket's items (its "folder" identity). */
  private fun bucketFolderPath(bucket: MediaBucket): String? =
    bucket.items.firstNotNullOfOrNull { it.path }?.let { File(it).parentFile?.absolutePath }

  /**
   * Resolves what the selection operates on: folder paths when buckets are
   * selected, otherwise the items' file paths.
   */
  private data class Selection(
    val paths: List<String>,
    val names: List<String>,
    val folderCount: Int,
    val fileCount: Int,
    val sizeBytes: Long,
  )

  private fun currentSelection(): Selection? {
    val state = _uiState.value
    if (state.selectedBucketIds.isNotEmpty()) {
      val buckets = state.selectedBuckets
      if (buckets.isEmpty()) return null
      val paths = buckets.mapNotNull { bucketFolderPath(it) }
      if (paths.isEmpty()) return null
      return Selection(
        paths = paths,
        names = buckets.map { it.name },
        folderCount = paths.size,
        fileCount = 0,
        sizeBytes = buckets.sumOf { it.sizeBytes },
      )
    }
    val items = state.selectedItems
    if (items.isEmpty()) return null
    val paths = items.mapNotNull { it.path }
    if (paths.isEmpty()) return null
    return Selection(
      paths = paths,
      names = items.map { it.name },
      folderCount = 0,
      fileCount = paths.size,
      sizeBytes = items.sumOf { it.sizeBytes },
    )
  }

  fun copySelected() = putSelectionOnClipboard(cut = false)

  fun cutSelected() = putSelectionOnClipboard(cut = true)

  private fun putSelectionOnClipboard(cut: Boolean) {
    val state = _uiState.value
    if (state.busy) {
      send(MediaEvent.Busy)
      return
    }
    val paths = currentSelection()?.paths ?: return
    if (cut) FileClipboard.cut(paths) else FileClipboard.copy(paths)
    _uiState.update { it.copy(selectedIds = emptySet(), selectedBucketIds = emptySet()) }
    send(MediaEvent.ClipboardChanged(cut = cut, count = paths.size))
  }

  fun clearClipboard() {
    if (_uiState.value.busy) {
      send(MediaEvent.Busy)
      return
    }
    if (!FileClipboard.state.value.isActive) return
    FileClipboard.clear()
    send(MediaEvent.ClipboardCleared)
  }

  /** Pastes the clipboard into the folder that contains the open bucket's items. */
  fun pasteHere() {
    val state = _uiState.value
    if (state.busy) {
      send(MediaEvent.Busy)
      return
    }
    val clipboard = FileClipboard.state.value
    val destination = state.pasteDestination ?: return
    if (!clipboard.isActive || clipboard.mode == null) return
    val cut = clipboard.mode == ClipboardMode.Cut
    val sources = clipboard.paths
    _uiState.update { it.copy(busy = true, selectedIds = emptySet(), selectedBucketIds = emptySet()) }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        val outcome = FileOperations.paste(sources, destination, cut)
        if (cut) {
          val finished = outcome.completedSources.toMutableSet()
          outcome.failed.filter { it.issue == PasteIssue.NotFound }.forEach { finished += it.path }
          FileClipboard.remove(finished)
        }
        if (outcome.completedDestinations.isNotEmpty()) {
          repository.notifyFilesChanged(outcome.completedDestinations)
        }
        outcome
      }
      _uiState.update { it.copy(busy = false) }
      load()
      send(MediaEvent.PasteFinished(result))
    }
  }

  // ---- Rename ----

  fun startRename(item: MediaItem) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    val path = item.path ?: return
    _uiState.update {
      it.copy(
        renameDialog = RenameDialogState(
          path = path,
          originalName = item.name,
          input = item.name,
        ),
      )
    }
  }

  /** Renames a whole folder-bucket (its directory on disk). */
  fun startRenameBucket(bucket: MediaBucket) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    val path = bucketFolderPath(bucket) ?: return
    _uiState.update {
      it.copy(
        renameDialog = RenameDialogState(
          path = path,
          originalName = bucket.name,
          input = bucket.name,
          isDirectory = true,
        ),
      )
    }
  }

  fun setRenameInput(input: String) {
    _uiState.update { state ->
      val dialog = state.renameDialog ?: return@update state
      if (dialog.busy) return@update state
      state.copy(renameDialog = dialog.copy(input = input, error = null))
    }
  }

  fun dismissRenameDialog() {
    val state = _uiState.value
    val dialog = state.renameDialog ?: return
    if (dialog.busy) return
    _uiState.update { it.copy(renameDialog = null) }
  }

  fun confirmRename() {
    val state = _uiState.value
    val dialog = state.renameDialog ?: return
    if (state.busy || dialog.busy) return
    val source = File(dialog.path)
    if (!source.exists()) {
      updateRenameError(RenameError.Failed)
      return
    }
    val newName = dialog.input.trim()
    if (newName == dialog.originalName) {
      _uiState.update { it.copy(renameDialog = null) }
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
    _uiState.update {
      it.copy(busy = true, renameDialog = dialog.copy(error = null, busy = true))
    }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO + NonCancellable) {
        FileOperations.rename(source, newName)
      }
      when (result) {
        is RenameResult.Success -> {
          repository.notifyFilesChanged(listOf(dialog.path, result.file.absolutePath))
          _uiState.update { it.copy(busy = false, renameDialog = null) }
          load()
          send(MediaEvent.Renamed(newName))
        }
        RenameResult.Unchanged -> _uiState.update { it.copy(busy = false, renameDialog = null) }
        RenameResult.InvalidName -> updateRenameError(RenameError.InvalidName)
        RenameResult.AlreadyExists -> updateRenameError(RenameError.AlreadyExists)
        RenameResult.Failed -> updateRenameError(RenameError.Failed)
      }
    }
  }

  private fun updateRenameError(error: RenameError) {
    _uiState.update { state ->
      val dialog = state.renameDialog ?: return@update state
      state.copy(busy = false, renameDialog = dialog.copy(error = error, busy = false))
    }
  }

  // ---- Delete ----

  fun startDelete() {
    val state = _uiState.value
    if (state.busy) {
      send(MediaEvent.Busy)
      return
    }
    val selection = currentSelection() ?: return
    _uiState.update {
      it.copy(
        deleteDialog = DeleteDialogState(
          paths = selection.paths,
          names = selection.names,
          folderCount = selection.folderCount,
          fileCount = selection.fileCount,
          totalSizeBytes = selection.sizeBytes,
        ),
      )
    }
  }

  fun dismissDeleteDialog() {
    if (_uiState.value.busy) return
    _uiState.update { if (it.deleteDialog == null) it else it.copy(deleteDialog = null) }
  }

  fun confirmDelete(permanently: Boolean = false) {
    val state = _uiState.value
    val dialog = state.deleteDialog ?: return
    if (state.busy) return
    val paths = dialog.paths
    _uiState.update { it.copy(busy = true, deleteDialog = null, selectedIds = emptySet(), selectedBucketIds = emptySet()) }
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
      _uiState.update { it.copy(busy = false) }
      load()
      send(MediaEvent.Deleted(result))
    }
  }

  // ---- Properties ----

  fun showProperties() {
    val state = _uiState.value
    if (state.busy) {
      send(MediaEvent.Busy)
      return
    }
    val paths = currentSelection()?.paths ?: return
    _uiState.update { it.copy(propertiesDialog = PropertiesDialogState(loading = true)) }
    viewModelScope.launch {
      val entries = withContext(Dispatchers.IO) { FileOperations.properties(paths) }
      _uiState.update { current ->
        if (current.propertiesDialog == null) {
          current
        } else {
          current.copy(propertiesDialog = PropertiesDialogState(entries = entries, loading = false))
        }
      }
    }
  }

  fun dismissPropertiesDialog() {
    _uiState.update { if (it.propertiesDialog == null) it else it.copy(propertiesDialog = null) }
  }

  // ---- Loading ----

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
          selectedIds = emptySet(),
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
        selectedIds = selected?.let { keepValidIds(state.selectedIds, it.items) } ?: emptySet(),
        selectedBucketIds = if (selected == null) {
          keepValidBucketIds(state.selectedBucketIds, buckets)
        } else {
          emptySet()
        },
      )
    }
  }

  private fun keepValidIds(ids: Set<Long>, items: List<MediaItem>): Set<Long> {
    if (ids.isEmpty()) return emptySet()
    val valid = items.mapTo(HashSet()) { it.id }
    return ids.filterTo(HashSet()) { it in valid }
  }

  private fun keepValidBucketIds(ids: Set<String>, buckets: List<MediaBucket>): Set<String> {
    if (ids.isEmpty()) return emptySet()
    val valid = buckets.mapTo(HashSet()) { it.id }
    return ids.filterTo(HashSet()) { it in valid }
  }

  private fun send(event: MediaEvent) {
    _events.trySend(event)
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
