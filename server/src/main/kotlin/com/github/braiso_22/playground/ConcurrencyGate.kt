package com.github.braiso_22.playground

import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withTimeoutOrNull

class ConcurrencyGate(permits: Int, private val acquireTimeoutMs: Long) {
    private val semaphore = Semaphore(permits)

    suspend fun <T> withPermit(block: suspend () -> T): T? {
        withTimeoutOrNull(acquireTimeoutMs) { semaphore.acquire() } ?: return null
        try {
            return block()
        } finally {
            semaphore.release()
        }
    }
}
