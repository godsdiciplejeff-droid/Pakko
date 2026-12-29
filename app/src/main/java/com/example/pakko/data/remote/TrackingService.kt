package com.example.pakko.data.remote

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackingEvent

/**
 * Source of live tracking data. Swap `FakeTrackingService` for a real carrier/aggregator
 * API implementation in the Hilt module when one is available.
 */
interface TrackingService {
    suspend fun track(trackingNumber: String, carrier: Carrier): TrackingResult
}

data class TrackingResult(
    val status: PackageStatus,
    /** Full event history, oldest first. */
    val events: List<TrackingEvent>,
    /** Estimated delivery in epoch millis; null once delivered or if unknown. */
    val estimatedDelivery: Long?,
)
