package com.local.filemanager.ui.browser

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.local.filemanager.data.ClipboardMode
import com.local.filemanager.data.CompressOutcome
import com.local.filemanager.data.DeleteResult
import com.local.filemanager.data.EntryProperties
import com.local.filemanager.data.FileClipboard
import com.local.filemanager.data.FileEntry
import com.local.filemanager.data.FileOperations
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.PasteIssue
import com.local.filemanager.data.PasteResult
import com.local.filemanager.data.RecycleBin
import com.local.filemanager.data.RenameResult
import com.local.filemanager.data.StorageInfo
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

enum class SortOption { NameAsc, NameDesc, DateNewest, DateOldest, SizeLargest, SizeSmallest, CountMost, CountLeast }

data class BrowserSegment(val name: String, val path: String)

enum class RenameError { InvalidName, AlreadyExists, Failed }

data class RenameDialogState(
  val path: String,
  val originalName: String,
  val input: String,
  val isDirectory: Boolean = false,
  val error: RenameError? = null,
  val busy: Boolean = false,
)

/** Pending "New folder" / "New file" dialog state. */
data class CreateDialogState(
  val isDirectory: Boolean,
  val input: String = "",
  val error: RenameError? = null,
  val busy: Boolean = false,
)

/** Pending delete confirmation; [names] lines up with [paths]. */
data class DeleteDialogState(
  val paths: List<String>,
  val names: List<String>,
  val folderCount: Int = 0,
  val fileCount: Int = 0,
  val totalSizeBytes: Long = 0L,
) {
  /** Set when exactly one item is being deleted, so the dialog can name it. */
  val singleName: String? get() = if (paths.size == 1) names.firstOrNull() else null
}

/** Contents of the Properties dialog; [entries] is empty while sizes are still being measured. */
data class PropertiesDialogState(
  val entries: List<EntryProperties> = emptyList(),
  val loading: Boolean = true,
)

/** One-off feedback from file operations, turned into a snackbar by the screen. */
sealed interface BrowserEvent {
  data class ClipboardChanged(val cut: Boolean, val count: Int) : BrowserEvent
  data object ClipboardCleared : BrowserEvent
  data class PasteFinished(val result: PasteResult) : BrowserEvent
  data class Renamed(val newName: String) : BrowserEvent
  data class Created(val name: String, val isDirectory: Boolean) : BrowserEvent
  data class Deleted(val result: DeleteResult, val permanently: Boolean = false) : BrowserEvent
  data class Compressed(val outcome: CompressOutcome) : BrowserEvent
  data object Busy : BrowserEvent
}

data class BrowserUiState(
  val path: String = "",
  val isRoot: Boolean = true,
  val folderName: String = "",
  val segments: List<BrowserSegment> = emptyList(),
  val entries: List<FileEntry> = emptyList(),
  val storage: StorageInfo = StorageInfo(0L, 0L, 0L),
  val loading: Boolean = true,
  val error: String? = null,
  val query: String = "",
  val sort: SortOption = SortOption.NameAsc,
  val hasAccess: Boolean = true,
  /** Paths of the rows currently selected in multi-select mode. */
  val selectedPaths: Set<String> = emptySet(),
  /** True while a copy / cut / paste / rename / delete / compress is running in the background. */
  val busy: Boolean = false,
  val renameDialog: RenameDialogState? = null,
  val createDialog: CreateDialogState? = null,
  val deleteDialog: DeleteDialogState? = null,
  val propertiesDialog: PropertiesDialogState? = null,
  /** In-place folder storage analysis mode (triggered from the 3-dots Analyze action). */
  val analyzeMode: Boolean = false,
  val analyzing: Boolean = false,
  val analyzedSizes: Map<String, Long> = emptyMap(),
  val analyzedMaxBytes: Long = 0L,
  val analyzedTotalBytes: Long = 0L,
) {
  val selectedEntries: List<FileEntry>
    get() = entries.filter { it.path in selectedPaths }
}

