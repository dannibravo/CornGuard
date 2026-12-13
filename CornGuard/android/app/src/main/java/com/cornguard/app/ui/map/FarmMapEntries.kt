package com.cornguard.app.ui.map

import com.cornguard.app.data.local.db.entity.DiagnosisRecordEntity
import com.cornguard.app.data.model.Farm
import com.cornguard.app.location.GeoPoint
import com.cornguard.app.model.DiseaseCode

/**
 * One of the farmer's farms as the map page needs it. [boundary] is set only for a walked farm with
 * at least 3 points; a pin-only farm has none and keeps just its marker.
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
    /** Its fill in the Farms view while "Disease colours" is on. */
    val status: FarmScanStatus = FarmScanStatus.NONE,
)

/**
 * A farm's status on the map, from the farmer's own scans of the last [FARM_STATUS_WINDOW_MS].
 * [json] is the key the page uses (outbreak-map.html STATUS_FILL): KEEP IN SYNC.
 */
enum class FarmScanStatus(val json: String) {
    /** Scanned, and every scan was healthy (green). */
    CLEAR("clear"),
    /** At least one scan found a disease (red). */
    DISEASE("disease"),
    /** No scans at this farm yet (white). */
    NONE("none"),
}

/** Same window as the map's reports: 28 days. */
const val FARM_STATUS_WINDOW_MS = 28L * 24 * 60 * 60 * 1000

/**
 * [farm]'s status from [records] taken at it (record farmId = the farm's phone id, or its server id
 * for older scans) in the last 28 days before [now]. Codes that are neither a disease nor healthy
 * (e.g. "not a corn leaf") don't count, and neither do scans the corn gate couldn't confirm are corn
 * ([DiagnosisRecordEntity.cornUnsure], D-18): their disease label is never shown.
 */
fun farmScanStatus(farm: Farm, records: List<DiagnosisRecordEntity>, now: Long): FarmScanStatus {
    val ids = setOfNotNull(farm.farmId, farm.cloudFarmId)
    val since = now - FARM_STATUS_WINDOW_MS
    val codes = records
        .filter { it.farmId != null && it.farmId in ids && it.capturedAt >= since && !it.cornUnsure }
        .map { it.diseaseCode }
        .filter { it in DiseaseCode.ALL }
    return when {
        codes.any { it != DiseaseCode.HEALTHY } -> FarmScanStatus.DISEASE
        codes.isNotEmpty() -> FarmScanStatus.CLEAR
        else -> FarmScanStatus.NONE
    }
}

/** Converts farms for the map page. Kept free of JSON so it can be unit-tested on the JVM. */
fun farmMapEntries(
    farms: List<Farm>,
    records: List<DiagnosisRecordEntity> = emptyList(),
    now: Long = System.currentTimeMillis(),
): List<FarmMapEntry> = farms.map { f ->
    FarmMapEntry(
        id = f.farmId,
        name = f.farmNameOrLabel,
        barangay = f.barangay,
        municipality = f.municipality,
        latitude = f.latitude,
        longitude = f.longitude,
        boundary = f.boundary?.takeIf { f.hasBoundary },
        status = farmScanStatus(f, records, now),
    )
}
