package com.cornguard.app.ui.map

import com.cornguard.app.data.local.db.entity.DiagnosisRecordEntity
import com.cornguard.app.data.model.Farm
import com.cornguard.app.location.GeoPoint
import com.cornguard.app.model.DiseaseCode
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

    // ---- farmScanStatus ----

    private val now = 1_800_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    private fun scan(farmId: String?, code: String, daysAgo: Long = 1) = DiagnosisRecordEntity(
        userId = "u1",
        farmId = farmId,
        diseaseCode = code,
        displayLabel = code,
        confidence = 0.9f,
        imageUriOrLocalPath = "x.jpg",
        capturedAt = now - daysAgo * day,
        latitude = null,
        longitude = null,
        barangay = null,
        municipality = null,
        province = null,
        modelVersion = "test",
    )

    @Test
    fun aFarmWithNoScansHasNoStatus() {
        assertEquals(FarmScanStatus.NONE, farmScanStatus(farm(walked), emptyList(), now))
    }

    @Test
    fun onlyHealthyScansMakeItClear() {
        val records = listOf(scan("f1", DiseaseCode.HEALTHY), scan("f1", DiseaseCode.HEALTHY, 3))
        assertEquals(FarmScanStatus.CLEAR, farmScanStatus(farm(walked), records, now))
    }

    @Test
    fun anyDiseaseScanMakesItDisease() {
        val records = listOf(scan("f1", DiseaseCode.HEALTHY), scan("f1", DiseaseCode.COMMON_RUST, 5))
        assertEquals(FarmScanStatus.DISEASE, farmScanStatus(farm(walked), records, now))
    }

    @Test
    fun scansOlderThan28DaysDoNotCount() {
        val records = listOf(scan("f1", DiseaseCode.GRAY_LEAF_SPOT, 29), scan("f1", DiseaseCode.HEALTHY, 28))
        assertEquals(FarmScanStatus.CLEAR, farmScanStatus(farm(walked), records, now))
    }

    @Test
    fun scansFromOtherFarmsOrNoFarmDoNotCount() {
        val records = listOf(scan("f2", DiseaseCode.COMMON_RUST), scan(null, DiseaseCode.COMMON_RUST))
        assertEquals(FarmScanStatus.NONE, farmScanStatus(farm(walked), records, now))
    }

    @Test
    fun anOlderScanMatchesTheFarmsServerId() {
        val synced = farm(walked).copy(cloudFarmId = "cloud-1")
        val records = listOf(scan("cloud-1", DiseaseCode.NORTHERN_LEAF_BLIGHT))
        assertEquals(FarmScanStatus.DISEASE, farmScanStatus(synced, records, now))
    }

    @Test
    fun unknownCodesDoNotCount() {
        val records = listOf(scan("f1", "not_corn"))
        assertEquals(FarmScanStatus.NONE, farmScanStatus(farm(walked), records, now))
    }

    @Test
    fun scansNotSureToBeCornDoNotCount() {
        // D-18: a "Take photo anyway" photo the gate rejected keeps its hidden label; it must not colour the farm.
        val records = listOf(scan("f1", DiseaseCode.COMMON_RUST).copy(cornUnsure = true), scan("f1", DiseaseCode.HEALTHY))
        assertEquals(FarmScanStatus.CLEAR, farmScanStatus(farm(walked), records, now))
        val onlyUnsure = listOf(scan("f1", DiseaseCode.HEALTHY).copy(cornUnsure = true))
        assertEquals(FarmScanStatus.NONE, farmScanStatus(farm(walked), onlyUnsure, now))
    }

    @Test
    fun entriesCarryTheirStatus() {
        val entries = farmMapEntries(listOf(farm(walked)), listOf(scan("f1", DiseaseCode.HEALTHY)), now)
        assertEquals(FarmScanStatus.CLEAR, entries.single().status)
        assertEquals("clear", entries.single().status.json)
    }
}
