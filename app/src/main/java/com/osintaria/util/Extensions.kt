package com.osintaria.util

import android.graphics.RectF
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

/**
 * Extension functions for common operations.
 */

// RectF extensions
fun RectF.scale(factor: Float): RectF {
    return RectF(
        left * factor,
        top * factor,
        right * factor,
        bottom * factor
    )
}

fun RectF.expand(paddingPx: Float): RectF {
    return RectF(
        left - paddingPx,
        top - paddingPx,
        right + paddingPx,
        bottom + paddingPx
    )
}

fun RectF.intersects(other: RectF): Boolean {
    return !(right < other.left || bottom < other.top || left > other.right || top > other.bottom)
}

// FloatArray extensions
fun FloatArray.sum(): Float {
    var sum = 0f
    for (v in this) sum += v
    return sum
}

fun FloatArray.magnitude(): Float {
    var sum = 0f
    for (v in this) sum += v * v
    return kotlin.math.sqrt(sum)
}

fun FloatArray.normalized(): FloatArray {
    val mag = magnitude()
    return if (mag > 0f) FloatArray(size) { this[it] / mag } else this
}

fun FloatArray.dot(other: FloatArray): Float {
    if (size != other.size) return 0f
    var dot = 0f
    for (i in indices) dot += this[i] * other[i]
    return dot
}

// String extensions
fun String.truncate(maxLength: Int): String {
    return if (length > maxLength) substring(0, maxLength - 3) + "..." else this
}

fun String.capitalize(): String {
    return if (isEmpty()) this else this[0].uppercaseChar() + substring(1)
}

// Flow extensions
fun <T> Flow<T>.throttle(delayMs: Long): Flow<T> = flow {
    var lastEmissionTime = 0L
    collect { value ->
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEmissionTime >= delayMs) {
            emit(value)
            lastEmissionTime = currentTime
        }
    }
}

// Time extensions
fun Long.toReadableTime(): String {
    return when {
        this < 1000 -> "${this}ms"
        this < 60 * 1000 -> "${this / 1000}s"
        this < 60 * 60 * 1000 -> "${this / (60 * 1000)}m"
        else -> "${this / (60 * 60 * 1000)}h"
    }
}

fun Long.formatTime(unit: TimeUnit = TimeUnit.MILLISECONDS): String {
    val ms = unit.toMillis(this)
    return ms.toReadableTime()
}
