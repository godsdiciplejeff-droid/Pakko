package com.example.pakko.data.remote.api

import com.example.pakko.data.remote.dto.ProfileDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject
import javax.inject.Singleton

/** REST calls for `public.profiles`. */
@Singleton
class ProfileApi @Inject constructor(
    private val client: HttpClient,
) {

    suspend fun getProfile(userId: String): ProfileDto? =
        client.get(ApiEndpoints.PROFILES) {
            select()
            eq("user_id", userId)
        }.body<List<ProfileDto>>().firstOrNull()
}
