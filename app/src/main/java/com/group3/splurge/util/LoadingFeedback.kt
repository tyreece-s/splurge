package com.group3.splurge.util

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Debounce before showing the overlay —> avoids a sub-frame flash on very fast saves.
 */
const val LOADING_SHOW_DEBOUNCE_MS = 200L

/** Minimum time the overlay stays visible once shown */
const val LOADING_MIN_VISIBLE_MS = 800L

/**
 * Runs [block] while showing save feedback: optional debounced overlay, then at least
 * [LOADING_MIN_VISIBLE_MS] visible once the spinner appears (instant saves still get
 * a brief overlay so users see the action completed).
 */
suspend fun withSaveLoadingFeedback(
    setLoading: (Boolean) -> Unit,
    block: suspend () -> Unit,
    onComplete: () -> Unit = {}
) {
    var overlayShownAt: Long? = null

    coroutineScope {
        val showJob = launch {
            delay(LOADING_SHOW_DEBOUNCE_MS)
            overlayShownAt = System.currentTimeMillis()
            setLoading(true)
        }

        var succeeded = false
        try {
            block()
            succeeded = true
        } finally {
            showJob.cancel()
            if (overlayShownAt == null) {
                overlayShownAt = System.currentTimeMillis()
                setLoading(true)
            }
            val visibleFor = System.currentTimeMillis() - overlayShownAt!!
            val remaining = LOADING_MIN_VISIBLE_MS - visibleFor
            if (remaining > 0) {
                delay(remaining)
            }
            setLoading(false)
            if (succeeded) {
                onComplete()
            }
        }
    }
}
