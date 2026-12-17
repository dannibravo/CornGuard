package com.cornguard.app.location

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanFixRulesTest {

    @Test
    fun aFixIsRecentUpToTwoMinutes() {
        assertTrue(ScanFixRules.isRecent(0))
        assertTrue(ScanFixRules.isRecent(ScanFixRules.MAX_AGE_MS))
        assertFalse(ScanFixRules.isRecent(ScanFixRules.MAX_AGE_MS + 1))
    }

    @Test
    fun aFixStampedInTheFutureIsNotTrusted() {
        assertFalse(ScanFixRules.isRecent(-1))
    }

    @Test
    fun onlyAnAccurateFixEndsTheWait() {
        assertTrue(ScanFixRules.isGood(ScanFixRules.GOOD_ACCURACY_M))
        assertFalse(ScanFixRules.isGood(ScanFixRules.GOOD_ACCURACY_M + 1f))
        assertFalse(ScanFixRules.isGood(null))
        assertFalse(ScanFixRules.isGood(Float.NaN))
    }

    @Test
    fun theNewestGoodFixWins() {
        assertTrue(ScanFixRules.replaces(newAccuracyM = 30f, heldAccuracyM = 5f, heldAgeMs = 1_000))
    }

    @Test
    fun aRoughFixDoesNotReplaceAFreshGoodOne() {
        assertFalse(ScanFixRules.replaces(newAccuracyM = 900f, heldAccuracyM = 10f, heldAgeMs = 1_000))
        assertFalse(ScanFixRules.replaces(newAccuracyM = null, heldAccuracyM = 10f, heldAgeMs = 1_000))
    }

    @Test
    fun aRoughFixReplacesAnOldOrRoughOne() {
        assertTrue(ScanFixRules.replaces(newAccuracyM = 900f, heldAccuracyM = 10f, heldAgeMs = ScanFixRules.KEEP_GOOD_MS + 1))
        assertTrue(ScanFixRules.replaces(newAccuracyM = 900f, heldAccuracyM = 400f, heldAgeMs = 1_000))
    }
}
