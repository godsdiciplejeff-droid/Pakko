package com.example.pakko.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Mirrors `public.profiles`. */
@Serializable
data class ProfileDto(
    @SerialName("user_id") val userId: String,
    val email: String? = null,
    /** ISO-8601 `timestamptz`. */
    @SerialName("created_at") val createdAt: String,
)
