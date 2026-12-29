package com.local.filemanager.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

  @Test
  fun formatSize_zeroAndBytes() {
    assertEquals("0 B", formatSize(0L))
    assertEquals("512 B", formatSize(512L))
  }

  @Test
  fun formatSize_kiloMegaGiga() {
    assertEquals("2 KB", formatSize(2048L))
    assertEquals("2.6 MB", formatSize(2_726_297L))
    assertEquals("32 GB", formatSize(34_359_738_368L))
  }
}
