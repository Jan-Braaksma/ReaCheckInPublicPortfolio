package net.reacollege.reacheckin.utils

/**
 * Result is a sealed class that represents the outcome of an operation.
 * This is a common pattern for handling success/error states in a type-safe way.
 *
 * Sealed classes are like enums but can hold data. Only these specific subclasses
 * can exist, making it safe to use in when statements without else clauses.
 *
 * This replaces try-catch blocks with a more functional approach to error handling.
 *
 * @param T The type of data returned on success
 * @param data The actual data (present on success, optional on error/loading)
 * @param message Error message or additional info (mainly used for errors)
 */
sealed class Result<T>(val data: T? = null, val message: String? = null) {

    /**
     * Represents a successful operation with data.
     * @param data The successfully retrieved/processed data
     */
    class Success<T>(data: T) : Result<T>(data)

    /**
     * Represents a failed operation with an error message.
     * @param message Description of what went wrong
     * @param data Optional partial data that might still be useful
     */
    class Error<T>(message: String, data: T? = null) : Result<T>(data, message)

    /**
     * Represents an ongoing operation (useful for showing loading indicators).
     * @param data Optional cached/previous data to display while loading
     */
    class Loading<T>(data: T? = null) : Result<T>(data)
}
