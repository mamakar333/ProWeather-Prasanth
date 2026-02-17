package com.example.proweather.data.remote

/**
 * Sealed class representing network operation results.
 *
 * This provides type-safe result handling for API calls with clear success/error states.
 *
 * @param T The type of data expected on success
 */
sealed class NetworkResult<out T> {
    /**
     * Successful network response with data
     *
     * @property data The response data
     */
    data class Success<out T>(val data: T) : NetworkResult<T>()

    /**
     * Network error with message
     *
     * @property message Error message describing what went wrong
     * @property code Optional HTTP error code
     */
    data class Error(
        val message: String,
        val code: Int? = null
    ) : NetworkResult<Nothing>()

    /**
     * Network operation in progress (loading state)
     */
    data object Loading : NetworkResult<Nothing>()

    /**
     * Maps the data of a successful result to another type
     *
     * @param transform Function to transform the data
     * @return Transformed NetworkResult
     */
    inline fun <R> map(transform: (T) -> R): NetworkResult<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> this
            is Loading -> this
        }
    }

    /**
     * Check if this result is a success
     */
    val isSuccess: Boolean
        get() = this is Success

    /**
     * Check if this result is an error
     */
    val isError: Boolean
        get() = this is Error

    /**
     * Check if this result is loading
     */
    val isLoading: Boolean
        get() = this is Loading

    /**
     * Get data if success, null otherwise
     */
    fun getDataOrNull(): T? {
        return when (this) {
            is Success -> data
            else -> null
        }
    }
}
