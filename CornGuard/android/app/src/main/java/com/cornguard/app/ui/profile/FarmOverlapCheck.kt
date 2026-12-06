package com.cornguard.app.ui.profile

import android.content.Context
import com.cornguard.app.R
import com.cornguard.app.di.ServiceLocator
import com.cornguard.app.location.GeoPoint
import com.cornguard.app.ui.common.runCatchingCancellable
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The early warning before saving a farm (Stage 4). The server checks the boundary again when the farm is
 * saved, and that check is the one that counts. Offline, or when the check doesn't answer in time, the farm is
 * saved as usual and the server checks it when the phone is back online.
 */
object FarmOverlapCheck {

    private const val CHECK_TIMEOUT_MS = 6_000L

    /** False only when the farmer chooses to go back; true to save. */
    suspend fun confirm(context: Context, boundary: List<GeoPoint>): Boolean {
        val summary = withTimeoutOrNull(CHECK_TIMEOUT_MS) {
            runCatchingCancellable { ServiceLocator.userFarmRepository.checkFarmOverlap(boundary) }.getOrNull()
        } ?: return true
        val (title, message, saveLabel) = when {
            summary.crossOwner > 0 -> Triple(
                R.string.farm_overlap_other_title, R.string.farm_overlap_other_message, R.string.farm_overlap_save_pending,
            )
            summary.sameOwner > 0 -> Triple(
                R.string.farm_overlap_own_title, R.string.farm_overlap_own_message, R.string.farm_overlap_save_anyway,
            )
            else -> return true
        }
        val answer = CompletableDeferred<Boolean>()
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(saveLabel) { _, _ -> answer.complete(true) }
            .setNegativeButton(R.string.farm_overlap_go_back) { _, _ -> answer.complete(false) }
            .setOnCancelListener { answer.complete(false) }
            .show()
        return answer.await()
    }
}
