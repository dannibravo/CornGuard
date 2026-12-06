package com.cornguard.app.location

/**
 * Decides whether a phone location is good enough to centre the Select on map picker on. Only the
 * starting view uses it: a location never adds corners or changes a boundary. Pure Kotlin, unit-tested
 * (StartLocationTest).
 */
object StartLocation {

    /** Worse than this and the position is too rough to centre a farm map on. */
    const val MAX_ACCURACY_M = 1000f

    /** The point to centre on, or null when the fix is missing, invalid, or too inaccurate. */
    fun usable(lat: Double, lng: Double, accuracyM: Float?): GeoPoint? {
        if (!lat.isFinite() || !lng.isFinite()) return null
        if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return null
        // (0, 0) is the "no fix" value some phones report.
        if (lat == 0.0 && lng == 0.0) return null
        if (accuracyM == null || !accuracyM.isFinite() || accuracyM > MAX_ACCURACY_M) return null
        return GeoPoint(lat, lng)
    }
}
