package com.example.pakko.domain.model

enum class PackageStatus(val displayName: String) {
    ORDERED("Ordered"),
    IN_TRANSIT("In transit"),
    OUT_FOR_DELIVERY("Out for delivery"),
    DELIVERED("Delivered"),
    EXCEPTION("Delayed");

    val isFinal: Boolean get() = this == DELIVERED

    /** Index into the 4-step journey: Ordered, Shipped, Out now, Delivered. */
    val journeyStep: Int
        get() = when (this) {
            ORDERED -> 0
            IN_TRANSIT, EXCEPTION -> 1
            OUT_FOR_DELIVERY -> 2
            DELIVERED -> 3
        }
}
