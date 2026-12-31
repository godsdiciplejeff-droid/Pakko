package com.example.pakko.domain.model

/** The signed-in user's row in `public.profiles`. */
data class Profile(
    /** Supabase auth user id (uuid). */
    val userId: String,
    val email: String?,
    /** Epoch millis. */
    val createdAt: Long,
)
