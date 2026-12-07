package com.cornguard.app.data.repository

import android.net.Uri
import com.cornguard.app.data.model.FarmerDetails
import com.cornguard.app.data.model.FarmingDocumentType
import com.cornguard.app.data.model.IdType
import com.cornguard.app.data.model.VerificationState
import kotlinx.coroutines.flow.Flow

/**
 * Verified Farmer flow (backend: convex/verification.ts). Online only: the steps send data to the server,
 * and the admin decides on the admin website.
 */
interface VerificationRepository {
    /** The signed-in farmer's status, details and latest application; null when signed out or unreachable. */
    fun observeMine(): Flow<VerificationState?>

    suspend fun getMine(): VerificationState?

    /** Step 2. Also creates the profile of a brand-new account. */
    suspend fun saveDetails(details: FarmerDetails)

    /** Step 3: shrinks and uploads the photos, then sends the application. */
    suspend fun submit(
        idType: IdType,
        idFront: Uri,
        idBack: Uri?,
        documentType: FarmingDocumentType,
        documentPages: List<Uri>,
        consent: Boolean,
    )
}
