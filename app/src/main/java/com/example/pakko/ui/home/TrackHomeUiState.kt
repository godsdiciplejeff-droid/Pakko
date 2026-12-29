package com.example.pakko.ui.home

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.TrackedPackage

data class TrackFormState(
    val trackingNumber: String = "",
    /** Null until the number matches a known carrier format. */
    val detectedCarrier: Carrier? = null,
    val error: String? = null,
    val isTracking: Boolean = false,
)

data class TrackHomeUiState(
    val form: TrackFormState = TrackFormState(),
    val activeShipments: List<TrackedPackage> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    /** One-off snackbar message. */
    val message: String? = null,
    /** Set after a package is added; the screen navigates to it, then clears this. */
    val openPackageId: Long? = null,
)
