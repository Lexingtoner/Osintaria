package com.osintaria.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MobileFaceNet — produces 128-dimensional L2-normalized face embeddings.
 * Model: mobile_face_net.tflite (~4MB, open-source, MIT license)
 * Input:  112x112 RGB float32
 * Output: float32[1, 128]
 */
@Singleton
class FaceEmbeddingHelper @Inject constructor(
    private val context: Context
) {
    private val INPUT_SIZE = 112
    private val EMBEDDING_SIZE = 128
    private val PIXEL_MEAN = 127.5f
    private val PIXEL_STD = 128.0f

    private val gpuDelegate by lazy { GpuDelegate() }

    private val interpreter: Interpreter by lazy {
        val options = Interpreter.Options().apply {
            addDelegate(gpuDelegate)
            numThreads = 2
            setUseXNNPACK(true)
        }
        Interpreter(loadModelFile("models/mobile_face_net.tflite"), options)
    }

    fun getEmbedding(faceBitmap: Bitmap): FloatArray {
        val scaled = Bitmap.createScaledBitmap(faceBitmap, INPUT_SIZE, INPUT_SIZE, true)
        val inputBuffer = bitmapToByteBuffer(scaled)
        val output = Array(1) { FloatArray(EMBEDDING_SIZE) }
        interpreter.run(inputBuffer, output)
        return l2Normalize(output[0])
    }

    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * 3)
        buffer.order(ByteOrder.nativeOrder())
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        for (px in pixels) {
            buffer.putFloat(((px shr 16 and 0xFF) - PIXEL_MEAN) / PIXEL_STD)  // R
            buffer.putFloat(((px shr 8 and 0xFF) - PIXEL_MEAN) / PIXEL_STD)   // G
            buffer.putFloat(((px and 0xFF) - PIXEL_MEAN) / PIXEL_STD)         // B
        }
        buffer.rewind()
        return buffer
    }

    private fun l2Normalize(vec: FloatArray): FloatArray {
        val norm = Math.sqrt(vec.sumOf { (it * it).toDouble() }).toFloat()
        return if (norm > 0f) FloatArray(vec.size) { vec[it] / norm } else vec
    }

    private fun loadModelFile(assetPath: String): java.nio.MappedByteBuffer {
        return try {
            val fd = context.assets.openFd(assetPath)
            val channel = FileInputStream(fd.fileDescriptor).channel
            channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        } catch (e: IOException) {
            throw IllegalStateException(
                "Failed to load face embedding model.\n" +
                "Ensure '$assetPath' exists in app/src/main/assets/\n" +
                "Model: mobile_face_net.tflite (~4MB, required)",
                e
            )
        }
    }

    fun release() {
        interpreter.close()
        gpuDelegate.close()
    }
}
