package com.example.pakko.data.repository

import kotlinx.coroutines.flow.Flow

sealed interface AuthState {
    /** Restoring a saved session on startup. */
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val userId: String, val email: String?) : AuthState
}

sealed interface SignUpResult {
    /** Auto-confirm is on; the user is now signed in. */
    data object SignedIn : SignUpResult
    /** The project requires email confirmation before the user can sign in. */
    data object ConfirmationRequired : SignUpResult
}

interface AuthRepository {
    val authState: Flow<AuthState>

    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String): SignUpResult
    suspend fun signOut()
}
