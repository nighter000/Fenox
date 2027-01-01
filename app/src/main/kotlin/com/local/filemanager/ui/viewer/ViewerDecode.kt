package com.local.filemanager.ui.viewer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val MAX_PIXELS = 4_000_000

/**
 * Decodes a whole image file at a manageable size: the long side is at most
 * [edge] pixels and the total pixel budget stays under [MAX_PIXELS], so huge
 * camera photos never exhaust memory. EXIF rotation is applied (ImageDecoder
 * does it natively on Android P+; BitmapFactory needs the manual pass below).
 */
internal suspend fun decodeImage(file: File, edge: Int): ImageBitmap? =
  withContext(Dispatchers.IO) {
    runCatching { decodeBitmap(file, edge)?.asImageBitmap() }.getOrNull()
  }

private fun decodeBitmap(file: File, edge: Int): Bitmap? {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
    return runCatching {
      ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val ratio = scale(info.size.width, info.size.height, edge)
        if (ratio < 1f) {
          decoder.setTargetSize(
            (info.size.width * ratio).roundToInt().coerceAtLeast(1),
            (info.size.height * ratio).roundToInt().coerceAtLeast(1),
          )
        }
      }
    }.getOrNull()
  }
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeFile(file.path, bounds)
  if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
  val ratio = scale(bounds.outWidth, bounds.outHeight, edge)
  val options = BitmapFactory.Options().apply {
    inSampleSize = 1
    while (ratio * inSampleSize < 1f) inSampleSize *= 2
    inPreferredConfig = Bitmap.Config.ARGB_8888
  }
  val raw = BitmapFactory.decodeFile(file.path, options) ?: return null
  val orientation = runCatching {
    ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
  }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
  return oriented(raw, orientation)
}

/** Scale that fits [width]x[height] inside [edge] while staying under [pixels]. */
internal fun scale(width: Int, height: Int, edge: Int, pixels: Int = MAX_PIXELS): Float {
  require(width > 0 && height > 0)
  return minOf(edge.toFloat() / maxOf(width, height), sqrt(pixels.toFloat() / width / height))
}

/** Applies EXIF orientation to a bitmap decoded without ImageDecoder. */
internal fun oriented(bitmap: Bitmap, orientation: Int): Bitmap {
  val matrix = Matrix()
  when (orientation) {
    ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
    ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
    ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
    ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
    ExifInterface.ORIENTATION_TRANSPOSE -> {
      matrix.setRotate(90f)
      matrix.postScale(-1f, 1f)
    }
    ExifInterface.ORIENTATION_TRANSVERSE -> {
      matrix.setRotate(90f)
      matrix.postScale(1f, -1f)
    }
    else -> return bitmap
  }
  return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
