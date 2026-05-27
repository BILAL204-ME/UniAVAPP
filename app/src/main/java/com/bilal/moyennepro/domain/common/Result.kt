package com.bilal.moyennepro.domain.common

/**
 * Lightweight result wrapper for domain operations.
 */
sealed interface Result<out T> {
    data class Ok<T>(val value: T) : Result<T>
    data class Err(val failure: Failure) : Result<Nothing>
}

