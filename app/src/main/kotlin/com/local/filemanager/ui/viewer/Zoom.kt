package com.local.filemanager.ui.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize
import kotlin.math.min

/**
 * Pan/zoom state for the built-in image viewer.
 *
 * The image is drawn at `fit * scale` (fit = whole image inside the viewport),
 * and [offset] is an extra translation in screen pixels applied on top of the
 * centered position.
 */
internal class Zoom(scale: Float = 1f, offset: Offset = Offset.Zero) {
  var scale by mutableFloatStateOf(scale)
    private set
  var offset by mutableStateOf(offset)
    private set

  /** Scale that fits the whole [image] inside [viewport]. */
  fun fit(viewport: IntSize, image: ImageBitmap): Float =
    if (viewport.width == 0 || viewport.height == 0 || image.width == 0 || image.height == 0) 1f
    else min(viewport.width.toFloat() / image.width, viewport.height.toFloat() / image.height)

  /** Absolute reset: [scale] = 1 (or [scale]) and no offset. */
  fun reset(scale: Float = 1f) {
    this.scale = scale
    this.offset = Offset.Zero
  }

  /**
   * Applies one gesture step: [factor] multiplies the current scale (pinch),
   * then [pan] is added. The image point under [center] stays fixed while the
   * scale changes, so pinch gestures zoom around the fingers' centroid.
   */
  fun transform(viewport: IntSize, image: ImageBitmap, center: Offset, pan: Offset, factor: Float) {
    if (viewport.width == 0 || viewport.height == 0 || image.width == 0 || image.height == 0) return
    val base = fit(viewport, image)
    val old = scale
    val new = (old * factor).coerceIn(1f, 8f)
    val oldW = image.width * base * old
    val oldH = image.height * base * old
    // Top-left of the displayed image on screen (centered + offset).
    fun topLeft(w: Float, h: Float) = Offset(
      (viewport.width - w) / 2f + offset.x,
      (viewport.height - h) / 2f + offset.y,
    )
    val before = topLeft(oldW, oldH)
    // Point in unscaled image coordinates under the focal point.
    val local = Offset((center.x - before.x) / old, (center.y - before.y) / old)
    val newW = image.width * base * new
    val newH = image.height * base * new
    val after = Offset(center.x - local.x * new, center.y - local.y * new)
    var dx = after.x - (viewport.width - newW) / 2f + pan.x
    var dy = after.y - (viewport.height - newH) / 2f + pan.y
    // Clamp: no empty space at the edges while zoomed; centred when at 1x.
    if (newW <= viewport.width) dx = 0f else dx = dx.coerceIn(viewport.width - newW, 0f)
    if (newH <= viewport.height) dy = 0f else dy = dy.coerceIn(viewport.height - newH, 0f)
    scale = new
    offset = Offset(dx, dy)
  }
}
