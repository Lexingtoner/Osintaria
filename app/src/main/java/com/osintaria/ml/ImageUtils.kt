package com.osintaria.ml

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.RectF
import android.graphics.YuvImage
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream

/**
 * Image processing utilities for face detection and embedding extraction.
 */

/**
 * Crops a face region from camera frame using normalized bounding box.
 * Converts YUV420 camera image to RGB bitmap and extracts the cropped region.
 */
fun ImageProxy.cropFace(boundingBox: RectF): Bitmap {
    val image = this.image ?: return Bitmap.createBitmap(112, 112, Bitmap.Config.RGB_565)

    // Denormalize coordinates
    val left = (boundingBox.left * width).toInt().coerceIn(0, width - 1)
    val top = (boundingBox.top * height).toInt().coerceIn(0, height - 1)
    val right = (boundingBox.right * width).toInt().coerceIn(left + 1, width)
    val bottom = (boundingBox.bottom * height).toInt().coerceIn(top + 1, height)

    val cropWidth = (right - left).coerceAtLeast(1)
    val cropHeight = (bottom - top).coerceAtLeast(1)

    return try {
        val ySize = image.planes[0].buffer.remaining()
        val uvSize = image.planes[1].buffer.remaining()
        val nv21 = ByteArray(ySize + uvSize)

        image.planes[0].buffer.get(nv21, 0, ySize)
        image.planes[1].buffer.get(nv21, ySize, uvSize)

        val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(android.graphics.Rect(0, 0, width, height), 100, out)

        val jpegData = out.toByteArray()
        val fullBitmap = android.graphics.BitmapFactory.decodeByteArray(jpegData, 0, jpegData.size)

        if (fullBitmap != null) {
            val cropped = Bitmap.createBitmap(fullBitmap, left, top, cropWidth, cropHeight)
            if (cropped != fullBitmap) fullBitmap.recycle()
            cropped
        } else {
            Bitmap.createBitmap(112, 112, Bitmap.Config.RGB_565)
        }
    } catch (e: Exception) {
        Bitmap.createBitmap(112, 112, Bitmap.Config.RGB_565)
    }
}

fun RectF.denormalize(width: Int, height: Int): RectF = RectF(
    left * width, top * height, right * width, bottom * height
)

fun RectF.normalize(width: Int, height: Int): RectF = RectF(
    left / width, top / height, right / width, bottom / height
)
