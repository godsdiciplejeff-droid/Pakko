package com.example.pakko.data.mapper

import com.example.pakko.data.local.entity.AlertEntity
import com.example.pakko.data.local.entity.PackageEntity
import com.example.pakko.data.local.entity.PackageWithEvents
import com.example.pakko.data.local.entity.TrackingEventEntity
import com.example.pakko.domain.model.Alert
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.domain.model.TrackingEvent

fun PackageEntity.toDomain(events: List<TrackingEvent> = emptyList()) = TrackedPackage(
    id = id,
    trackingNumber = trackingNumber,
    carrier = carrier,
    label = label,
    status = status,
    createdAt = createdAt,
    lastUpdated = lastUpdated,
    estimatedDelivery = estimatedDelivery,
    events = events,
)

fun TrackingEventEntity.toDomain() = TrackingEvent(
    id = id,
    status = status,
    description = description,
    location = location,
    detail = detail,
    timestamp = timestamp,
)

/** Events are returned newest first for display. */
fun PackageWithEvents.toDomain() =
    pkg.toDomain(events.map { it.toDomain() }.sortedByDescending { it.timestamp })

fun TrackingEvent.toEntity(packageId: Long) = TrackingEventEntity(
    packageId = packageId,
    status = status,
    description = description,
    location = location,
    detail = detail,
    timestamp = timestamp,
)

fun AlertEntity.toDomain() = Alert(
    id = id,
    packageId = packageId,
    status = status,
    title = title,
    message = message,
    timestamp = timestamp,
    isRead = isRead,
)
