package com.example.pakko.domain.model

data class TrackedPackage(
    val id: Long = 0,
    val trackingNumber: String,
    val carrier: Carrier,
    val label: String,
    val status: PackageStatus,
    val createdAt: Long,
    val lastUpdated: Long,
    val events: List<TrackingEvent> = emptyList(),
)
