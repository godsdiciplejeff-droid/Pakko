package com.example.pakko.data.repository

import com.example.pakko.data.mapper.toDomain
import com.example.pakko.data.remote.api.ProfileApi
import com.example.pakko.domain.model.Profile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import javax.inject.Singleton

/** Reads `public.profiles`. Rows are created by a trigger on `auth.users`, so the app never inserts. */
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi,
    private val authRepository: AuthRepository,
) : ProfileRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentProfile(): Flow<Profile?> =
        authRepository.authState.flatMapLatest { state ->
            if (state !is AuthState.SignedIn) {
                flowOf(null)
            } else {
                flow {
                    // Fall back to the auth email if the profile can't be fetched (e.g. offline).
                    val fallback = Profile(userId = state.userId, email = state.email, createdAt = 0L)
                    emit(fallback)
                    val profile = try {
                        getProfile(state.userId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                    if (profile != null) emit(profile)
                }
            }
        }

    override suspend fun getProfile(userId: String): Profile? =
        profileApi.getProfile(userId)?.toDomain()
}
