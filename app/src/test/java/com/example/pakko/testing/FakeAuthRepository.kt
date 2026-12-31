package com.example.pakko.testing

import com.example.pakko.data.repository.AuthRepository
import com.example.pakko.data.repository.AuthState
import com.example.pakko.data.repository.SignUpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAuthRepository(
    var signUpResult: SignUpResult = SignUpResult.SignedIn,
) : AuthRepository {

    private val state = MutableStateFlow<AuthState>(AuthState.SignedOut)
    override val authState: StateFlow<AuthState> = state

    /** When set, sign-in/sign-up throw this instead of succeeding. */
    var failure: Exception? = null
    val signInCalls = mutableListOf<Pair<String, String>>()

    override suspend fun signIn(email: String, password: String) {
        signInCalls += email to password
        failure?.let { throw it }
        state.value = AuthState.SignedIn(userId = "user-1", email = email)
    }

    override suspend fun signUp(email: String, password: String): SignUpResult {
        failure?.let { throw it }
        if (signUpResult == SignUpResult.SignedIn) state.value = AuthState.SignedIn(userId = "user-1", email = email)
        return signUpResult
    }

    override suspend fun signOut() {
        state.value = AuthState.SignedOut
    }
}
