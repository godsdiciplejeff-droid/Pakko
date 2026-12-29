package com.example.pakko.data.remote

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackingEvent
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.milliseconds

/**
 * Simulated tracker: every call to [track] for the same tracking number advances the
 * package one step along its journey. Roughly one in four tracking numbers hits a
 * weather delay on the way. Progress is kept in memory only, so it restarts when
 * the app process restarts.
 */
@Singleton
class FakeTrackingService @Inject constructor() : TrackingService {

    private val progress = ConcurrentHashMap<String, Int>()

    override suspend fun track(trackingNumber: String, carrier: Carrier): TrackingResult {
        delay(NETWORK_DELAY.milliseconds)
        val timeline = timelineFor(trackingNumber)
        val step = progress.merge(trackingNumber, 0) { old, _ ->
            (old + 1).coerceAtMost(timeline.lastIndex)
        }!!
        val now = System.currentTimeMillis()
        val events = timeline.take(step + 1).mapIndexed { index, s ->
            TrackingEvent(
                status = s.status,
                description = s.description,
                location = s.location,
                detail = s.detail,
                timestamp = now - (step - index) * HOURS_BETWEEN_EVENTS * HOUR_MS,
            )
        }
        val current = timeline[step]
        return TrackingResult(
            status = current.status,
            events = events,
            estimatedDelivery = if (current.status.isFinal) null else eta(current.daysToDelivery),
        )
    }

    private fun timelineFor(trackingNumber: String): List<Step> {
        val delayed = trackingNumber.hashCode().absoluteValue % 4 == 0
        val middle = if (delayed) {
            Step(PackageStatus.EXCEPTION, "Weather delay", "Reno, NV", "Severe weather in the area; ETA updated", 3)
        } else {
            Step(PackageStatus.IN_TRANSIT, "Departed regional hub", "Sacramento Sortation Center, CA", null, 2)
        }
        return listOf(
            Step(PackageStatus.ORDERED, "Label created", null, "Shipper prepared package", 4),
            Step(PackageStatus.IN_TRANSIT, "Arrived at carrier facility", "Reno, NV", null, 3),
            middle,
            Step(PackageStatus.IN_TRANSIT, "Arrived at local facility", "Oakland Local Hub, CA", null, 1),
            Step(PackageStatus.OUT_FOR_DELIVERY, "Out for delivery", "Oakland, CA", "Loaded onto delivery vehicle", 0),
            Step(PackageStatus.DELIVERED, "Delivered", "Oakland, CA", "Left at front porch", 0),
        )
    }

    /** End of the delivery window ([daysFromNow] days out, 5:30 PM). */
    private fun eta(daysFromNow: Int): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, daysFromNow)
        set(Calendar.HOUR_OF_DAY, 17)
        set(Calendar.MINUTE, 30)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private data class Step(
        val status: PackageStatus,
        val description: String,
        val location: String?,
        val detail: String?,
        val daysToDelivery: Int,
    )

    private companion object {
        const val NETWORK_DELAY = 600L
        const val HOUR_MS = 60 * 60 * 1000L
        const val HOURS_BETWEEN_EVENTS = 5
    }
}
