package com.example.pakko.data.remote

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackingEvent
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simulated tracker: every call to [track] for the same tracking number advances the
 * package one step along Ordered → In transit → Out for delivery → Delivered.
 * Progress is kept in memory only, so it restarts when the app process restarts.
 */
@Singleton
class FakeTrackingService @Inject constructor() : TrackingService {

    private val progress = ConcurrentHashMap<String, Int>()

    private val timeline = listOf(
        Step(PackageStatus.ORDERED, "Shipping label created", null),
        Step(PackageStatus.IN_TRANSIT, "Departed carrier facility", "Memphis, TN"),
        Step(PackageStatus.IN_TRANSIT, "Arrived at regional hub", "Chicago, IL"),
        Step(PackageStatus.OUT_FOR_DELIVERY, "Out for delivery", "Local facility"),
        Step(PackageStatus.DELIVERED, "Delivered, front door", null),
    )

    override suspend fun track(trackingNumber: String, carrier: Carrier): TrackingResult {
        delay(NETWORK_DELAY_MS)
        val step = progress.merge(trackingNumber, 0) { old, _ ->
            (old + 1).coerceAtMost(timeline.lastIndex)
        }!!
        val now = System.currentTimeMillis()
        val events = timeline.take(step + 1).mapIndexed { index, s ->
            TrackingEvent(
                status = s.status,
                description = "${carrier.displayName}: ${s.description}",
                location = s.location,
                timestamp = now - (step - index) * HOUR_MS,
            )
        }
        return TrackingResult(status = timeline[step].status, events = events)
    }

    private data class Step(val status: PackageStatus, val description: String, val location: String?)

    private companion object {
        const val NETWORK_DELAY_MS = 600L
        const val HOUR_MS = 60 * 60 * 1000L
    }
}
