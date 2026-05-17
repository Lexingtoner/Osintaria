package com.osintaria.util

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy

/**
 * Rotation utilities for camera frames.
 */
object RotationUtils {

    fun rotateBitmap(bitmap: Bitmap, rotation: Int): Bitmap {
        if (rotation == 0) return bitmap

        val matrix = Matrix().apply {
            postRotate(rotation.toFloat())
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun getRotationDegrees(imageProxy: ImageProxy): Int {
        return imageProxy.imageInfo.rotationDegrees
    }
}

/**
 * Numeric formatting utilities.
 */
object FormatUtils {

    fun formatConfidence(confidence: Float): String {
        return "${(confidence * 100).toInt()}%"
    }

    fun formatLatency(latencyMs: Long): String {
        return "${latencyMs}ms"
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }
}

/**
 * Validation utilities.
 */
object ValidationUtils {

    fun isValidName(name: String): Boolean {
        return name.isNotBlank() && name.length >= 2
    }

    fun isValidRole(role: String): Boolean {
        return role.isNotBlank() && role.length >= 2
    }

    fun isValidLocationTag(tag: String): Boolean {
        return tag.isNotBlank()
    }

    fun isValidEmbedding(embeddingSize: Int): Boolean {
        return embeddingSize == 128  // MobileFaceNet output size
    }
}

/**
 * Time utilities.
 */
object TimeUtils {

    fun getTimestampString(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
        return sdf.format(java.util.Date(timestamp))
    }

    fun getRelativeTimeString(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < 1000 -> "Just now"
            diff < 60 * 1000 -> "${diff / 1000}s ago"
            diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m ago"
            diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h ago"
            else -> "${diff / (24 * 60 * 60 * 1000)}d ago"
        }
    }
}

