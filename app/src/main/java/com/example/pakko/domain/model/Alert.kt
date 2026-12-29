package com.example.pakko.domain.model

/** An in-app notification generated when a package gets a new tracking update. */
data class Alert(
    val id: Long = 0,
    val packageId: Long,
    val status: PackageStatus,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
)
