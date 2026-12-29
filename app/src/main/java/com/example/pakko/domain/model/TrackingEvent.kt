package com.example.pakko.domain.model

data class TrackingEvent(
    val id: Long = 0,
    val status: PackageStatus,
    val description: String,
    val location: String?,
    val timestamp: Long,
)
