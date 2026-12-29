package com.local.filemanager.data

import android.content.Context
import android.os.Environment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class TrashEntry(
  val id: String,
  val name: String,
  val originalPath: String,
  val trashedPath: String,
  val isDirectory: Boolean,
  val sizeBytes: Long,
  val deletedAtMs: Long,
)

data class RestoreResult(
  val restoredPaths: List<String> = emptyList(),
  val failedCount: Int = 0,
) {
  val restoredCount: Int get() = restoredPaths.size
}

/**
 * Local recycle bin stored on the same external storage volume so moving items
 * to and from the bin is an instant rename rather than a full copy.
 */
object RecycleBin {
  private const val TRASH_DIR_NAME = ".fenox_trash"
  private const val ITEMS_DIR_NAME = "items"
  private const val INDEX_FILE_NAME = "index.json"
  private const val NOMEDIA_FILE_NAME = ".nomedia"

  private val lock = Any()

  private fun trashRoot(): File = File(Environment.getExternalStorageDirectory(), TRASH_DIR_NAME)
  private fun itemsDir(): File = File(trashRoot(), ITEMS_DIR_NAME)
  private fun indexFile(): File = File(trashRoot(), INDEX_FILE_NAME)

  private fun ensureDirs() {
    val root = trashRoot()
    if (!root.exists()) root.mkdirs()
    val items = itemsDir()
    if (!items.exists()) items.mkdirs()
    val nomedia = File(root, NOMEDIA_FILE_NAME)
    if (!nomedia.exists()) runCatching { nomedia.createNewFile() }
  }

  /** Lists all live items in the Recycle Bin, newest deletion first. */
  fun list(): List<TrashEntry> = synchronized(lock) {
    val raw = readIndex()
    val live = raw.filter { File(it.trashedPath).exists() }
    if (live.size != raw.size) writeIndex(live)
    live.sortedByDescending { it.deletedAtMs }
  }

  /** Total size and item count currently in the Recycle Bin. */
  fun stats(): CategoryStats {
    val items = list()
    return CategoryStats(
      sizeBytes = items.sumOf { it.sizeBytes },
      count = items.size,
    )
  }

  /** Moves [paths] into the Recycle Bin instead of deleting them permanently. */
  fun moveToTrash(paths: List<String>): DeleteResult = synchronized(lock) {
    ensureDirs()
    val entries = readIndex().toMutableList()
    val moved = ArrayList<String>()
    val failed = ArrayList<DeleteFailure>()
    val now = System.currentTimeMillis()
    val trashRootPath = trashRoot().absolutePath

    for (raw in paths.distinct()) {
      val source = File(raw)
      if (!source.exists()) {
        moved += raw
        continue
      }
      // Never try to move the recycle bin inside itself.
      if (source.absolutePath == trashRootPath || source.absolutePath.startsWith("$trashRootPath/")) {
        failed += DeleteFailure(raw, DeleteIssue.Failed)
        continue
      }
      val id = UUID.randomUUID().toString()
      val target = File(itemsDir(), id)
      val isDir = source.isDirectory
      val size = computeSize(source)
      try {
        if (FileOperations.moveEntry(source, target)) {
          entries += TrashEntry(
            id = id,
            name = source.name,
            originalPath = source.absolutePath,
            trashedPath = target.absolutePath,
            isDirectory = isDir,
            sizeBytes = size,
            deletedAtMs = now,
          )
          moved += raw
        } else {
          failed += DeleteFailure(raw, DeleteIssue.Failed)
        }
      } catch (_: SecurityException) {
        failed += DeleteFailure(raw, DeleteIssue.PermissionDenied)
      } catch (_: Exception) {
        failed += DeleteFailure(raw, DeleteIssue.Failed)
      }
    }

    writeIndex(entries)
    DeleteResult(deletedPaths = moved, failed = failed)
  }

