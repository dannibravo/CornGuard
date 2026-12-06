package com.cornguard.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmLimitTest {

    @Test
    fun theLimitIsTenFarms() {
        assertEquals(10, FarmLimit.MAX)
    }

    @Test
    fun anAccountWithFourFarmsCanAddAnother() {
        assertFalse(FarmLimit.isFull(4))
    }

    @Test
    fun anAccountWithNineFarmsCanAddTheTenth() {
        assertFalse(FarmLimit.isFull(9))
    }

    @Test
    fun anAccountWithTenFarmsCannotAddAnEleventh() {
        assertTrue(FarmLimit.isFull(10))
    }

    @Test
    fun anAccountAboveTheLimitStaysBlocked() {
        assertTrue(FarmLimit.isFull(11))
    }

    @Test
    fun anAccountWithNoFarmsCanAddOne() {
        assertFalse(FarmLimit.isFull(0))
    }
}
