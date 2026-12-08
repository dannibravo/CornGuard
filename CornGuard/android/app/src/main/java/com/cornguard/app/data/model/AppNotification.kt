package com.cornguard.app.data.model

/** One entry in the farmer's notification inbox (the Dashboard bell). */
data class AppNotification(
    val notificationId: String,
    val type: String,
    val title: String,
    val message: String,
    val relatedPostId: String?,
    /** Outbreak alerts: the confirmed outbreak the Map zooms to when the alert is opened (D-17). */
    val outbreakId: String? = null,
    val createdAt: Long,
    val read: Boolean
) {
    companion object {
        /** Severe level reached nearby (outbreak warning). */
        const val TYPE_OUTBREAK_ALERT = "outbreak_alert"
        /** Moderate level reached nearby (awareness notice). */
        const val TYPE_DISEASE_AWARENESS = "disease_awareness"
        const val TYPE_COMMUNITY_REPLY = "community_reply"
        /** Verified Farmer flow: the admin's decision (backend verification.decide). */
        const val TYPE_FARMER_VERIFIED = "farmer_verified"
        const val TYPE_FARMER_REJECTED = "farmer_rejected"
    }
}
