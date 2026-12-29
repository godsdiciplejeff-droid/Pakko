package com.example.pakko.ui

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.domain.model.TrackingEvent

/** Sample data for Compose previews. */
internal object PreviewData {
    private const val NOW = 1_767_000_000_000L
    private const val HOUR = 3_600_000L

    val events = listOf(
        TrackingEvent(3, PackageStatus.OUT_FOR_DELIVERY, "UPS: Out for delivery", "Local facility", NOW),
        TrackingEvent(2, PackageStatus.IN_TRANSIT, "UPS: Arrived at regional hub", "Chicago, IL", NOW - HOUR),
        TrackingEvent(1, PackageStatus.ORDERED, "UPS: Shipping label created", null, NOW - 2 * HOUR),
    )

    val packages = listOf(
        TrackedPackage(1, "1Z999AA10123456784", Carrier.UPS, "New headphones", PackageStatus.OUT_FOR_DELIVERY, NOW, NOW, events),
        TrackedPackage(2, "9400100000000000000000", Carrier.USPS, "Books", PackageStatus.IN_TRANSIT, NOW, NOW),
        TrackedPackage(3, "123456789012", Carrier.FEDEX, "Phone case", PackageStatus.DELIVERED, NOW, NOW),
    )
}
