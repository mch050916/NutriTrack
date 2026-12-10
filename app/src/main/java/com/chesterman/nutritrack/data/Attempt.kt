package com.chesterman.nutritrack.data

import kotlin.coroutines.cancellation.CancellationException

/** Like [runCatching], but lets coroutine cancellation propagate instead of turning it into an error. */
inline fun <T> attempt(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
