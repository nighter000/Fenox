package com.local.filemanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FileOperationsTest {

  @get:Rule val temp = TemporaryFolder()

  @Test
  fun uniqueDestination_addsNumberBeforeExtension() {
    val dir = temp.newFolder("dest")
    File(dir, "photo.jpg").writeText("one")
    File(dir, "photo (1).jpg").writeText("two")
    assertEquals(File(dir, "photo (2).jpg"), FileOperations.uniqueDestination(dir, "photo.jpg", isDirectory = false))

    val free = FileOperations.uniqueDestination(dir, "notes.txt", isDirectory = false)
    assertEquals(File(dir, "notes.txt"), free)

    assertEquals(File(dir, "Album"), FileOperations.uniqueDestination(dir, "Album", isDirectory = true))
    File(dir, "Album").mkdirs()
    assertEquals(File(dir, "Album (1)"), FileOperations.uniqueDestination(dir, "Album", isDirectory = true))
  }

  @Test
  fun uniqueDestination_keepsHiddenFilesIntact() {
    val dir = temp.newFolder("hidden")
    File(dir, ".nomedia").writeText("")
    assertEquals(File(dir, ".nomedia (1)"), FileOperations.uniqueDestination(dir, ".nomedia", isDirectory = false))
  }

  @Test
  fun paste_copy_copiesFilesAndFoldersRecursively() {
    val source = temp.newFolder("source")
    val sub = File(source, "sub").apply { mkdirs() }
    File(source, "a.txt").writeText("alpha")
    File(sub, "b.txt").writeText("beta")
    File(sub, ".hidden").writeText("secret")
    val dest = temp.newFolder("dest")

    val result = FileOperations.paste(listOf(source.absolutePath), dest, cut = false)

    assertEquals(1, result.pastedCount)
    assertEquals(0, result.failedCount)
    val copied = File(dest, "source")
    assertEquals("alpha", File(copied, "a.txt").readText())
    assertEquals("beta", File(copied, "sub/b.txt").readText())
    assertEquals("secret", File(copied, "sub/.hidden").readText())
    assertTrue(File(source, "a.txt").exists())
  }

  @Test
  fun paste_copy_intoSameFolder_createsNumberedCopy() {
    val dir = temp.newFolder("same")
    val file = File(dir, "song.mp3").apply { writeText("music") }

    val first = FileOperations.paste(listOf(file.absolutePath), dir, cut = false)
    val second = FileOperations.paste(listOf(file.absolutePath), dir, cut = false)

    assertEquals(listOf(File(dir, "song (1).mp3").absolutePath), first.completedDestinations)
    assertEquals(listOf(File(dir, "song (2).mp3").absolutePath), second.completedDestinations)
    assertEquals("music", File(dir, "song (2).mp3").readText())
    assertEquals("music", file.readText())
  }

  @Test
  fun paste_copyOfFolderIntoItself_isRejected() {
    val parent = temp.newFolder("parent")
    val folder = File(parent, "folder").apply { mkdirs() }

    val result = FileOperations.paste(listOf(folder.absolutePath), folder, cut = false)

    assertEquals(0, result.pastedCount)
    assertEquals(PasteIssue.IntoItself, result.failed.single().issue)
  }

  @Test
  fun paste_cut_movesFileAndRemovesSource() {
    val from = temp.newFolder("from")
    val to = temp.newFolder("to")
    val file = File(from, "note.txt").apply { writeText("hello") }

    val result = FileOperations.paste(listOf(file.absolutePath), to, cut = true)

    assertTrue(result.cut)
    assertEquals(1, result.pastedCount)
    val moved = File(to, "note.txt")
    assertEquals("hello", moved.readText())
    assertFalse(file.exists())
  }

  @Test
  fun paste_cutInSameFolder_reportsUnchanged() {
    val dir = temp.newFolder("cut-same")
    val file = File(dir, "note.txt").apply { writeText("hello") }

    val result = FileOperations.paste(listOf(file.absolutePath), dir, cut = true)

    assertEquals(0, result.pastedCount)
    assertEquals(listOf(file.absolutePath), result.unchanged)
    assertTrue(file.exists())
  }

  @Test
  fun paste_cutFolderIntoItsOwnSubfolder_isRejected() {
    val dir = temp.newFolder("self")
    val folder = File(dir, "folder").apply { mkdirs() }
    val child = File(folder, "child").apply { mkdirs() }

    val result = FileOperations.paste(listOf(folder.absolutePath), child, cut = true)

    assertEquals(0, result.pastedCount)
    assertEquals(PasteIssue.IntoItself, result.failed.single().issue)
    assertTrue(folder.exists())
  }

  @Test
  fun paste_missingSource_reportsNotFound() {
    val dest = temp.newFolder("dest-missing")
    val missing = File(temp.root, "gone.txt").absolutePath

    val result = FileOperations.paste(listOf(missing), dest, cut = false)

    assertEquals(PasteIssue.NotFound, result.failed.single().issue)
  }

  @Test
  fun paste_cutCollision_renamesInsteadOfOverwriting() {
    val from = temp.newFolder("from-collision")
    val to = temp.newFolder("to-collision")
    File(to, "note.txt").writeText("existing")
    val file = File(from, "note.txt").apply { writeText("new") }

    val result = FileOperations.paste(listOf(file.absolutePath), to, cut = true)

    assertEquals(listOf(File(to, "note (1).txt").absolutePath), result.completedDestinations)
    assertEquals("existing", File(to, "note.txt").readText())
    assertEquals("new", File(to, "note (1).txt").readText())
    assertFalse(file.exists())
  }

  @Test
  fun rename_successExistsInvalidAndUnchanged() {
    val dir = temp.newFolder("rename")
    val file = File(dir, "old.txt").apply { writeText("data") }
    File(dir, "taken.txt").writeText("other")

    assertEquals(RenameResult.Unchanged, FileOperations.rename(file, "old.txt"))
    assertEquals(RenameResult.InvalidName, FileOperations.rename(file, "  "))
    assertEquals(RenameResult.InvalidName, FileOperations.rename(file, "a/b.txt"))
    assertEquals(RenameResult.InvalidName, FileOperations.rename(file, ".."))
    assertEquals(RenameResult.InvalidName, FileOperations.rename(file, "a\u0000b"))
    assertEquals(RenameResult.AlreadyExists, FileOperations.rename(file, "taken.txt"))

    // Surrounding whitespace is trimmed before renaming.
    val trimmed = FileOperations.rename(file, "  trimmed.txt  ")
    assertTrue(trimmed is RenameResult.Success)
    val current = File(dir, "trimmed.txt")
    assertEquals("data", current.readText())
    assertFalse(file.exists())

    val result = FileOperations.rename(current, "new.txt")
    assertTrue(result is RenameResult.Success)
    assertEquals("data", File(dir, "new.txt").readText())
    assertFalse(current.exists())
  }

  @Test
  fun clipboard_copyCutAndRemove() {
    FileClipboard.clear()
    FileClipboard.copy(listOf("/a", "/b", "/a"))
    assertEquals(FileClipboardState(ClipboardMode.Copy, listOf("/a", "/b")), FileClipboard.state.value)

    // remove() only touches a cut clipboard.
    FileClipboard.remove(listOf("/a"))
    assertEquals(2, FileClipboard.state.value.count)

    FileClipboard.cut(listOf("/a", "/b"))
    FileClipboard.remove(listOf("/a"))
    assertEquals(FileClipboardState(ClipboardMode.Cut, listOf("/b")), FileClipboard.state.value)
    FileClipboard.remove(listOf("/b"))
    assertEquals(FileClipboardState(), FileClipboard.state.value)
  }
}
