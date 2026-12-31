package com.example.pakko.ui.auth

import com.example.pakko.data.repository.AuthException
import com.example.pakko.data.repository.AuthState
import com.example.pakko.data.repository.SignUpResult
import com.example.pakko.testing.FakeAuthRepository
import com.example.pakko.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAuthRepository()
    // Lazy so the ViewModel is created after MainDispatcherRule has set Dispatchers.Main.
    private val viewModel by lazy { AuthViewModel(repository) }

    @Test
    fun submit_withInvalidInput_showsFieldErrors_andDoesNotCallRepository() = runTest {
        viewModel.onEmailChange("not-an-email")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals("Enter a valid email", state.emailError)
        assertEquals("Enter your password", state.passwordError)
        assertTrue(repository.signInCalls.isEmpty())
    }

    @Test
    fun signUp_requiresMinimumPasswordLength() = runTest {
        viewModel.onToggleMode()
        viewModel.onEmailChange("me@example.com")
        viewModel.onPasswordChange("123")
        viewModel.onSubmit()

        assertNotNull(viewModel.uiState.value.passwordError)
    }

    @Test
    fun signIn_success_signsInWithTrimmedEmail() = runTest {
        viewModel.onEmailChange("  me@example.com ")
        viewModel.onPasswordChange("secret123")
        viewModel.onSubmit()

        assertEquals(listOf("me@example.com" to "secret123"), repository.signInCalls)
        assertTrue(repository.authState.value is AuthState.SignedIn)
        assertFalse(viewModel.uiState.value.isSubmitting)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun signIn_invalidCredentials_showsFriendlyError() = runTest {
        repository.failure = AuthException.InvalidCredentials()
        viewModel.onEmailChange("me@example.com")
        viewModel.onPasswordChange("wrong")
        viewModel.onSubmit()

        assertEquals("Incorrect email or password", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSubmitting)
        assertTrue(repository.authState.value is AuthState.SignedOut)
    }

    @Test
    fun signIn_unexpectedError_showsGenericMessage() = runTest {
        repository.failure = IllegalStateException("boom")
        viewModel.onEmailChange("me@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.onSubmit()

        assertEquals("Couldn't sign in. Please try again.", viewModel.uiState.value.error)
        assertTrue(repository.authState.value is AuthState.SignedOut)
    }

    @Test
    fun signUp_confirmationRequired_switchesToSignInWithInfo() = runTest {
        repository.signUpResult = SignUpResult.ConfirmationRequired
        viewModel.onToggleMode()
        viewModel.onEmailChange("me@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(AuthMode.SIGN_IN, state.mode)
        assertEquals("", state.password)
        assertNotNull(state.info)
        assertTrue(repository.authState.value is AuthState.SignedOut)
    }
}
