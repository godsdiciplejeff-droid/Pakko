package com.example.pakko.domain.model

data class TrackedPackage(
    val id: Long = 0,
    val trackingNumber: String,
    val carrier: Carrier,
    val label: String,
    val status: PackageStatus,
    val createdAt: Long,
    val lastUpdated: Long,
    /** Estimated delivery time in epoch millis, if the carrier provides one. */
    val estimatedDelivery: Long? = null,
    /** Newest first. */
    val events: List<TrackingEvent> = emptyList(),
) {
    val latestEvent: TrackingEvent? get() = events.firstOrNull()
}
