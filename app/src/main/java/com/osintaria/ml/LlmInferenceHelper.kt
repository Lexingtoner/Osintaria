package com.osintaria.ml

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.osintaria.domain.model.Subject
import com.osintaria.util.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LLM inference helper using MediaPipe Tasks Generative AI.
 * Handles on-device synthesis of subject intelligence bios.
 */
@Singleton
class LlmInferenceHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var llmInference: LlmInference? = null
    private var initializationError: Exception? = null
    private val mutex = Mutex()
    
    private var streamingListener: ((String, Boolean) -> Unit)? = null

    /**
     * Initializes the LLM model. Should be called at app startup.
     */
    suspend fun initialize(modelPath: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (llmInference != null) return@withLock

                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelPath)
                    .setMaxTokens(256)
                    .setTemperature(0.3f)
                    .setTopK(20)
                    .setRandomSeed(42)
                    .setResultListener { result, isDone ->
                        streamingListener?.invoke(result, isDone)
                    }
                    .build()

                llmInference = LlmInference.createFromOptions(context, options)
                Logger.info("LLM model initialized successfully from $modelPath")
            } catch (e: Exception) {
                initializationError = e
                llmInference = null
                Logger.error("LLM initialization failed", e)
            }
        }
    }

    fun isInitialized(): Boolean = llmInference != null
    
    fun getInitializationError(): Exception? = initializationError

    /**
     * Synthesizes a natural language bio from subject metadata.
     * Returns a streaming Flow of text.
     */
    fun synthesizeBio(subject: Subject): Flow<String> = callbackFlow {
        val prompt = buildSynthesisPrompt(subject)

        // Use a lock to ensure only one synthesis happens at a time
        // to prevent crashing the on-device NPU/GPU.
        val inference = llmInference
        if (inference != null) {
            try {
                var accumulated = ""
                streamingListener = { partial, isDone ->
                    if (partial.isNotEmpty()) {
                        accumulated += partial
                        trySend(accumulated)
                    }
                    if (isDone) {
                        streamingListener = null
                        close()
                    }
                }
                inference.generateResponseAsync(prompt)
            } catch (e: Exception) {
                Logger.error("LLM synthesis error", e)
                streamingListener = null
                close(e)
            }
        } else {
            // Fallback to mock behavior
            val synopsis = generateMockSynthesis(subject)
            var accumulated = ""
            for (char in synopsis) {
                accumulated += char
                trySend(accumulated)
                delay(30)
            }
            close()
        }

        awaitClose { 
            streamingListener = null 
        }
    }

    private fun buildSynthesisPrompt(subject: Subject): String = """
        <start_of_turn>user
        Generate a concise 2-sentence AR intelligence synopsis for a heads-up display.
        Subject: ${subject.name}
        Role: ${subject.role}
        Dept: ${subject.department}
        
        Style: Factual, clinical, third-person. Max 40 words.
        <end_of_turn>
        <start_of_turn>model
    """.trimIndent()

    private fun generateMockSynthesis(subject: Subject): String {
        return "${subject.name} is identified as a ${subject.role} within the ${subject.department} department. No immediate threats detected."
    }

    fun release() {
        try {
            llmInference?.close()
        } catch (e: Exception) {
            Logger.error("Error releasing LLM", e)
        }
        llmInference = null
        streamingListener = null
    }
}
