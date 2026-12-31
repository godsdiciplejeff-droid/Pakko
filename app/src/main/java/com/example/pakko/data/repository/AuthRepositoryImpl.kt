package com.example.pakko.data.repository

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.runningFold
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: Auth,
) : AuthRepository {

    override val authState: Flow<AuthState> =
        auth.sessionStatus
            .runningFold<SessionStatus, AuthState>(AuthState.Loading) { previous, status ->
                when (status) {
                    is SessionStatus.Authenticated -> AuthState.SignedIn(
                        userId = status.session.user?.id ?: return@runningFold previous,
                        email = status.session.user?.email,
                    )
                    is SessionStatus.NotAuthenticated -> AuthState.SignedOut
                    SessionStatus.Initializing -> AuthState.Loading
                    // A stored session couldn't be refreshed (e.g. offline). Keep the user signed in;
                    // Auth keeps retrying in the background.
                    is SessionStatus.RefreshFailure ->
                        if (previous is AuthState.SignedIn) previous else AuthState.Loading
                }
            }
            .drop(1) // the runningFold seed; sessionStatus always emits its current value
            .distinctUntilChanged()

    /**
     * Verifies the credentials with Supabase Auth (`POST /auth/v1/token?grant_type=password`).
     * Only a valid email/password pair returns a session; [authState] then becomes [AuthState.SignedIn].
     */
    override suspend fun signIn(email: String, password: String) = mapAuthErrors {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signUp(email: String, password: String): SignUpResult = mapAuthErrors {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        // With email confirmation enabled, sign-up returns the user but no session.
        if (auth.currentSessionOrNull() != null) SignUpResult.SignedIn else SignUpResult.ConfirmationRequired
    }

    override suspend fun signOut() = auth.signOut()

    private inline fun <T> mapAuthErrors(block: () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: AuthWeakPasswordException) {
        throw AuthException.WeakPassword()
    } catch (e: AuthRestException) {
        throw when (e.errorCode) {
            AuthErrorCode.InvalidCredentials -> AuthException.InvalidCredentials()
            AuthErrorCode.EmailNotConfirmed -> AuthException.EmailNotConfirmed()
            AuthErrorCode.EmailExists, AuthErrorCode.UserAlreadyExists -> AuthException.EmailAlreadyRegistered()
            AuthErrorCode.WeakPassword -> AuthException.WeakPassword()
            AuthErrorCode.OverRequestRateLimit -> AuthException.RateLimited()
            else -> AuthException.Unknown(e)
        }
    } catch (e: IOException) {
        throw AuthException.Network(e)
    }
}
