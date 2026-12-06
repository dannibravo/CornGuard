package com.cornguard.app.ui.map

import com.cornguard.app.data.model.Farm
import com.cornguard.app.location.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FarmFocusTest {

    private val walked = listOf(
        GeoPoint(8.4700, 124.6100),
        GeoPoint(8.4700, 124.6112),
        GeoPoint(8.4708, 124.6106),
    )

    private fun farm(
        id: String = "f1",
        boundary: List<GeoPoint>? = walked,
        latitude: Double? = 8.4705,
        longitude: Double? = 124.6106,
    ) = Farm(
        farmId = id,
        ownerUserId = "u1",
        farmNameOrLabel = "North field",
        barangay = "Batangan",
        municipality = "City of Valencia",
        province = "Bukidnon",
        latitude = latitude,
        longitude = longitude,
        boundary = boundary,
    )

    @Test
    fun aWalkedFarmIsShownByItsBoundary() {
        assertEquals(FarmFocusKind.BOUNDARY, focusKindOf(farm()))
    }

    @Test
    fun aFarmWithoutBoundaryIsCentredOnItsPin() {
        assertEquals(FarmFocusKind.PIN_ONLY, focusKindOf(farm(boundary = null)))
    }

    @Test
    fun aBoundaryWithFewerThanThreePointsFallsBackToThePin() {
        assertEquals(FarmFocusKind.PIN_ONLY, focusKindOf(farm(boundary = walked.take(2))))
    }

    @Test
    fun aFarmWithNoBoundaryAndNoLocationCannotBeShown() {
        assertEquals(FarmFocusKind.UNAVAILABLE, focusKindOf(farm(boundary = null, latitude = null, longitude = null)))
    }

    @Test
    fun aFarmWithOnlyOneCoordinateCannotBeShown() {
        assertEquals(FarmFocusKind.UNAVAILABLE, focusKindOf(farm(boundary = null, latitude = 8.47, longitude = null)))
    }

    @Test
    fun theFocusHandsOverTheFarmOnce() {
        FarmFocus.take() // clear anything left by another test
        FarmFocus.request(farm(id = "a"))
        assertEquals("a", FarmFocus.take()?.farmId)
        assertNull("a farm is handed over only once", FarmFocus.take())
    }

    @Test
    fun aSecondRequestReplacesTheFirst() {
        FarmFocus.take()
        FarmFocus.request(farm(id = "a"))
        FarmFocus.request(farm(id = "b"))
        assertEquals("b", FarmFocus.take()?.farmId)
    }

    @Test
    fun theMapEntryKeepsTheFarmIdTheMatchesUse() {
        assertEquals("f1", farmMapEntries(listOf(farm(id = "f1"))).single().id)
    }
}
