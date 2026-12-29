package com.example.pakko.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.domain.CarrierDetector
import com.example.pakko.domain.model.Carrier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrackHomeViewModel @Inject constructor(
    private val repository: PackageRepository,
) : ViewModel() {

    private val form = MutableStateFlow(TrackFormState())
    private val transient = MutableStateFlow(Transient())

    private data class Transient(val isRefreshing: Boolean = false, val message: String? = null, val openPackageId: Long? = null)

    val uiState: StateFlow<TrackHomeUiState> =
        combine(repository.observePackages(), form, transient) { packages, form, t ->
            TrackHomeUiState(
                form = form,
                activeShipments = packages.filterNot { it.status.isFinal },
                isLoading = false,
                isRefreshing = t.isRefreshing,
                message = t.message,
                openPackageId = t.openPackageId,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrackHomeUiState())

    fun onTrackingNumberChange(value: String) {
        val normalized = value.uppercase().filterNot(Char::isWhitespace)
        form.update { it.copy(trackingNumber = normalized, detectedCarrier = CarrierDetector.detect(normalized), error = null) }
    }

    fun onTrack() {
        val state = form.value
        if (state.isTracking) return
        validate(state.trackingNumber)?.let { error ->
            form.update { it.copy(error = error) }
            return
        }
        val carrier = state.detectedCarrier ?: Carrier.OTHER
        viewModelScope.launch {
            form.update { it.copy(isTracking = true) }
            try {
                val id = repository.addPackage(state.trackingNumber, carrier, defaultLabel(carrier, state.trackingNumber))
                form.value = TrackFormState()
                transient.update { it.copy(openPackageId = id) }
            } catch (e: Exception) {
                form.update { it.copy(isTracking = false, error = e.message ?: "Couldn't track package") }
            }
        }
    }

    fun onRefresh() {
        if (transient.value.isRefreshing) return
        viewModelScope.launch {
            transient.update { it.copy(isRefreshing = true) }
            try {
                repository.refreshAll()
            } catch (e: Exception) {
                transient.update { it.copy(message = e.message ?: "Refresh failed") }
            } finally {
                transient.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun onScanClick() = transient.update { it.copy(message = "Barcode scanning is coming soon") }

    fun onMessageShown() = transient.update { it.copy(message = null) }

    fun onPackageOpened() = transient.update { it.copy(openPackageId = null) }

    private fun validate(value: String): String? = when {
        value.isBlank() -> "Enter a tracking number"
        value.length < MIN_TRACKING_LENGTH -> "Tracking number looks too short"
        !value.all(Char::isLetterOrDigit) -> "Use letters and numbers only"
        else -> null
    }

    companion object {
        private const val MIN_TRACKING_LENGTH = 8

        /** e.g. "UPS package ··6784" until the user renames it. */
        fun defaultLabel(carrier: Carrier, trackingNumber: String): String {
            val name = if (carrier == Carrier.OTHER) "Package" else "${carrier.displayName} package"
            return "$name ··${trackingNumber.takeLast(4)}"
        }
    }
}
