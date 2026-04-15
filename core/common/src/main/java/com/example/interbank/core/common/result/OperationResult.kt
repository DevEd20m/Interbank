package com.example.interbank.core.common.result

/**
 * Layer-neutral result wrapper usable by repositories, use cases, and ViewModels.
 *
 * Encapsulates either a successful operation with data or a failure with error information.
 *
 * @param T The type of data in a successful result.
 */
sealed class OperationResult<out T> {
    data class Success<out T>(val data: T) : OperationResult<T>()
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : OperationResult<Nothing>()
}