class BrowserViewModel(
  private val repository: FileRepository,
  startPath: String?,
  startInAnalyzeMode: Boolean = false,
) : ViewModel() {

  private val rootPath: String = repository.root.absolutePath
  private val currentPath: String =
    if (startPath != null && startPath.startsWith(rootPath)) startPath else rootPath

  private var rawEntries: List<FileEntry> = emptyList()
  private var analyzeJob: kotlinx.coroutines.Job? = null

  private val _uiState = MutableStateFlow(
    BrowserUiState(path = currentPath, analyzeMode = startInAnalyzeMode)
  )
  val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

  private val _events = Channel<BrowserEvent>(Channel.BUFFERED)
  val events = _events.receiveAsFlow()

  init {
    load()
  }

  fun refresh() = load(showLoading = false)

  fun setQuery(query: String) {
    _uiState.update { state ->
      state.copy(
        query = query,
        entries = sortAndFilter(rawEntries, query, state.sort, state.analyzeMode, state.analyzedSizes),
      )
    }
  }

  fun setSort(sort: SortOption) {
    _uiState.update { state ->
      state.copy(
        sort = sort,
        entries = sortAndFilter(rawEntries, state.query, sort, state.analyzeMode, state.analyzedSizes),
      )
    }
  }

  /** Toggles in-place folder size analysis (recursive subfolder sizes + proportional bars). */
  fun toggleAnalyzeMode() {
    val next = !_uiState.value.analyzeMode
    if (!next) {
      analyzeJob?.cancel()
      analyzeJob = null
      _uiState.update { state ->
        state.copy(
          analyzeMode = false,
          analyzing = false,
          analyzedSizes = emptyMap(),
          analyzedMaxBytes = 0L,
          analyzedTotalBytes = 0L,
          entries = sortAndFilter(rawEntries, state.query, state.sort, false, emptyMap()),
        )
      }
      return
    }
    _uiState.update { it.copy(analyzeMode = true) }
    runAnalysis(rawEntries)
  }

  private fun runAnalysis(entries: List<FileEntry>) {
    analyzeJob?.cancel()
    if (entries.isEmpty()) {
      _uiState.update {
        it.copy(analyzing = false, analyzedSizes = emptyMap(), analyzedMaxBytes = 0L, analyzedTotalBytes = 0L)
      }
      return
    }
    _uiState.update { it.copy(analyzing = true) }
    analyzeJob = viewModelScope.launch {
      val sizes = HashMap<String, Long>(entries.size)
      // Seed files immediately so they appear right away before folders finish scanning.
      for (entry in entries) {
        if (!entry.isDirectory) sizes[entry.path] = entry.sizeBytes.coerceAtLeast(0L)
      }
      val computed = withContext(Dispatchers.IO) {
        val result = HashMap<String, Long>(sizes)
        for (entry in entries) {
          if (entry.isDirectory) {
            result[entry.path] = directorySize(File(entry.path))
          }
        }
        result
      }
      val total = computed.values.sum()
      val max = computed.values.maxOrNull() ?: 0L
      _uiState.update { state ->
        if (!state.analyzeMode) return@update state
        state.copy(
          analyzing = false,
          analyzedSizes = computed,
          analyzedTotalBytes = total,
          analyzedMaxBytes = max,
          entries = sortAndFilter(rawEntries, state.query, state.sort, true, computed),
        )
      }
    }
  }

  private fun directorySize(dir: File): Long {
    var total = 0L
    val stack = ArrayDeque<File>()
    stack.addLast(dir)
    while (stack.isNotEmpty()) {
      val current = stack.removeLast()
      val children = try {
        current.listFiles()
      } catch (_: SecurityException) {
        null
      } ?: continue
      for (child in children) {
        try {
          if (child.isDirectory) {
            stack.addLast(child)
          } else {
            total += child.length().coerceAtLeast(0L)
          }
        } catch (_: SecurityException) {
          // Skip unreadable entries.
        }
      }
    }
    return total
  }

  // ---- Selection & clipboard ----

  fun selectEntry(path: String) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    if (rawEntries.none { it.path == path }) return
    _uiState.update { it.copy(selectedPaths = it.selectedPaths + path) }
  }

  fun toggleEntry(path: String) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    _uiState.update {
      val next = it.selectedPaths.toMutableSet()
      if (!next.remove(path)) next.add(path)
      it.copy(selectedPaths = next)
    }
  }

  fun clearSelection() {
    _uiState.update { if (it.selectedPaths.isEmpty()) it else it.copy(selectedPaths = emptySet()) }
  }

  fun copySelected() = putSelectionOnClipboard(cut = false)

  fun cutSelected() = putSelectionOnClipboard(cut = true)

  private fun putSelectionOnClipboard(cut: Boolean) {
    val state = _uiState.value
    if (state.busy) {
      send(BrowserEvent.Busy)
      return
    }
    val entries = rawEntries.filter { it.path in state.selectedPaths }
    if (entries.isEmpty()) return
    val paths = entries.map { it.path }
    if (cut) FileClipboard.cut(paths) else FileClipboard.copy(paths)
    _uiState.update { it.copy(selectedPaths = emptySet()) }
    send(BrowserEvent.ClipboardChanged(cut = cut, count = paths.size))
  }

  fun clearClipboard() {
    if (_uiState.value.busy) {
      send(BrowserEvent.Busy)
      return
    }
    if (!FileClipboard.state.value.isActive) return
    FileClipboard.clear()
    send(BrowserEvent.ClipboardCleared)
  }

  /** Pastes the clipboard into the folder currently shown by this screen. */
  fun pasteHere() {
    val state = _uiState.value
    if (state.busy) {
      send(BrowserEvent.Busy)
      return
    }
    val clipboard = FileClipboard.state.value
    if (!clipboard.isActive || clipboard.mode == null) return
    val cut = clipboard.mode == ClipboardMode.Cut
    val sources = clipboard.paths
    val destination = File(currentPath)
    _uiState.update { it.copy(busy = true, selectedPaths = emptySet()) }
    viewModelScope.launch {
      // Runs to completion even if the user leaves this folder mid-paste.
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
      reload(showLoading = false)
      send(BrowserEvent.PasteFinished(result))
    }
  }

  // ---- Rename ----

  fun startRename(entry: FileEntry) {
    val state = _uiState.value
    if (state.busy || state.renameDialog != null) return
    _uiState.update {
      it.copy(
        renameDialog = RenameDialogState(
          path = entry.path,
          originalName = entry.name,
          input = entry.name,
          isDirectory = entry.isDirectory,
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
          // Scan both paths so MediaStore forgets the old name as well as learning the new one.
          repository.notifyFilesChanged(listOf(dialog.path, result.file.absolutePath))
          _uiState.update { it.copy(busy = false, renameDialog = null) }
          reload(showLoading = false)
          send(BrowserEvent.Renamed(newName))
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

  // ---- Create folder / file ----

  fun startCreate(isDirectory: Boolean) {
    val state = _uiState.value
    if (state.busy || state.createDialog != null) return
    _uiState.update { it.copy(createDialog = CreateDialogState(isDirectory = isDirectory)) }
  }

  fun setCreateInput(input: String) {
    _uiState.update { state ->
      val dialog = state.createDialog ?: return@update state
      if (dialog.busy) return@update state
      state.copy(createDialog = dialog.copy(input = input, error = null))
    }
  }

  fun dismissCreateDialog() {
    val dialog = _uiState.value.createDialog ?: return
    if (dialog.busy) return
    _uiState.update { it.copy(createDialog = null) }
  }

  fun confirmCreate() {
    val state = _uiState.value
    val dialog = state.createDialog ?: return
    if (state.busy || dialog.busy) return
    val name = dialog.input.trim()
    if (!FileOperations.isValidName(name)) {
      updateCreateError(RenameError.InvalidName)
      return
    }
    val target = File(currentPath, name)
    if (target.exists()) {
      updateCreateError(RenameError.AlreadyExists)
      return
    }
    _uiState.update {
      it.copy(busy = true, createDialog = dialog.copy(error = null, busy = true))
    }
    viewModelScope.launch {
      val created = withContext(Dispatchers.IO + NonCancellable) {
        runCatching {
          val ok = if (dialog.isDirectory) target.mkdir() else target.createNewFile()
          if (ok) repository.notifyFilesChanged(listOf(target.absolutePath))
          ok
        }.getOrDefault(false)
      }
      if (created) {
        _uiState.update { it.copy(busy = false, createDialog = null) }
        reload(showLoading = false)
        send(BrowserEvent.Created(name = name, isDirectory = dialog.isDirectory))
      } else {
        updateCreateError(RenameError.Failed)
      }
    }
  }

  private fun updateCreateError(error: RenameError) {
    _uiState.update { state ->
      val dialog = state.createDialog ?: return@update state
      state.copy(busy = false, createDialog = dialog.copy(error = error, busy = false))
    }
  }

  // ---- Delete / Compress / Properties ----

  fun startDelete() {
    val state = _uiState.value
    if (state.busy) {
      send(BrowserEvent.Busy)
      return
    }
    val entries = rawEntries.filter { it.path in state.selectedPaths }
    if (entries.isEmpty()) return
    val paths = entries.map { it.path }
    val initialFolders = entries.count { it.isDirectory }
    val initialFiles = entries.count { !it.isDirectory }
    val initialSize = entries.sumOf { it.sizeBytes }
    _uiState.update {
      it.copy(
        deleteDialog = DeleteDialogState(
          paths = paths,
          names = entries.map { entry -> entry.name },
          folderCount = initialFolders,
          fileCount = initialFiles,
          totalSizeBytes = initialSize,
        ),
      )
    }
    // If any folder is selected, refine recursive counts and size in the background.
    if (initialFolders > 0) {
      viewModelScope.launch {
        val props = withContext(Dispatchers.IO) { FileOperations.properties(paths) }
        val folders = props.sumOf { if (it.isDirectory) 1 + it.folderCount else 0 }
        val files = props.sumOf { if (it.isDirectory) it.fileCount else 1 }
        val size = props.sumOf { it.sizeBytes }
        _uiState.update { current ->
          val dlg = current.deleteDialog ?: return@update current
          if (dlg.paths != paths) return@update current
          current.copy(
            deleteDialog = dlg.copy(
              folderCount = folders,
              fileCount = files,
              totalSizeBytes = size,
            ),
          )
        }
      }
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
    _uiState.update { it.copy(busy = true, deleteDialog = null, selectedPaths = emptySet()) }
    viewModelScope.launch {
      // Runs to completion even if the user leaves this folder mid-delete.
      val result = withContext(Dispatchers.IO + NonCancellable) {
        val outcome = if (permanently) {
          FileOperations.delete(paths)
        } else {
          RecycleBin.moveToTrash(paths)
        }
        if (outcome.deletedPaths.isNotEmpty()) {
          FileClipboard.prune(outcome.deletedPaths)
          // Rescan the folder too so MediaStore drops rows for deleted/trashed items.
          repository.notifyFilesChanged(outcome.deletedPaths + currentPath)
        }
        outcome
      }
      _uiState.update { it.copy(busy = false) }
      reload(showLoading = false)
      send(BrowserEvent.Deleted(result, permanently = permanently))
    }
  }

  /** Zips the selected items into a new archive inside the current folder. */
  fun compressSelected() {
    val state = _uiState.value
    if (state.busy) {
      send(BrowserEvent.Busy)
      return
    }
    val paths = rawEntries.filter { it.path in state.selectedPaths }.map { it.path }
    if (paths.isEmpty()) return
    _uiState.update { it.copy(busy = true, selectedPaths = emptySet()) }
    viewModelScope.launch {
      val outcome = withContext(Dispatchers.IO + NonCancellable) {
        val result = FileOperations.compress(paths, File(currentPath))
        result.zipPath?.let { repository.notifyFilesChanged(listOf(it)) }
        result
      }
      _uiState.update { it.copy(busy = false) }
      reload(showLoading = false)
      send(BrowserEvent.Compressed(outcome))
    }
  }

  /** Measures the selected items (recursively for folders) and shows them in the Properties dialog. */
  fun showProperties() {
    val state = _uiState.value
    if (state.busy) {
      send(BrowserEvent.Busy)
      return
    }
    val paths = rawEntries.filter { it.path in state.selectedPaths }.map { it.path }
    if (paths.isEmpty()) return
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

  private fun load() = load(showLoading = true)

  private fun load(showLoading: Boolean) {
    viewModelScope.launch { reload(showLoading) }
  }

  private suspend fun reload(showLoading: Boolean) {
    val hasAccess = repository.hasStorageAccess()
    _uiState.update { state ->
      if (showLoading) {
        state.copy(loading = true, error = null, hasAccess = hasAccess)
      } else {
        state.copy(error = null, hasAccess = hasAccess)
      }
    }
    val loaded = withContext(Dispatchers.IO) {
      runCatching { repository.listDirectory(currentPath) }
    }
    if (!hasAccess) {
      rawEntries = emptyList()
      val storage = withContext(Dispatchers.IO) { repository.storageInfo() }
      _uiState.update { state ->
        state.copy(
          loading = false,
          entries = emptyList(),
          hasAccess = false,
          selectedPaths = emptySet(),
          storage = storage,
          segments = repository.relativeSegments(currentPath).map { BrowserSegment(it.first, it.second) },
          folderName = File(currentPath).name,
          isRoot = currentPath == rootPath,
        )
      }
      return
    }
    loaded.onSuccess { entries ->
      rawEntries = entries
      val storage = withContext(Dispatchers.IO) { repository.storageInfo() }
      val validPaths = entries.mapTo(HashSet()) { it.path }
      _uiState.update { state ->
        state.copy(
          loading = false,
          entries = sortAndFilter(entries, state.query, state.sort, state.analyzeMode, state.analyzedSizes),
          selectedPaths = state.selectedPaths.filterTo(HashSet()) { it in validPaths },
          error = null,
          hasAccess = true,
          storage = storage,
          segments = repository.relativeSegments(currentPath).map { BrowserSegment(it.first, it.second) },
          folderName = File(currentPath).name,
          isRoot = currentPath == rootPath,
        )
      }
      if (_uiState.value.analyzeMode) {
        runAnalysis(entries)
      }
    }.onFailure { throwable ->
      rawEntries = emptyList()
      _uiState.update { state ->
        state.copy(
          loading = false,
          entries = emptyList(),
          selectedPaths = emptySet(),
          error = throwable.message ?: throwable.javaClass.simpleName,
          hasAccess = true,
          segments = repository.relativeSegments(currentPath).map { BrowserSegment(it.first, it.second) },
          folderName = File(currentPath).name,
          isRoot = currentPath == rootPath,
        )
      }
    }
  }

  private fun send(event: BrowserEvent) {
    _events.trySend(event)
  }

  private fun sortAndFilter(
    entries: List<FileEntry>,
    query: String,
    sort: SortOption,
    analyzeMode: Boolean = false,
    analyzedSizes: Map<String, Long> = emptyMap(),
  ): List<FileEntry> {
    val needle = query.trim()
    val filtered = if (needle.isEmpty()) {
      entries
    } else {
      entries.filter { it.name.contains(needle, ignoreCase = true) }
    }
    if (analyzeMode) {
      // In Analyze mode, rank largest-to-smallest across both folders and files.
      return filtered.sortedWith { a, b ->
        val sizeA = analyzedSizes[a.path] ?: if (a.isDirectory) 0L else a.sizeBytes
        val sizeB = analyzedSizes[b.path] ?: if (b.isDirectory) 0L else b.sizeBytes
        val cmp = sizeB.compareTo(sizeA)
        if (cmp != 0) cmp else a.name.compareTo(b.name, ignoreCase = true)
      }
    }
    val byName = Comparator<FileEntry> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
    val comparator: Comparator<FileEntry> = when (sort) {
      SortOption.NameAsc -> byName
      SortOption.NameDesc -> byName.reversed()
      SortOption.DateNewest -> compareByDescending { it.lastModified }
      SortOption.DateOldest -> compareBy { it.lastModified }
      SortOption.SizeLargest -> compareByDescending { it.sizeBytes }
      SortOption.SizeSmallest -> compareBy { it.sizeBytes }
      SortOption.CountMost, SortOption.CountLeast -> byName
    }
    return filtered.sortedWith { a, b ->
      val folderOrder = (if (a.isDirectory) 0 else 1) - (if (b.isDirectory) 0 else 1)
      if (folderOrder != 0) folderOrder else comparator.compare(a, b)
    }
  }
}
