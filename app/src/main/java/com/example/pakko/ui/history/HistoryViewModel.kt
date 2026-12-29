package com.example.pakko.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.TrackedPackage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    /** Delivered packages matching the filters, newest delivery first. */
    val packages: List<TrackedPackage> = emptyList(),
    val totalDelivered: Int = 0,
    val query: String = "",
    /** Null means "All". */
    val carrier: Carrier? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: PackageRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val carrier = MutableStateFlow<Carrier?>(null)

    val uiState: StateFlow<HistoryUiState> =
        combine(repository.observePackages(), query, carrier) { packages, query, carrier ->
            val delivered = packages.filter { it.status.isFinal }.sortedByDescending { it.deliveredAt() }
            HistoryUiState(
                packages = delivered.filter { it.matches(query, carrier) },
                totalDelivered = delivered.size,
                query = query,
                carrier = carrier,
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onCarrierChange(value: Carrier?) {
        carrier.value = value
    }

    private fun TrackedPackage.matches(query: String, carrier: Carrier?): Boolean {
        if (carrier != null && this.carrier != carrier) return false
        val q = query.trim()
        return q.isEmpty() || label.contains(q, ignoreCase = true) || trackingNumber.contains(q, ignoreCase = true)
    }
}

/** When the package was delivered (latest event), falling back to its last update. */
fun TrackedPackage.deliveredAt(): Long = latestEvent?.timestamp ?: lastUpdated
