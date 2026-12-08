package com.cornguard.app.ui.map

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The confirmed outbreak an opened alert points at (panel revision 3, D-17), waiting for the Map to
 * zoom to it. Set from a tapped push (MainActivity) or an inbox entry (NotificationsFragment). The Map
 * watches [pending], so an alert opened while the Map is already showing is handled too; [take] hands
 * the id over once.
 */
object OutbreakFocus {
    private val _pending = MutableStateFlow<String?>(null)
    val pending: StateFlow<String?> = _pending.asStateFlow()

    fun request(outbreakId: String) {
        _pending.value = outbreakId
    }

    fun take(): String? = _pending.value?.also { _pending.value = null }
}
