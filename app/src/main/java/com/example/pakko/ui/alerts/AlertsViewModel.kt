package com.example.pakko.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.AlertRepository
import com.example.pakko.domain.model.Alert
import com.example.pakko.domain.model.PackageStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AlertFilter { ALL, UNREAD, OUT_FOR_DELIVERY }

data class AlertsUiState(
    val alerts: List<Alert> = emptyList(),
    val filter: AlertFilter = AlertFilter.ALL,
    val unreadCount: Int = 0,
    val isLoading: Boolean = true,
)

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val repository: AlertRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(AlertFilter.ALL)

    val uiState: StateFlow<AlertsUiState> =
        combine(repository.observeAlerts(), filter) { alerts, filter ->
            AlertsUiState(
                alerts = alerts.filter { it.matches(filter) },
                filter = filter,
                unreadCount = alerts.count { !it.isRead },
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlertsUiState())

    fun onFilterChange(value: AlertFilter) {
        filter.value = value
    }

    fun onAlertOpened(alert: Alert) {
        if (!alert.isRead) viewModelScope.launch { repository.markRead(alert.id) }
    }

    fun onMarkAllRead() {
        viewModelScope.launch { repository.markAllRead() }
    }

    private fun Alert.matches(filter: AlertFilter) = when (filter) {
        AlertFilter.ALL -> true
        AlertFilter.UNREAD -> !isRead
        AlertFilter.OUT_FOR_DELIVERY -> status == PackageStatus.OUT_FOR_DELIVERY
    }
}
