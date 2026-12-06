package com.cornguard.app.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectedCornersTest {

    // A square about 110 m by 130 m, well apart from each other.
    private val a = GeoPoint(8.4700, 124.6100)
    private val b = GeoPoint(8.4700, 124.6112)
    private val c = GeoPoint(8.4708, 124.6112)
    private val d = GeoPoint(8.4708, 124.6100)

    private fun SelectedCorners.addAll(vararg points: GeoPoint) = points.forEach { add(it) }

    @Test
    fun cornersKeepTheOrderTheyWereTapped() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        assertEquals(listOf(a, b, c), s.all())
    }

    @Test
    fun aTapOnTopOfTheLastCornerIsIgnored() {
        val s = SelectedCorners()
        assertTrue(s.add(a))
        assertFalse("a double tap must not add a second corner", s.add(a))
        assertEquals(1, s.size)
    }

    @Test
    fun aTapWithinOneMetreOfTheLastCornerIsIgnored() {
        val s = SelectedCorners()
        s.add(a)
        assertFalse(s.add(GeoPoint(a.lat + 0.000001, a.lng)))
        assertEquals(1, s.size)
    }

    @Test
    fun undoRemovesTheLastCorner() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        assertEquals(c, s.undo())
        assertEquals(listOf(a, b), s.all())
    }

    @Test
    fun undoOnAnEmptyListDoesNothing() {
        assertNull(SelectedCorners().undo())
    }

    @Test
    fun removeCornerNeedsAPickedCorner() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        assertFalse(s.removeSelected())
        assertEquals(3, s.size)
    }

    @Test
    fun removeCornerRemovesThePickedCornerAndKeepsTheRest() {
        val s = SelectedCorners().apply { addAll(a, b, c, d) }
        s.select(1)
        assertTrue(s.removeSelected())
        assertEquals(listOf(a, c, d), s.all())
        assertNull(s.selected)
    }

    @Test
    fun tappingAPickedCornerAgainClearsThePick() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        s.select(0)
        s.select(0)
        assertNull(s.selected)
    }

    @Test
    fun selectingAnOutOfRangeCornerIsIgnored() {
        val s = SelectedCorners().apply { addAll(a, b) }
        s.select(5)
        assertNull(s.selected)
    }

    @Test
    fun undoClearsAPickThatNoLongerExists() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        s.select(2)
        s.undo()
        assertNull(s.selected)
    }

    @Test
    fun aMaximumOfFiftyCornersIsEnforced() {
        val s = SelectedCorners()
        for (i in 0 until 50) {
            assertTrue("corner ${i + 1} should be accepted", s.add(GeoPoint(8.47 + i * 0.0001, 124.61)))
        }
        assertFalse("the 51st corner is refused", s.add(GeoPoint(8.6, 124.7)))
        assertEquals(50, s.size)
    }

    @Test
    fun doneNeedsThreeCorners() {
        val s = SelectedCorners().apply { addAll(a, b) }
        assertFalse(s.canFinish())
        s.add(c)
        assertTrue(s.canFinish())
    }

    @Test
    fun threeCornersMakeAValidFarm() {
        val s = SelectedCorners().apply { addAll(a, b, c) }
        assertNull(s.problem())
        assertTrue(s.canFinish())
    }

    @Test
    fun aSelfCrossingOutlineCannotBeFinished() {
        // Corners 1 and 3 swap, so the outline crosses itself.
        val s = SelectedCorners().apply { addAll(a, c, b, d) }
        assertEquals(ManualBoundary.Problem.SELF_INTERSECTING, s.problem())
        assertFalse(s.canFinish())
    }

    @Test
    fun aFlatArrayKeepsEveryValueAndTheOrder() {
        val s = SelectedCorners().apply { addAll(a, b, c, d) }
        val back = SelectedCorners.fromFlatArray(s.toFlatArray())
        assertEquals(s.all(), back)
    }

    @Test
    fun aBadFlatArrayGivesNoCorners() {
        assertTrue(SelectedCorners.fromFlatArray(null).isEmpty())
        assertTrue(SelectedCorners.fromFlatArray(doubleArrayOf(1.0, 2.0, 3.0)).isEmpty())
    }

    @Test
    fun aCornerRepeatedAtTheEndIsRejectedWhenFinishing() {
        // Corner 4 is exactly corner 1: the outline would close on itself.
        val s = SelectedCorners().apply { addAll(a, b, c, a) }
        assertEquals(ManualBoundary.Problem.REPEATED_CORNER, s.problem())
        assertFalse(s.canFinish())
    }

    @Test
    fun fiveCornersKeepAllFive() {
        val e = GeoPoint(8.4704, 124.6106)
        val s = SelectedCorners().apply { addAll(a, b, c, d, e) }
        assertEquals(5, s.size)
        assertEquals(e, s.all().last())
    }
}
