package com.cornguard.app.location

/**
 * The corners a farmer marks by tapping the map (Select on Map), kept in the order they were tapped.
 * Pure Kotlin, so it is unit-tested directly (SelectedCornersTest). Validation is the existing
 * [ManualBoundary.problem]; this class only keeps the list and ignores accidental double taps.
 */
class SelectedCorners {

    private val points = mutableListOf<GeoPoint>()

    /** Index of the corner the farmer picked for removal, or null. */
    var selected: Int? = null
        private set

    val size: Int get() = points.size

    fun all(): List<GeoPoint> = points.toList()

    /**
     * Adds a corner at the end. Refused (returns false) when the list is full ([ManualBoundary.MAX_POINTS])
     * or when the tap lands within [DUPLICATE_RADIUS_M] of the last corner, which is almost always a
     * double tap rather than a new corner.
     */
    fun add(point: GeoPoint): Boolean {
        if (points.size >= ManualBoundary.MAX_POINTS) return false
        val last = points.lastOrNull()
        if (last != null && FarmGeometry.distanceM(last, point) < DUPLICATE_RADIUS_M) return false
        points += point
        return true
    }

    /** Picks a corner (tap it again to clear the pick). Ignored if [index] is out of range. */
    fun select(index: Int) {
        if (index !in points.indices) return
        selected = if (selected == index) null else index
    }

    /** Removes the last corner (Undo). Returns it, or null if there was none. */
    fun undo(): GeoPoint? {
        if (points.isEmpty()) return null
        val removed = points.removeAt(points.lastIndex)
        if (selected != null && selected !in points.indices) selected = null
        return removed
    }

    /** Removes the picked corner (Remove corner). False if no corner is picked. */
    fun removeSelected(): Boolean {
        val index = selected ?: return false
        points.removeAt(index)
        selected = null
        return true
    }

    /** Done is allowed only with at least 3 corners that pass the same checks as the coordinates screen. */
    fun canFinish(): Boolean = points.size >= ManualBoundary.MIN_POINTS && problem() == null

    /** Why the corners can't be used yet, or null. Corners with fewer than 3 are reported as too few. */
    fun problem(): ManualBoundary.Problem? = ManualBoundary.problem(points)

    /** The corners as one flat array, [lat0, lng0, lat1, lng1, …], in tap order, exact values. */
    fun toFlatArray(): DoubleArray = DoubleArray(points.size * 2) { i ->
        val p = points[i / 2]
        if (i % 2 == 0) p.lat else p.lng
    }

    companion object {
        /** Taps closer than this to the previous corner are ignored as accidental double taps. */
        const val DUPLICATE_RADIUS_M = 1.0

        /** Rebuilds the list from a flat array made by [toFlatArray]; an odd or empty array gives no corners. */
        fun fromFlatArray(flat: DoubleArray?): List<GeoPoint> {
            if (flat == null || flat.size < 2 || flat.size % 2 != 0) return emptyList()
            return (flat.indices step 2).map { GeoPoint(flat[it], flat[it + 1]) }
        }
    }
}
