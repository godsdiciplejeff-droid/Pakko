package com.example.pakko.ui.packagedetail

import com.example.pakko.domain.model.TrackedPackage

sealed interface PackageDetailUiState {
    data object Loading : PackageDetailUiState
    data class Success(
        val pkg: TrackedPackage,
        val isRefreshing: Boolean = false,
        val errorMessage: String? = null,
    ) : PackageDetailUiState
    /** The package doesn't exist (e.g. it was just deleted). */
    data object NotFound : PackageDetailUiState
}
