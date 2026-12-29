package com.example.pakko.ui.navigation

import kotlinx.serialization.Serializable

// Top-level tabs
@Serializable
data object TrackRoute

@Serializable
data object AlertsRoute

@Serializable
data object HistoryRoute

// Full-screen destinations
@Serializable
data class PackageDetailRoute(val packageId: Long)
