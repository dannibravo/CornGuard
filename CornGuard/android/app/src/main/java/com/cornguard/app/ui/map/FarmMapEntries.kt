package com.cornguard.app.ui.map

import com.cornguard.app.data.model.Farm
import com.cornguard.app.location.GeoPoint

/**
 * One of the farmer's farms as the map page needs it. [boundary] is set only for a walked farm with
 * at least 3 points; a pin-only farm has none and keeps just its house pin.
 */
data class FarmMapEntry(
    /** The farm's id on the phone (the server's clientId for a synced farm): what the Map matches on. */
    val id: String,
    val name: String,
    val barangay: String,
    val municipality: String,
    val latitude: Double?,
    val longitude: Double?,
    val boundary: List<GeoPoint>?,
)

/** Converts farms for the map page. Kept free of JSON so it can be unit-tested on the JVM. */
fun farmMapEntries(farms: List<Farm>): List<FarmMapEntry> = farms.map { f ->
    FarmMapEntry(
        id = f.farmId,
        name = f.farmNameOrLabel,
        barangay = f.barangay,
        municipality = f.municipality,
        latitude = f.latitude,
        longitude = f.longitude,
        boundary = f.boundary?.takeIf { f.hasBoundary },
    )
}
