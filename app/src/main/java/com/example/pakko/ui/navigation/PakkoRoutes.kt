package com.example.pakko.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object PackageListRoute

@Serializable
data class PackageDetailRoute(val packageId: Long)

@Serializable
data object AddPackageRoute
