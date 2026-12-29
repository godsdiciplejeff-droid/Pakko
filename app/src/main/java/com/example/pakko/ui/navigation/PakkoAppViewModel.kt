package com.example.pakko.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.AlertRepository
import com.example.pakko.data.repository.PackageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class PakkoAppUiState(val activeCount: Int = 0, val unreadAlerts: Int = 0)

/** App-shell state: the header's "N active" pill and the Alerts tab badge. */
@HiltViewModel
class PakkoAppViewModel @Inject constructor(
    packageRepository: PackageRepository,
    alertRepository: AlertRepository,
) : ViewModel() {

    val uiState: StateFlow<PakkoAppUiState> =
        combine(packageRepository.observePackages(), alertRepository.observeUnreadCount()) { packages, unread ->
            PakkoAppUiState(activeCount = packages.count { !it.status.isFinal }, unreadAlerts = unread)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PakkoAppUiState())
}
