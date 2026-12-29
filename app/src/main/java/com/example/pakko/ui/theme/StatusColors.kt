package com.example.pakko.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.pakko.domain.model.PackageStatus

/** Colors for a status pill / progress bar / icon badge. */
@Immutable
data class StatusColors(val container: Color, val content: Color, val accent: Color)

@Immutable
data class PakkoStatusPalette(
    val ordered: StatusColors,
    val inTransit: StatusColors,
    val outForDelivery: StatusColors,
    val delivered: StatusColors,
    val delayed: StatusColors,
) {
    fun forStatus(status: PackageStatus): StatusColors = when (status) {
        PackageStatus.ORDERED -> ordered
        PackageStatus.IN_TRANSIT -> inTransit
        PackageStatus.OUT_FOR_DELIVERY -> outForDelivery
        PackageStatus.DELIVERED -> delivered
        PackageStatus.EXCEPTION -> delayed
    }
}

internal val LightStatusPalette = PakkoStatusPalette(
    ordered = StatusColors(OrderedContainer, OrderedContent, OrderedContent),
    inTransit = StatusColors(InTransitContainer, InTransitContent, InTransitAccent),
    outForDelivery = StatusColors(OutForDeliveryContainer, OutForDeliveryContent, PakkoOrange),
    delivered = StatusColors(DeliveredContainer, DeliveredContent, DeliveredContent),
    delayed = StatusColors(DelayedContainer, DelayedContent, DelayedAccent),
)

internal val DarkStatusPalette = PakkoStatusPalette(
    ordered = StatusColors(OrderedContainerDark, OrderedContentDark, OrderedContentDark),
    inTransit = StatusColors(InTransitContainerDark, InTransitContentDark, InTransitAccentDark),
    outForDelivery = StatusColors(OutForDeliveryContainerDark, OutForDeliveryContentDark, PakkoOrangeLight),
    delivered = StatusColors(DeliveredContainerDark, DeliveredContentDark, DeliveredContentDark),
    delayed = StatusColors(DelayedContainerDark, DelayedContentDark, DelayedAccentDark),
)

internal val LocalStatusPalette = staticCompositionLocalOf { LightStatusPalette }

object PakkoTheme {
    val statusColors: PakkoStatusPalette
        @Composable @ReadOnlyComposable get() = LocalStatusPalette.current
}