  /** Restores the items with [ids] back to their original folders without overwriting. */
  fun restore(ids: Collection<String>): RestoreResult = synchronized(lock) {
    val idSet = ids.toSet()
    val entries = readIndex()
    val remaining = ArrayList<TrashEntry>()
    val restored = ArrayList<String>()
    var failed = 0

    for (entry in entries) {
      if (entry.id !in idSet) {
        remaining += entry
        continue
      }
      val source = File(entry.trashedPath)
      if (!source.exists()) continue
      val original = File(entry.originalPath)
      val parent = original.parentFile ?: Environment.getExternalStorageDirectory()
      if (!parent.exists()) parent.mkdirs()
      val target = FileOperations.uniqueDestination(parent, entry.name, entry.isDirectory)
      val ok = runCatching { FileOperations.moveEntry(source, target) }.getOrDefault(false)
      if (ok) {
        restored += target.absolutePath
      } else {
        failed++
        remaining += entry
      }
    }

    writeIndex(remaining)
    RestoreResult(restoredPaths = restored, failedCount = failed)
  }

  /** Permanently deletes the items with [ids] from the Recycle Bin. */
  fun deleteForever(ids: Collection<String>): Int = synchronized(lock) {
    val idSet = ids.toSet()
    val entries = readIndex()
    val remaining = ArrayList<TrashEntry>()
    var deleted = 0

    for (entry in entries) {
      if (entry.id !in idSet) {
        remaining += entry
        continue
      }
      val file = File(entry.trashedPath)
      if (!file.exists() || runCatching { file.deleteRecursively() }.getOrDefault(false)) {
        deleted++
      } else {
        remaining += entry
      }
    }

    writeIndex(remaining)
    deleted
  }

  /** Permanently deletes every item inside the Recycle Bin. Returns freed bytes. */
  fun empty(): Long = synchronized(lock) {
    val entries = readIndex()
    var freed = 0L
    val remaining = ArrayList<TrashEntry>()
    for (entry in entries) {
      val file = File(entry.trashedPath)
      if (!file.exists() || runCatching { file.deleteRecursively() }.getOrDefault(false)) {
        freed += entry.sizeBytes
      } else {
        remaining += entry
      }
    }
    // Also clean up any orphaned files inside itemsDir.
    itemsDir().listFiles()?.forEach { orphan ->
      if (remaining.none { it.trashedPath == orphan.absolutePath }) {
        val size = computeSize(orphan)
        if (runCatching { orphan.deleteRecursively() }.getOrDefault(false)) {
          freed += size
        }
      }
    }
    writeIndex(remaining)
    freed
  }

  fun notifyChanges(context: Context, paths: List<String>) {
    if (paths.isEmpty()) return
    FileRepository(context).notifyFilesChanged(paths)
  }

  private fun computeSize(file: File): Long {
    if (!file.exists()) return 0L
    if (!file.isDirectory) return file.length().coerceAtLeast(0L)
    var total = 0L
    val stack = ArrayDeque<File>()
    stack.addLast(file)
    while (stack.isNotEmpty()) {
      val dir = stack.removeLast()
      val children = runCatching { dir.listFiles() }.getOrNull() ?: continue
      for (child in children) {
        if (child.isDirectory) stack.addLast(child) else total += child.length().coerceAtLeast(0L)
      }
    }
    return total
  }

  private fun readIndex(): List<TrashEntry> {
    val file = indexFile()
    if (!file.exists()) return emptyList()
    return runCatching {
      val array = JSONArray(file.readText())
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id")
          val trashedPath = obj.optString("trashedPath")
          if (id.isEmpty() || trashedPath.isEmpty()) continue
          add(
            TrashEntry(
              id = id,
              name = obj.optString("name"),
              originalPath = obj.optString("originalPath"),
              trashedPath = trashedPath,
              isDirectory = obj.optBoolean("isDirectory", false),
              sizeBytes = obj.optLong("sizeBytes", 0L).coerceAtLeast(0L),
              deletedAtMs = obj.optLong("deletedAtMs", 0L),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun writeIndex(entries: List<TrashEntry>) {
    ensureDirs()
    val array = JSONArray()
    for (entry in entries) {
      array.put(
        JSONObject()
          .put("id", entry.id)
          .put("name", entry.name)
          .put("originalPath", entry.originalPath)
          .put("trashedPath", entry.trashedPath)
          .put("isDirectory", entry.isDirectory)
          .put("sizeBytes", entry.sizeBytes)
          .put("deletedAtMs", entry.deletedAtMs)
      )
    }
    runCatching { indexFile().writeText(array.toString()) }
  }
}
