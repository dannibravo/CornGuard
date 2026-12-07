package com.cornguard.app.data.repository.convex

import android.net.Uri
import com.cornguard.app.data.local.ProfileAreaStore
import com.cornguard.app.data.model.FarmerDetails
import com.cornguard.app.data.model.FarmerStatus
import com.cornguard.app.data.model.FarmingDocumentType
import com.cornguard.app.data.model.FixItem
import com.cornguard.app.data.model.IdType
import com.cornguard.app.data.model.TenurialStatus
import com.cornguard.app.data.model.VerificationApplication
import com.cornguard.app.data.model.VerificationState
import com.cornguard.app.data.remote.convex.ConvexFileUploader
import com.cornguard.app.data.remote.convex.CornGuardConvexClient
import com.cornguard.app.data.remote.convex.VerificationStateDto
import com.cornguard.app.data.remote.convex.convexArgs
import com.cornguard.app.data.remote.convex.execute
import com.cornguard.app.data.remote.convex.observe
import com.cornguard.app.data.remote.convex.queryOnce
import com.cornguard.app.data.repository.VerificationRepository
import com.cornguard.app.util.PhotoShrinker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonElement

class ConvexVerificationRepository(
    private val client: CornGuardConvexClient,
    private val uploader: ConvexFileUploader,
    private val shrinker: PhotoShrinker,
    private val areaStore: ProfileAreaStore,
    private val currentUid: () -> String?,
) : VerificationRepository {

    override fun observeMine(): Flow<VerificationState?> =
        client.observe<VerificationStateDto?>("verification:mine", convexArgs(), fallback = null).map { it?.toState() }

    override suspend fun getMine(): VerificationState? =
        client.queryOnce<VerificationStateDto?>("verification:mine", convexArgs())?.toState()

    override suspend fun saveDetails(details: FarmerDetails) {
        client.execute(
            "verification:saveDetails",
            convexArgs(
                "firstName" to details.firstName,
                "middleName" to details.middleName?.ifBlank { null },
                "lastName" to details.lastName,
                "nameExtension" to details.nameExtension?.ifBlank { null },
                "barangay" to details.barangay,
                "municipality" to details.municipality,
                "province" to details.province,
                "tenurialStatus" to requireNotNull(details.tenurialStatus).code,
            )
        )
        // The Scan screen files scans under the Settings area: keep its offline copy current.
        currentUid()?.let { areaStore.put(it, details.barangay, details.municipality, details.province) }
    }

    override suspend fun submit(
        idType: IdType,
        idFront: Uri,
        idBack: Uri?,
        documentType: FarmingDocumentType,
        documentPages: List<Uri>,
        consent: Boolean,
    ) {
        suspend fun upload(uri: Uri): String {
            val path = shrinker.shrink(uri)
            try {
                return uploader.uploadImage(path) ?: error("A photo couldn't be read. Please add it again.")
            } finally {
                shrinker.discard(path)
            }
        }
        val frontId = upload(idFront)
        val backId = idBack?.let { upload(it) }
        val pageIds = documentPages.map { upload(it) }
        client.mutation<JsonElement?>(
            "verification:submit",
            convexArgs(
                "idType" to idType.code,
                "idFrontId" to frontId,
                "idBackId" to backId,
                "documentType" to documentType.code,
                "documentPageIds" to pageIds,
                "consent" to consent,
            )
        )
    }

    private fun VerificationStateDto.toState(): VerificationState {
        val d = details
        val hasDetails = d.firstName != null || d.lastName != null
        return VerificationState(
            status = FarmerStatus.fromCode(status),
            legacy = legacy,
            verifiedAt = verifiedAt?.toLong(),
            accountCreatedAt = accountCreatedAt.toLong(),
            details = if (!hasDetails && d.barangay.isNullOrBlank()) null else FarmerDetails(
                firstName = d.firstName.orEmpty(),
                middleName = d.middleName,
                lastName = d.lastName.orEmpty(),
                nameExtension = d.nameExtension,
                barangay = d.barangay.orEmpty(),
                municipality = d.municipality.orEmpty(),
                province = d.province.orEmpty(),
                tenurialStatus = TenurialStatus.fromCode(d.tenurialStatus),
            ),
            detailsComplete = detailsComplete,
            application = application?.let { a ->
                VerificationApplication(
                    applicationId = a.applicationId,
                    status = a.status,
                    attempt = a.attempt.toInt(),
                    submittedAt = a.submittedAt.toLong(),
                    decidedAt = a.decidedAt?.toLong(),
                    idType = IdType.fromCode(a.idType),
                    idTypeLabel = a.idTypeLabel,
                    documentType = FarmingDocumentType.fromCode(a.documentType),
                    documentTypeLabel = a.documentTypeLabel,
                    documentPages = a.documentPages.toInt(),
                    hasIdBack = a.hasIdBack,
                    rejectReasonLabel = a.rejectReasonLabel,
                    rejectMessage = a.rejectMessage,
                    fixItems = a.fixItems.mapNotNull { FixItem.fromCode(it) }.toSet(),
                )
            },
        )
    }
}
