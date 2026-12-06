package com.cornguard.app.location

/**
 * Checks for a farm boundary typed in as coordinates (Option 1, "Enter coordinates"). Pure Kotlin, no
 * Android types, so it is unit-tested directly (ManualBoundaryTest). The boundary is closed
 * automatically from the last corner to the first, the same as a walked boundary.
 */
object ManualBoundary {

    /** Corners needed before a shape can be a farm. */
    const val MIN_POINTS = 3

    /** Most corners the form offers (a real farm rarely needs more; the walked boundary keeps up to 1000). */
    const val MAX_POINTS = 50

    enum class Problem {
        TOO_FEW_POINTS,
        INVALID_COORDINATE,
        REPEATED_CORNER,
        SELF_INTERSECTING,
        TOO_SMALL,
        TOO_LARGE,
    }

    /** Parses a typed latitude or longitude, or null if it is not a number in range. */
    fun parseCoordinate(text: String, isLatitude: Boolean): Double? {
        val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
        if (!value.isFinite()) return null
        val limit = if (isLatitude) 90.0 else 180.0
        return if (value < -limit || value > limit) null else value
    }

    /**
     * Why the corners can't be saved as a farm, or null if they can. Corners are checked in the order
     * they were typed; a null corner (one that did not parse) is reported as an invalid coordinate.
     */
    fun problem(corners: List<GeoPoint?>): Problem? {
        if (corners.size < MIN_POINTS) return Problem.TOO_FEW_POINTS
        if (corners.any { it == null }) return Problem.INVALID_COORDINATE
        val points = corners.map { it!! }
        if (points.zipWithNext().any { (a, b) -> a == b } || points.last() == points.first()) {
            return Problem.REPEATED_CORNER
        }
        if (selfIntersects(points)) return Problem.SELF_INTERSECTING
        val area = FarmGeometry.areaSqM(points)
        return when {
            area < FarmGeometry.MIN_AREA_SQM -> Problem.TOO_SMALL
            area > FarmGeometry.MAX_AREA_SQM -> Problem.TOO_LARGE
            else -> null
        }
    }

    /** True if two edges of the closed boundary cross, ignoring edges that share a corner. */
    fun selfIntersects(points: List<GeoPoint>): Boolean {
        val n = points.size
        for (i in 0 until n) {
            val a1 = points[i]
            val a2 = points[(i + 1) % n]
            for (j in i + 1 until n) {
                // Edges next to each other (sharing a corner) can't cross except by overlapping, which the
                // repeated-corner check already rejects, so skip them.
                if (j == i || (j + 1) % n == i || (i + 1) % n == j) continue
                val b1 = points[j]
                val b2 = points[(j + 1) % n]
                if (segmentsCross(a1, a2, b1, b2)) return true
            }
        }
        return false
    }

    /** Proper crossing test on the flat (lat, lng) plane. Good enough for a few kilometres of farm. */
    private fun segmentsCross(p1: GeoPoint, p2: GeoPoint, q1: GeoPoint, q2: GeoPoint): Boolean {
        fun orient(a: GeoPoint, b: GeoPoint, c: GeoPoint): Double =
            (b.lng - a.lng) * (c.lat - a.lat) - (b.lat - a.lat) * (c.lng - a.lng)
        val d1 = orient(q1, q2, p1)
        val d2 = orient(q1, q2, p2)
        val d3 = orient(p1, p2, q1)
        val d4 = orient(p1, p2, q2)
        return (d1 > 0 && d2 < 0 || d1 < 0 && d2 > 0) && (d3 > 0 && d4 < 0 || d3 < 0 && d4 > 0)
    }
}
