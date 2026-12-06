package com.cornguard.app.ui.map

import com.cornguard.app.data.model.Farm

/** What the Map can show for a farm picked from My Farms. */
enum class FarmFocusKind {
    /** The walked boundary: highlighted as a polygon and fitted on screen. */
    BOUNDARY,

    /** No boundary recorded, but a location: centred on the pin, with a note that no boundary exists. */
    PIN_ONLY,

    /** Neither a boundary nor a location: nothing to show. */
    UNAVAILABLE,
}

/** Decides how the Map can show [farm], from the farm's own stored data (works offline). */
fun focusKindOf(farm: Farm): FarmFocusKind = when {
    farm.hasBoundary -> FarmFocusKind.BOUNDARY
    farm.latitude != null && farm.longitude != null -> FarmFocusKind.PIN_ONLY
    else -> FarmFocusKind.UNAVAILABLE
}

/**
 * The farm the farmer picked on the Profile, waiting for the Map to show it. Holds the farm itself (its
 * name, location and boundary from the phone), so the Map does not need the server to find it.
 * [take] hands it over once, so a farm is not shown again by accident.
 */
object FarmFocus {
    @Volatile
    private var pending: Farm? = null

    fun request(farm: Farm) {
        pending = farm
    }

    fun take(): Farm? {
        val farm = pending
        pending = null
        return farm
    }
}
