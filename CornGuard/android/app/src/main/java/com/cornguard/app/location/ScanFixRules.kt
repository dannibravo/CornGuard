package com.cornguard.app.location

/**
 * Which location a scan uses, out of the updates that arrive while the camera is open. Ages are in
 * milliseconds. Pure Kotlin, unit-tested (ScanFixRulesTest).
 */
object ScanFixRules {

    /**
     * Good enough to stop waiting. The scan is matched to a farm within 100 m, so a fix that may be
     * off by more than half of that is only used when nothing better comes in time.
     */
    const val GOOD_ACCURACY_M = 50f

    /** Older than this is never used: the farmer may be in another field by now. */
    const val MAX_AGE_MS = 2 * 60 * 1000L

    /** How long a good fix is kept when only rough ones follow. After that the farmer may have moved. */
    const val KEEP_GOOD_MS = 10_000L

    /** Negative = stamped in the future (some emulators), so its age can't be trusted. */
    fun isRecent(ageMs: Long): Boolean = ageMs in 0..MAX_AGE_MS

    fun isGood(accuracyM: Float?): Boolean =
        accuracyM != null && accuracyM.isFinite() && accuracyM <= GOOD_ACCURACY_M

    /** Whether a new fix replaces the held one: the newest wins, unless it is rough and the held one is good and fresh. */
    fun replaces(newAccuracyM: Float?, heldAccuracyM: Float?, heldAgeMs: Long): Boolean =
        isGood(newAccuracyM) || !isGood(heldAccuracyM) || heldAgeMs !in 0..KEEP_GOOD_MS
}
