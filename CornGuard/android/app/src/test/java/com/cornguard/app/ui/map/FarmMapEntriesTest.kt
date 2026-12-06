package com.cornguard.app.ui.map

import com.cornguard.app.data.model.Farm
import com.cornguard.app.location.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FarmMapEntriesTest {

    private val walked = listOf(
        GeoPoint(8.1000, 125.1000),
        GeoPoint(8.1000, 125.1010),
        GeoPoint(8.1010, 125.1010),
        GeoPoint(8.1010, 125.1000),
    )

    private fun farm(boundary: List<GeoPoint>?) = Farm(
        farmId = "f1",
        ownerUserId = "u1",
        farmNameOrLabel = "North field",
        barangay = "Batangan",
        municipality = "City of Valencia",
        province = "Bukidnon",
        latitude = 8.1005,
        longitude = 125.1005,
        boundary = boundary,
    )

    @Test
    fun aWalkedFarmKeepsItsBoundaryPoints() {
        val entry = farmMapEntries(listOf(farm(walked))).single()
        assertEquals(walked, entry.boundary)
        assertEquals("North field", entry.name)
        assertEquals(8.1005, entry.latitude!!, 1e-9)
    }

    @Test
    fun aPinOnlyFarmHasNoBoundary() {
        val entry = farmMapEntries(listOf(farm(null))).single()
        assertNull(entry.boundary)
        // The house pin still has its position.
        assertEquals(125.1005, entry.longitude!!, 1e-9)
    }

    @Test
    fun aBoundaryWithFewerThanThreePointsIsNotDrawn() {
        val entry = farmMapEntries(listOf(farm(walked.take(2)))).single()
        assertNull(entry.boundary)
    }

    @Test
    fun eachFarmKeepsItsOwnBoundary() {
        val second = walked.map { GeoPoint(it.lat + 0.02, it.lng) }
        val entries = farmMapEntries(listOf(farm(walked), farm(second).copy(farmId = "f2", farmNameOrLabel = "South")))
        assertEquals(walked, entries[0].boundary)
        assertEquals(second, entries[1].boundary)
        assertEquals("South", entries[1].name)
    }
}
