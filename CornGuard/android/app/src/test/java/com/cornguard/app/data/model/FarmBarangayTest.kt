package com.cornguard.app.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmBarangayTest {

    private fun farm(barangay: String, municipality: String) = Farm(
        farmId = "f1",
        ownerUserId = "u1",
        farmNameOrLabel = "Test",
        barangay = barangay,
        municipality = municipality,
        province = if (barangay.isBlank()) "" else "Bukidnon",
        latitude = 8.4,
        longitude = 124.6,
    )

    @Test
    fun aFarmWithABarangayHasOne() {
        assertTrue(farm("Batangan", "City of Valencia").hasBarangay)
    }

    @Test
    fun aFarmOutsideCoverageHasNoBarangay() {
        // Saved with empty location fields: never a guessed barangay or a Bukidnon placeholder.
        assertFalse(farm("", "").hasBarangay)
    }
}
