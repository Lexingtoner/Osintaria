package com.osintaria.util

/**
 * Custom exceptions for OSINTARIA.
 */

sealed class OsintariaException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

class UnknownOsintariaException(message: String, cause: Throwable? = null) :
    OsintariaException(message, cause)

class FaceDetectionException(message: String, cause: Throwable? = null) :
    OsintariaException("Face Detection Error: $message", cause)

class FaceEmbeddingException(message: String, cause: Throwable? = null) :
    OsintariaException("Face Embedding Error: $message", cause)

class EmbeddingMatchException(message: String, cause: Throwable? = null) :
    OsintariaException("Embedding Match Error: $message", cause)

class LlmInferenceException(message: String, cause: Throwable? = null) :
    OsintariaException("LLM Inference Error: $message", cause)

class DatabaseException(message: String, cause: Throwable? = null) :
    OsintariaException("Database Error: $message", cause)

class EncryptionException(message: String, cause: Throwable? = null) :
    OsintariaException("Encryption Error: $message", cause)

class CameraException(message: String, cause: Throwable? = null) :
    OsintariaException("Camera Error: $message", cause)

class PermissionException(message: String, cause: Throwable? = null) :
    OsintariaException("Permission Error: $message", cause)

class ModelDownloadException(message: String, cause: Throwable? = null) :
    OsintariaException("Model Download Error: $message", cause)

class ARCoreUnavailableException(message: String = "ARCore is not available on this device", cause: Throwable? = null) :
    OsintariaException(message, cause)

/**
 * Result wrapper for safe error handling.
 */
sealed class Result<T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Error<T>(val exception: OsintariaException) : Result<T>()
    class Loading<T> : Result<T>()

    inline fun onSuccess(block: (T) -> Unit): Result<T> {
        if (this is Success) block(value)
        return this
    }

    inline fun onError(block: (OsintariaException) -> Unit): Result<T> {
        if (this is Error) block(exception)
        return this
    }

    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(value))
            is Error -> Error(exception)
            is Loading -> Loading()
        }
    }

    fun getOrNull(): T? = (this as? Success)?.value

    fun getOrThrow(): T = when (this) {
        is Success -> value
        is Error -> throw exception
        is Loading -> throw IllegalStateException("Result is loading")
    }
}

inline fun <T> runCatching(block: () -> T): Result<T> {
    return try {
        Result.Success(block())
    } catch (e: OsintariaException) {
        Result.Error(e)
    } catch (e: Exception) {
        Result.Error(UnknownOsintariaException(e.message ?: "Unknown error", e))
    }
}
