package com.example.pakko.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.AlertRepository
import com.example.pakko.data.repository.AuthRepository
import com.example.pakko.data.repository.AuthState
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.data.repository.ProfileRepository
import com.example.pakko.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PakkoAppUiState(
    val authState: AuthState = AuthState.Loading,
    val profile: Profile? = null,
    val activeCount: Int = 0,
    val unreadAlerts: Int = 0,
)

/** App-shell state: auth gate, the signed-in profile, the header's "N active" pill and the Alerts tab badge. */
@HiltViewModel
class PakkoAppViewModel @Inject constructor(
    packageRepository: PackageRepository,
    alertRepository: AlertRepository,
    private val authRepository: AuthRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    val uiState: StateFlow<PakkoAppUiState> =
        combine(
            authRepository.authState,
            profileRepository.observeCurrentProfile(),
            packageRepository.observePackages(),
            alertRepository.observeUnreadCount(),
        ) { auth, profile, packages, unread ->
            PakkoAppUiState(
                authState = auth,
                profile = profile,
                activeCount = packages.count { !it.status.isFinal },
                unreadAlerts = unread,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PakkoAppUiState())

    fun onSignOut() {
        viewModelScope.launch {
            try {
                authRepository.signOut()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Local sign-out still clears the session even if revoking the token fails.
            }
        }
    }
}
