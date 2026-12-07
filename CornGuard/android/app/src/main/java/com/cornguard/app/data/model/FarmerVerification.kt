package com.cornguard.app.data.model

import androidx.annotation.StringRes
import com.cornguard.app.R

/*
 * Verified Farmer flow: a farmer enters personal and farm information (step 2), sends a valid ID and a
 * farming document (step 3), waits while an admin checks them (step 4), and is approved (step 7) or
 * rejected with a reason they can fix (step 6).
 *
 * KEEP IN SYNC with backend/convex/lib/farmerVerification.ts (codes and which documents fit which tenure).
 */

enum class TenurialStatus(val code: String, @StringRes val label: Int) {
    OWNER("owner", R.string.tenure_owner),
    TENANT("tenant", R.string.tenure_tenant),
    LESSEE("lessee", R.string.tenure_lessee);

    companion object {
        fun fromCode(code: String?): TenurialStatus? = entries.firstOrNull { it.code == code }
    }
}

enum class IdType(val code: String, @StringRes val label: Int) {
    PHILSYS("philsys", R.string.id_type_philsys),
    DRIVERS_LICENSE("drivers_license", R.string.id_type_drivers_license),
    UMID("umid", R.string.id_type_umid),
    PASSPORT("passport", R.string.id_type_passport),
    VOTERS_ID("voters_id", R.string.id_type_voters_id),
    POSTAL_ID("postal_id", R.string.id_type_postal_id),
    PRC_ID("prc_id", R.string.id_type_prc_id),
    SENIOR_CITIZEN_ID("senior_citizen_id", R.string.id_type_senior_citizen_id);

    companion object {
        fun fromCode(code: String?): IdType? = entries.firstOrNull { it.code == code }
    }
}

enum class FarmingDocumentType(val code: String, @StringRes val label: Int) {
    LAND_TITLE("land_title", R.string.doc_type_land_title),
    TAX_DECLARATION("tax_declaration", R.string.doc_type_tax_declaration),
    CLOA("cloa", R.string.doc_type_cloa),
    RSBSA_STUB("rsbsa_stub", R.string.doc_type_rsbsa_stub),
    LANDOWNER_CERTIFICATION("landowner_certification", R.string.doc_type_landowner_certification),
    BARANGAY_MAO_CERTIFICATION("barangay_mao_certification", R.string.doc_type_barangay_mao_certification),
    LEASE_CONTRACT("lease_contract", R.string.doc_type_lease_contract);

    companion object {
        fun fromCode(code: String?): FarmingDocumentType? = entries.firstOrNull { it.code == code }

        /** Which documents fit each tenurial status. */
        fun forTenure(tenure: TenurialStatus): List<FarmingDocumentType> = when (tenure) {
            TenurialStatus.OWNER -> listOf(LAND_TITLE, TAX_DECLARATION, CLOA, RSBSA_STUB)
            TenurialStatus.TENANT -> listOf(LANDOWNER_CERTIFICATION, BARANGAY_MAO_CERTIFICATION, RSBSA_STUB)
            TenurialStatus.LESSEE -> listOf(LEASE_CONTRACT, BARANGAY_MAO_CERTIFICATION)
        }
    }
}

enum class FarmerStatus(val code: String) {
    UNVERIFIED("unverified"), PENDING("pending"), VERIFIED("verified"), REJECTED("rejected");

    companion object {
        fun fromCode(code: String?): FarmerStatus = entries.firstOrNull { it.code == code } ?: UNVERIFIED
    }
}

/** What the farmer fixes after a rejection. */
enum class FixItem(val code: String) {
    DETAILS("details"), ID("id"), DOCUMENT("document");

    companion object {
        fun fromCode(code: String): FixItem? = entries.firstOrNull { it.code == code }
    }
}

object FarmerVerificationLimits {
    /** KEEP IN SYNC with FARMER_VERIFICATION_RULES.maxDocumentPages. */
    const val MAX_DOCUMENT_PAGES = 5
    val NAME_EXTENSIONS = listOf("Jr.", "Sr.", "II", "III", "IV", "V")
}

data class FarmerDetails(
    val firstName: String,
    val middleName: String?,
    val lastName: String,
    val nameExtension: String?,
    val barangay: String,
    val municipality: String,
    val province: String,
    val tenurialStatus: TenurialStatus?,
)

data class VerificationApplication(
    val applicationId: String,
    val status: String,
    val attempt: Int,
    val submittedAt: Long,
    val decidedAt: Long?,
    val idType: IdType?,
    val idTypeLabel: String,
    val documentType: FarmingDocumentType?,
    val documentTypeLabel: String,
    val documentPages: Int,
    val hasIdBack: Boolean,
    val rejectReasonLabel: String?,
    val rejectMessage: String?,
    val fixItems: Set<FixItem>,
)

data class VerificationState(
    val status: FarmerStatus,
    /** An account from before verification existed (it still counts while the backend rule allows it). */
    val legacy: Boolean,
    val verifiedAt: Long?,
    val accountCreatedAt: Long,
    val details: FarmerDetails?,
    val detailsComplete: Boolean,
    val application: VerificationApplication?,
)
