package com.example.pakko.data.repository

import com.example.pakko.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    /** The signed-in user's profile; null when signed out or not yet loaded. */
    fun observeCurrentProfile(): Flow<Profile?>

    suspend fun getProfile(userId: String): Profile?
}
