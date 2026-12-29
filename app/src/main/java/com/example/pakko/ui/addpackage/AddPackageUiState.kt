package com.example.pakko.ui.addpackage

import com.example.pakko.domain.model.Carrier

data class AddPackageUiState(
    val trackingNumber: String = "",
    val label: String = "",
    val carrier: Carrier = Carrier.UPS,
    val trackingNumberError: String? = null,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    /** Set once the package is saved; the screen navigates away when non-null. */
    val savedPackageId: Long? = null,
)
