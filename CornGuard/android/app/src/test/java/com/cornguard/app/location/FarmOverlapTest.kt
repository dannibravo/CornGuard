package com.cornguard.app.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos

/** The same cases as backend/scripts/farm-overlap.test.mts, so the phone and the server agree. */
class FarmOverlapTest {

    private val originLat = 8.47
    private val originLng = 124.61
    private val mLat = 111_320.0
    private val mLng = 111_320.0 * cos(Math.toRadians(originLat))

    /** An axis-aligned rectangle in metres east (x) and north (y) of the origin, as lat/lng points. */
    private fun rect(x0: Double, y0: Double, x1: Double, y1: Double): List<GeoPoint> {
        fun ll(x: Double, y: Double) = GeoPoint(originLat + y / mLat, originLng + x / mLng)
        return listOf(ll(x0, y0), ll(x1, y0), ll(x1, y1), ll(x0, y1))
    }

    @Test
    fun farAwayFarmsDoNotOverlap() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(1000.0, 0.0, 1100.0, 100.0)).kind)
    }

    @Test
    fun farmsThatOnlyShareAnEdgeDoNotOverlap() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(100.0, 0.0, 200.0, 100.0)).kind)
    }

    @Test
    fun gpsJitterAlongASharedEdgeIsNotAnOverlap() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(99.5, 0.0, 200.0, 100.0)).kind)
    }

    @Test
    fun aSliverOneMetreWideIsNotAnOverlap() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(99.0, 0.0, 200.0, 100.0)).kind)
    }

    @Test
    fun aSmallCornerOverlapIsNotFlagged() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 10.0, 10.0), rect(9.0, 9.0, 20.0, 20.0)).kind)
    }

    @Test
    fun partialOverlapIsPartial() {
        val r = FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(50.0, 0.0, 150.0, 100.0))
        assertEquals(FarmOverlap.Kind.PARTIAL, r.kind)
        assertTrue("overlap ${r.overlapM2}", r.overlapM2 > 4000 && r.overlapM2 < 5000)
    }

    @Test
    fun aNarrowButSubstantialOverlapIsNotIgnored() {
        // A 3 m wide strip along a 100 m edge.
        val r = FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(97.0, 0.0, 200.0, 100.0))
        assertEquals(FarmOverlap.Kind.PARTIAL, r.kind)
        assertTrue("overlap ${r.overlapM2}", r.overlapM2 >= 10.0)
    }

    @Test
    fun aNewFarmInsideAnExistingFarmIsContained() {
        assertEquals(FarmOverlap.Kind.CONTAINED, FarmOverlap.overlapOf(rect(30.0, 30.0, 50.0, 50.0), rect(0.0, 0.0, 100.0, 100.0)).kind)
    }

    @Test
    fun aNewFarmThatContainsAnExistingFarmContains() {
        assertEquals(FarmOverlap.Kind.CONTAINS, FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(30.0, 30.0, 50.0, 50.0)).kind)
    }

    @Test
    fun identicalFarmsAreSameArea() {
        assertEquals(FarmOverlap.Kind.SAME_AREA, FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0), rect(0.0, 0.0, 100.0, 100.0)).kind)
    }

    @Test
    fun fewerThanThreeCornersNeverOverlap() {
        assertNull(FarmOverlap.overlapOf(rect(0.0, 0.0, 100.0, 100.0).take(2), rect(0.0, 0.0, 100.0, 100.0)).kind)
    }
}
