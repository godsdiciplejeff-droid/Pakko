package com.example.pakko.data.mapper

import com.example.pakko.data.remote.dto.ProfileDto
import com.example.pakko.domain.model.Profile
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun ProfileDto.toDomain(): Profile = Profile(
    userId = userId,
    email = email,
    createdAt = Instant.parse(createdAt).toEpochMilliseconds(),
)
