package com.local.filemanager.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Small in-memory thumbnail cache that works without extra image libraries. */
object ThumbnailLoader {
  private const val MAX_BYTES = 28 * 1024 * 1024

  private val cache = object : LruCache<String, ImageBitmap>(MAX_BYTES) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
  }

  fun cacheKey(uri: String, sizePx: Int): String = "$uri@$sizePx"

  fun cached(key: String): ImageBitmap? = cache.get(key)

  fun clear() = cache.evictAll()

  suspend fun load(context: Context, uri: String, sizePx: Int): ImageBitmap? {
    val key = cacheKey(uri, sizePx)
    cache.get(key)?.let { return it }
    val bitmap = withContext(Dispatchers.IO) { decode(context.applicationContext, uri, sizePx) }
    if (bitmap != null) cache.put(key, bitmap)
    return bitmap
  }

  private fun decode(context: Context, uri: String, sizePx: Int): ImageBitmap? {
    val parsed = try {
      Uri.parse(uri)
    } catch (_: Exception) {
      return null
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      try {
        val bmp: Bitmap? = context.contentResolver.loadThumbnail(parsed, Size(sizePx, sizePx), null)
        if (bmp != null) return bmp.asImageBitmap()
      } catch (_: Exception) {
        // Fall through to manual decoding.
      }
    }
    // Image or album art: decode a downsampled bitmap from the stream.
    try {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, bounds) }
      if (bounds.outWidth > 0 && bounds.outHeight > 0) {
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= sizePx && bounds.outHeight / (sample * 2) >= sizePx) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (bmp != null) return scaleDown(bmp, sizePx).asImageBitmap()
      }
    } catch (_: Exception) {
      // Try as video below.
    }
    // Video: grab a representative frame.
    var retriever: MediaMetadataRetriever? = null
    try {
      retriever = MediaMetadataRetriever()
      retriever.setDataSource(context, parsed)
      val frame = retriever.getFrameAtTime(-1L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        ?: retriever.frameAtTime
      if (frame != null) return scaleDown(frame, sizePx).asImageBitmap()
    } catch (_: Exception) {
      // Give up.
    } finally {
      try {
        retriever?.release()
      } catch (_: Exception) {
      }
    }
    return null
  }

  private fun scaleDown(bitmap: Bitmap, sizePx: Int): Bitmap {
    val maxDim = maxOf(bitmap.width, bitmap.height)
    if (maxDim <= sizePx) return bitmap
    val scale = sizePx.toFloat() / maxDim
    val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
    val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, w, h, true)
  }
}
