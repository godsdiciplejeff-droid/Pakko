package com.example.pakko.ui

import com.example.pakko.domain.model.Alert
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.domain.model.TrackingEvent

/** Sample data for Compose previews, mirroring the Stitch mockups. Times are relative to "now". */
internal object PreviewData {
    private val now = System.currentTimeMillis()
    private const val MIN = 60_000L
    private const val HOUR = 60 * MIN
    private const val DAY = 24 * HOUR

    private fun todayAt(hour: Int, minute: Int) = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, hour); set(java.util.Calendar.MINUTE, minute)
    }.timeInMillis

    val sonyEvents = listOf(
        TrackingEvent(5, PackageStatus.OUT_FOR_DELIVERY, "Out for delivery", "Oakland, CA", "Loaded onto delivery vehicle", now - 14 * MIN),
        TrackingEvent(4, PackageStatus.IN_TRANSIT, "Arrived at local facility", "Oakland Local Hub, CA", null, now - 5 * HOUR),
        TrackingEvent(3, PackageStatus.IN_TRANSIT, "Departed regional hub", "Sacramento Sortation Center, CA", null, now - 15 * HOUR),
        TrackingEvent(2, PackageStatus.IN_TRANSIT, "Arrived at carrier facility", "Reno, NV", null, now - 24 * HOUR),
        TrackingEvent(1, PackageStatus.ORDERED, "Label created", null, "Shipper prepared package", now - 2 * DAY),
    )

    val sony = TrackedPackage(
        1, "1Z999AA10123456784", Carrier.UPS, "Sony WH-1000XM5", PackageStatus.OUT_FOR_DELIVERY,
        now - 2 * DAY, now - 14 * MIN, estimatedDelivery = todayAt(17, 30), events = sonyEvents,
    )

    val active = listOf(
        sony,
        TrackedPackage(
            2, "784920194821", Carrier.FEDEX, "Mechanical Keyboard", PackageStatus.IN_TRANSIT, now - 3 * DAY, now - 2 * HOUR,
            estimatedDelivery = now + 2 * DAY,
            events = listOf(TrackingEvent(6, PackageStatus.IN_TRANSIT, "Arrived at Oakland Hub", "Oakland, CA", null, now - 2 * HOUR)),
        ),
        TrackedPackage(
            3, "9400111899223344455", Carrier.USPS, "HEPA Filter Twin Pack", PackageStatus.EXCEPTION, now - 4 * DAY, now - 5 * HOUR,
            estimatedDelivery = now + 3 * DAY,
            events = listOf(TrackingEvent(7, PackageStatus.EXCEPTION, "Weather delay", "Reno, NV", null, now - 5 * HOUR)),
        ),
    )

    private fun delivered(id: Long, number: String, carrier: Carrier, label: String, daysAgo: Int, detail: String) =
        TrackedPackage(
            id, number, carrier, label, PackageStatus.DELIVERED, now - (daysAgo + 3) * DAY, now - daysAgo * DAY,
            events = listOf(TrackingEvent(id * 10, PackageStatus.DELIVERED, "Delivered", "Oakland, CA", detail, now - daysAgo * DAY)),
        )

    val delivered = listOf(
        delivered(10, "1Z882BB20912340012", Carrier.UPS, "Ceramic Pour-Over Kettle", 1, "Left at front porch"),
        delivered(11, "9205590175547700001", Carrier.USPS, "Merino Wool Beanie", 10, "Placed in mailbox"),
        delivered(12, "774190228390", Carrier.FEDEX, "USB-C Travel Dock", 33, "Signed by M. Chen"),
        delivered(13, "4920184729", Carrier.DHL, "Espresso Grinder Burrs", 48, "Handed to resident"),
    )

    val alerts = listOf(
        Alert(1, 1, PackageStatus.OUT_FOR_DELIVERY, "Out for delivery", "Sony WH-1000XM5 is out for delivery in Oakland, CA.", now - 14 * MIN),
        Alert(2, 2, PackageStatus.IN_TRANSIT, "Arrived at Oakland Hub", "Mechanical Keyboard reached Oakland, CA.", now - 2 * HOUR),
        Alert(3, 3, PackageStatus.EXCEPTION, "Weather delay notice", "HEPA Filter Twin Pack delayed in Reno, NV.", now - 5 * HOUR),
        Alert(4, 10, PackageStatus.DELIVERED, "Delivered", "Ceramic Pour-Over Kettle left at front porch.", now - DAY, isRead = true),
    )
}
