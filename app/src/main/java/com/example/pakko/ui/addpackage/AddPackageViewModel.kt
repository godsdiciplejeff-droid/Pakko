package com.example.pakko.ui.addpackage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.domain.model.Carrier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddPackageViewModel @Inject constructor(
    private val repository: PackageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPackageUiState())
    val uiState: StateFlow<AddPackageUiState> = _uiState.asStateFlow()

    fun onTrackingNumberChange(value: String) = _uiState.update {
        it.copy(trackingNumber = value.uppercase().filterNot(Char::isWhitespace), trackingNumberError = null)
    }

    fun onLabelChange(value: String) = _uiState.update { it.copy(label = value) }

    fun onCarrierChange(carrier: Carrier) = _uiState.update { it.copy(carrier = carrier) }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving) return
        val error = validateTrackingNumber(state.trackingNumber)
        if (error != null) {
            _uiState.update { it.copy(trackingNumberError = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                val id = repository.addPackage(
                    trackingNumber = state.trackingNumber,
                    carrier = state.carrier,
                    label = state.label.trim().ifEmpty { state.trackingNumber },
                )
                _uiState.update { it.copy(isSaving = false, savedPackageId = id) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, saveError = e.message ?: "Couldn't save package") }
            }
        }
    }

    private fun validateTrackingNumber(value: String): String? = when {
        value.isBlank() -> "Enter a tracking number"
        value.length < MIN_TRACKING_LENGTH -> "Tracking number looks too short"
        !value.all(Char::isLetterOrDigit) -> "Use letters and numbers only"
        else -> null
    }

    private companion object {
        const val MIN_TRACKING_LENGTH = 8
    }
}
