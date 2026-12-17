package com.cornguard.app.location

import android.location.Location
import android.os.SystemClock
import com.cornguard.app.ui.common.runCatchingCancellable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Finds where a scan is taken with the same live updates as walking a farm boundary
 * ([LocationHelper.gpsUpdates]: Google's fused location, or the platform's GPS without Play services).
 *
 * [start] it when the camera opens, so the location is usually ready before the photo is. [await]
 * answers at once if a good fix is held, else waits up to [WAIT_MS] for one, then settles for a
 * recent rough fix, then for the older one-shot lookup ([LocationHelper.getLastKnownLocation]).
 * Null = no recent location at all; a stale one is never returned.
 *
 * Same permission rule as [LocationHelper]: the caller checks it first. Use from the main thread.
 */
class ScanLocationTracker(private val helper: LocationHelper) {

    /** [ended] = no more updates will come (location switched off, or the request failed). */
    private data class State(val fix: Location? = null, val ended: Boolean = false)

    private val state = MutableStateFlow(State())
    private var job: Job? = null

    /** Does nothing if already running. */
    fun start(scope: CoroutineScope) {
        if (job?.isActive == true) return
        state.value = State()
        job = scope.launch {
            runCatchingCancellable { helper.gpsUpdates().collect { onFix(it) } }
            state.value = state.value.copy(ended = true)
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        state.value = State()
    }

    /** The place to stamp on the scan. Starts the updates in [scope] if they aren't running. */
    suspend fun await(scope: CoroutineScope): Location? {
        start(scope)
        withTimeoutOrNull(WAIT_MS) {
            state.first { current ->
                val fix = usable(current.fix)
                current.ended || (fix != null && ScanFixRules.isGood(accuracyOf(fix)))
            }
        }
        return usable(state.value.fix) ?: helper.getLastKnownLocation()
    }

    private fun onFix(new: Location) {
        if (usable(new) == null) return
        val held = state.value.fix
        if (held == null || ScanFixRules.replaces(accuracyOf(new), accuracyOf(held), ageMs(held))) {
            state.value = State(new)
        }
    }

    private fun usable(fix: Location?): Location? = fix?.takeIf { ScanFixRules.isRecent(ageMs(it)) }

    private fun accuracyOf(fix: Location): Float? = if (fix.hasAccuracy()) fix.accuracy else null

    /** On the boot clock, so a wrong wall clock can't make an old fix look fresh. */
    private fun ageMs(fix: Location): Long =
        (SystemClock.elapsedRealtimeNanos() - fix.elapsedRealtimeNanos) / 1_000_000

    private companion object {
        const val WAIT_MS = 15_000L
    }
}
