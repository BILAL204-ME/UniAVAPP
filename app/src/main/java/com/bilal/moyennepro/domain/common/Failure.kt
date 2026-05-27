package com.bilal.moyennepro.domain.common

/**
 * Typed failures for domain operations.
 */
sealed interface Failure {
    data object NotFound : Failure
    data class Validation(val reason: String) : Failure
    data class Unknown(val throwable: Throwable) : Failure
}

