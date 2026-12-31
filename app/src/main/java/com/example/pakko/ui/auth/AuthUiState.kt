package com.example.pakko.ui.auth

enum class AuthMode { SIGN_IN, SIGN_UP }

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    /** Error from the server, e.g. invalid credentials. */
    val error: String? = null,
    /** Informational message, e.g. "check your email". */
    val info: String? = null,
    val isSubmitting: Boolean = false,
)
