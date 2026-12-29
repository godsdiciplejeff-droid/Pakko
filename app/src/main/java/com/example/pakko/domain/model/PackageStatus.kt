package com.example.pakko.domain.model

enum class PackageStatus(val displayName: String) {
    ORDERED("Ordered"),
    IN_TRANSIT("In transit"),
    OUT_FOR_DELIVERY("Out for delivery"),
    DELIVERED("Delivered"),
    EXCEPTION("Exception");

    val isFinal: Boolean get() = this == DELIVERED
}
