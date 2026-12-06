package com.cornguard.app.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StartLocationTest {

    @Test
    fun aGoodFixIsUsable() {
        assertEquals(GeoPoint(8.47, 124.61), StartLocation.usable(8.47, 124.61, 12f))
    }

    @Test
    fun aFixWithoutAccuracyIsNotUsable() {
        assertNull(StartLocation.usable(8.47, 124.61, null))
    }

    @Test
    fun aRoughFixIsNotUsable() {
        assertNull(StartLocation.usable(8.47, 124.61, StartLocation.MAX_ACCURACY_M + 1f))
    }

    @Test
    fun theLimitItselfIsUsable() {
        assertEquals(GeoPoint(8.47, 124.61), StartLocation.usable(8.47, 124.61, StartLocation.MAX_ACCURACY_M))
    }

    @Test
    fun zeroZeroIsNotUsable() {
        assertNull(StartLocation.usable(0.0, 0.0, 5f))
    }

    @Test
    fun outOfRangeAndNonFiniteValuesAreNotUsable() {
        assertNull(StartLocation.usable(91.0, 124.61, 5f))
        assertNull(StartLocation.usable(8.47, 181.0, 5f))
        assertNull(StartLocation.usable(Double.NaN, 124.61, 5f))
        assertNull(StartLocation.usable(8.47, Double.POSITIVE_INFINITY, 5f))
    }
}
