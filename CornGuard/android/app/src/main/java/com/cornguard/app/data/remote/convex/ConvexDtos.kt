package com.cornguard.app.data.remote.convex

import kotlinx.serialization.Serializable

/*
 * Shapes returned by the Convex queries in backend/convex. Every number is a float64 on the
 * server, so it's a Double here and converted at the repository boundary. Nullable fields default
 * to null so an absent value decodes cleanly.
 */

@Serializable
data class UserDto(
    val userId: String,
    val email: String? = null,
    val displayName: String? = null,
    val barangay: String = "",
    val municipality: String = "",
    val province: String = "",
    val role: String = "farmer",
    val accountStatus: String = "active",
    /** "fresh" until the first-sign-in tutorial is finished or skipped; older accounts are "done". */
    val onboardingStatus: String = "done",
    val farmIds: List<String> = emptyList()
)

/** verification:mine (Verified Farmer flow). */
@Serializable
data class VerificationStateDto(
    val status: String = "unverified",
    val legacy: Boolean = false,
    val verifiedAt: Double? = null,
    val accountCreatedAt: Double = 0.0,
    val details: FarmerDetailsDto = FarmerDetailsDto(),
    val detailsComplete: Boolean = false,
    val application: VerificationApplicationDto? = null
)

@Serializable
data class FarmerDetailsDto(
    val firstName: String? = null,
    val middleName: String? = null,
    val lastName: String? = null,
    val nameExtension: String? = null,
    val barangay: String? = null,
    val municipality: String? = null,
    val province: String? = null,
    val tenurialStatus: String? = null
)

@Serializable
data class VerificationApplicationDto(
    val applicationId: String,
    val status: String,
    val attempt: Double = 1.0,
    val submittedAt: Double,
    val decidedAt: Double? = null,
    val idType: String = "",
    val idTypeLabel: String = "",
    val documentType: String = "",
    val documentTypeLabel: String = "",
    val documentPages: Double = 0.0,
    val hasIdBack: Boolean = false,
    val rejectReasonLabel: String? = null,
    val rejectMessage: String? = null,
    val fixItems: List<String> = emptyList()
)

/**
 * Overlap counts from farmOverlaps:checkFarmOverlap. Convex sends every number as a decimal ("1.0"), so these are
 * read as Double and converted (reading them as Int failed on the phone).
 */
@Serializable
data class OverlapSummaryDto(val crossOwner: Double, val sameOwner: Double)

@Serializable
data class FarmDto(
    val farmId: String,
    val ownerUserId: String,
    val name: String,
    val barangay: String,
    val municipality: String,
    val province: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** The GPS-walked edge; null for an older pin-only farm. */
    val boundary: List<LatLngDto>? = null,
    val areaSqM: Double? = null,
    val recordedAt: Double? = null,
    /** The app's FarmEntity.localId it was uploaded from; null for farms saved before boundaries. */
    val clientId: String? = null,
    /** Stage 4: "pending_review" or "rejected" when the farm is under review; null when normal. */
    val reviewStatus: String? = null,
    /** An admin's explanation, shown only for a rejected farm (the farmer's own farm). */
    val reviewNote: String? = null
)

@Serializable
data class LatLngDto(val lat: Double, val lng: Double)

@Serializable
data class DiagnosisRecordDto(
    val recordId: String,
    val userId: String,
    val farmId: String? = null,
    val diseaseCode: String,
    val confidence: Double,
    val imageUrl: String? = null,
    val capturedAt: Double,
    val barangay: String,
    val municipality: String,
    val province: String,
    val modelVersion: String,
    val verificationStatus: String,
    val source: String
)

@Serializable
data class PostDto(
    val postId: String,
    val userId: String,
    val linkedDiagnosisRecordId: String? = null,
    val title: String,
    val body: String,
    val diseaseTag: String,
    val imageUrl: String? = null,
    val barangay: String,
    val municipality: String,
    val province: String,
    val verificationStatus: String,
    val moderationStatus: String,
    val upvoteCount: Double,
    val createdAt: Double,
    val authorName: String = "",
    val commentCount: Double = 0.0,
    val likedByMe: Boolean = false,
    val recentComments: List<CommentDto> = emptyList()
)

@Serializable
data class CommentDto(
    val commentId: String,
    val postId: String,
    val userId: String,
    val authorName: String = "",
    val body: String,
    val moderationStatus: String,
    val createdAt: Double
)

