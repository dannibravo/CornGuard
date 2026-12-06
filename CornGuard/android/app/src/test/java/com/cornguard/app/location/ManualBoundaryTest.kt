package com.cornguard.app.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualBoundaryTest {

    // A 100 m × 100 m square near Valencia City, Bukidnon (1° lat ≈ 111,195 m).
    private val lat0 = 7.9
    private val lng0 = 125.1
    private val d = 100.0 / 111_195.0
    private val square = listOf(
        GeoPoint(lat0, lng0),
        GeoPoint(lat0 + d, lng0),
        GeoPoint(lat0 + d, lng0 + d),
        GeoPoint(lat0, lng0 + d),
    )

    @Test
    fun parsesDecimalCoordinatesAndRejectsBadOnes() {
        assertEquals(7.9123, ManualBoundary.parseCoordinate(" 7.9123 ", isLatitude = true)!!, 1e-9)
        assertEquals(7.9123, ManualBoundary.parseCoordinate("7,9123", isLatitude = true)!!, 1e-9)
        assertEquals(-125.5, ManualBoundary.parseCoordinate("-125.5", isLatitude = false)!!, 1e-9)
        assertNull(ManualBoundary.parseCoordinate("", isLatitude = true))
        assertNull(ManualBoundary.parseCoordinate("abc", isLatitude = true))
        assertNull(ManualBoundary.parseCoordinate("NaN", isLatitude = true))
        assertNull(ManualBoundary.parseCoordinate("91", isLatitude = true))
        assertNull(ManualBoundary.parseCoordinate("-90.1", isLatitude = true))
        assertNull(ManualBoundary.parseCoordinate("181", isLatitude = false))
        assertEquals(180.0, ManualBoundary.parseCoordinate("180", isLatitude = false)!!, 1e-9)
    }

    @Test
    fun aValidSquareIsAccepted() {
        assertNull(ManualBoundary.problem(square))
    }

    @Test
    fun fewerThanThreeCornersIsRejected() {
        assertEquals(ManualBoundary.Problem.TOO_FEW_POINTS, ManualBoundary.problem(square.take(2)))
        assertEquals(ManualBoundary.Problem.TOO_FEW_POINTS, ManualBoundary.problem(emptyList()))
    }

    @Test
    fun aCornerThatDidNotParseIsReported() {
        val corners = listOf(square[0], null, square[2], square[3])
        assertEquals(ManualBoundary.Problem.INVALID_COORDINATE, ManualBoundary.problem(corners))
    }

    @Test
    fun repeatedCornersAreRejected() {
        val twice = listOf(square[0], square[0], square[2], square[3])
        assertEquals(ManualBoundary.Problem.REPEATED_CORNER, ManualBoundary.problem(twice))
        // The last corner equal to the first closes the shape twice: also rejected.
        val closed = square + square[0]
        assertEquals(ManualBoundary.Problem.REPEATED_CORNER, ManualBoundary.problem(closed))
    }

    @Test
    fun aBowtieThatCrossesItselfIsRejected() {
        // Corners in the order 1, 3, 2, 4 make two edges cross.
        val bowtie = listOf(square[0], square[2], square[1], square[3])
        assertTrue(ManualBoundary.selfIntersects(bowtie))
        assertEquals(ManualBoundary.Problem.SELF_INTERSECTING, ManualBoundary.problem(bowtie))
    }

    @Test
    fun aSimpleShapeDoesNotCrossItself() {
        assertFalse(ManualBoundary.selfIntersects(square))
    }

    @Test
    fun aTinyShapeIsTooSmall() {
        // About 10 m × 10 m = 100 m², so a 5 m × 5 m square (25 m²) is too small.
        val e = 5.0 / 111_195.0
        val tiny = listOf(GeoPoint(lat0, lng0), GeoPoint(lat0 + e, lng0), GeoPoint(lat0 + e, lng0 + e), GeoPoint(lat0, lng0 + e))
        assertEquals(ManualBoundary.Problem.TOO_SMALL, ManualBoundary.problem(tiny))
    }

    @Test
    fun aHugeShapeIsTooLarge() {
        // About 10 km × 10 km = 100 km² = 10,000 ha, above the 500 ha limit.
        val e = 10_000.0 / 111_195.0
        val huge = listOf(GeoPoint(lat0, lng0), GeoPoint(lat0 + e, lng0), GeoPoint(lat0 + e, lng0 + e), GeoPoint(lat0, lng0 + e))
        assertEquals(ManualBoundary.Problem.TOO_LARGE, ManualBoundary.problem(huge))
    }

    @Test
    fun theSameSquareEnteredInReverseOrderIsStillAFarm() {
        assertNull(ManualBoundary.problem(square.reversed()))
    }
}
