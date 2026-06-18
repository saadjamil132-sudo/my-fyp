package com.fyp.eventlens.domain.model

/**
 * A lightweight result wrapper used across repositories and use cases so the UI
 * can render loading / success / error states without leaking exceptions.
 */
sealed interface AppResult<out T> {
    data object Loading : AppResult<Nothing>
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : AppResult<Nothing>

    val dataOrNull: T? get() = (this as? Success)?.data

    fun <R> map(transform: (T) -> R): AppResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        Loading -> Loading
    }

    companion object {
        inline fun <T> of(block: () -> T): AppResult<T> = try {
            Success(block())
        } catch (e: Exception) {
            Error(e.message ?: "Unexpected error", e)
        }
    }
}
