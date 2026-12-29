package com.example.pakko.domain.model

data class TrackingEvent(
    val id: Long = 0,
    val status: PackageStatus,
    /** Short headline, e.g. "Arrived at local facility". */
    val description: String,
    val location: String?,
    /** Optional extra detail, e.g. "Loaded onto delivery vehicle". */
    val detail: String? = null,
    val timestamp: Long,
)
