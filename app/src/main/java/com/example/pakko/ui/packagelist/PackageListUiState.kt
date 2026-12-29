package com.example.pakko.ui.packagelist

import com.example.pakko.domain.model.TrackedPackage

sealed interface PackageListUiState {
    data object Loading : PackageListUiState
    data class Success(
        val packages: List<TrackedPackage>,
        val isRefreshing: Boolean = false,
        val errorMessage: String? = null,
    ) : PackageListUiState
    data class Error(val message: String) : PackageListUiState
}
