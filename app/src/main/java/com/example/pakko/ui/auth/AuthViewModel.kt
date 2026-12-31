package com.example.pakko.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pakko.data.repository.AuthException
import com.example.pakko.data.repository.AuthRepository
import com.example.pakko.data.repository.SignUpResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Email/password sign-in and sign-up. Navigation happens automatically when the session changes. */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value.trim(), emailError = null, error = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, error = null) }

    fun onToggleMode() = _uiState.update {
        it.copy(
            mode = if (it.mode == AuthMode.SIGN_IN) AuthMode.SIGN_UP else AuthMode.SIGN_IN,
            emailError = null,
            passwordError = null,
            error = null,
            info = null,
        )
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val emailError = validateEmail(state.email)
        val passwordError = validatePassword(state.password)
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, info = null) }
            try {
                when (state.mode) {
                    AuthMode.SIGN_IN -> authRepository.signIn(state.email, state.password)
                    AuthMode.SIGN_UP -> when (authRepository.signUp(state.email, state.password)) {
                        SignUpResult.SignedIn -> Unit
                        SignUpResult.ConfirmationRequired -> _uiState.update {
                            it.copy(
                                mode = AuthMode.SIGN_IN,
                                password = "",
                                info = "Check ${state.email} to confirm your account, then sign in.",
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthException) {
                _uiState.update { it.copy(error = e.message) }
            } catch (_: Exception) {
                _uiState.update { it.copy(error = genericError(state.mode)) }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun validateEmail(value: String): String? = when {
        value.isBlank() -> "Enter your email"
        !EMAIL_REGEX.matches(value) -> "Enter a valid email"
        else -> null
    }

    private fun validatePassword(value: String): String? = when {
        value.isEmpty() -> "Enter your password"
        _uiState.value.mode == AuthMode.SIGN_UP && value.length < MIN_PASSWORD_LENGTH ->
            "Use at least $MIN_PASSWORD_LENGTH characters"
        else -> null
    }

    private fun genericError(mode: AuthMode): String = when (mode) {
        AuthMode.SIGN_IN -> "Couldn't sign in. Please try again."
        AuthMode.SIGN_UP -> "Couldn't create account. Please try again."
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