@Serializable
data class OccurrenceDto(
    val occurrenceId: String,
    val diseaseCode: String,
    val barangay: String,
    val municipality: String,
    val occurredAt: Double,
    val verificationStatus: String
)

@Serializable
data class NearbyReportDto(
    val postId: String,
    val diseaseTag: String,
    val barangay: String,
    val municipality: String,
    val createdAt: Double,
    val verificationStatus: String
)

@Serializable
data class BarangayStatDto(
    val barangay: String,
    val municipality: String,
    val diseaseCode: String,
    val severityTier: String,
    val weightedScore: Double,
    val distinctFarms: Double,
    val rawReportCount: Double,
    val isActiveOutbreak: Boolean,
    /** "collecting", "provisional" or "established"; absent from older backends. */
    val monitoringStatus: String = "collecting",
    val baselineFarms: Double? = null,
    val lastWeekFarms: Double? = null,
    val dataWeeks: Double = 0.0,
    val historyScans: Double = 0.0,
    val monitoringSince: Double? = null,
    val moderateAt: Double? = null,
    val severeAt: Double? = null,
    /** Fixed-scale map heat; null while collecting, absent from older backends. */
    val intensity: Double? = null,
    /** The calculated level ([severityTier] is capped at what an admin confirmed); absent from older backends. */
    val computedTier: String? = null,
    /** "pending" (under admin review), "confirmed" or null. */
    val validation: String? = null
)

@Serializable
data class MapReportDto(
    /** "active" (last 14 days, counted in the level) or "recent" (14-28 days, drawn faded). */
    val stage: String = "active",
    val recordId: String,
    val diseaseCode: String,
    val confidence: Double,
    val capturedAt: Double,
    val latitude: Double,
    val longitude: Double,
    val barangay: String,
    val municipality: String,
    /** Reporter's profile name only (never email/phone); null if they have none. */
    val reporterName: String? = null,
    /** True for the viewer's own report. */
    val mine: Boolean = false
)

@Serializable
data class CommunityFarmDto(
    val farmId: String,
    val name: String,
    val ownerName: String? = null,
    val barangay: String,
    val municipality: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val boundary: List<LatLngDto> = emptyList(),
    /** Verified disease reports shared from this farm in the last 4 weeks, one row per disease (D-15). */
    val reports: List<FarmReportDto> = emptyList()
)

/** One disease's verified reports shared from a farm (users:communityFarms, D-15). */
@Serializable
data class FarmReportDto(
    val diseaseCode: String,
    val count: Double,
    val latestAt: Double,
    val confidence: Double,
    /** Still inside the outbreak window (it counts toward this week's level). */
    val active: Boolean
)

@Serializable
data class HeatmapDto(
    val areaLabel: String,
    val count: Double,
    val diseaseBreakdown: Map<String, Double>
)

@Serializable
data class NotificationDto(
    val notificationId: String,
    val type: String,
    val recipientUserId: String? = null,
    val areaScope: String? = null,
    val title: String,
    val deliveryStatus: String,
    val createdAt: Double
)

/**
 * A row of `diseaseReferences:list` — one admin-managed treatment guide. The app's bundled
 * snapshot (assets/treatment/guides-snapshot.json) is a list of the same shape.
 */
@Serializable
data class TreatmentGuideDto(
    val diseaseCode: String,
    val displayName: String,
    val symptoms: String = "",
    val causes: String = "",
    val treatmentSteps: String = "",
    val duration: String = "",
    val preventionSteps: String = "",
    val sourceReference: String = "",
    val contentVersion: String = "",
    val updatedAt: Double = 0.0,
    val reviewStatus: String = "unreviewed",
    val reviewedBy: String = "",
    val reviewedAt: Double = 0.0
)

/** A row of `notifications:mine` — the farmer's own inbox, unlike the admin [NotificationDto]. */
@Serializable
data class InboxNotificationDto(
    val notificationId: String,
    val type: String,
    val title: String,
    val message: String,
    val relatedPostId: String? = null,
    val diseaseCode: String? = null,
    /** The confirmed outbreak behind an outbreak alert (alertFocus:forOutbreak); null for other kinds. */
    val outbreakId: String? = null,
    val createdAt: Double,
    val read: Boolean
)
