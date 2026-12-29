package com.example.pakko.domain

import com.example.pakko.domain.model.Carrier

/**
 * Best-effort carrier detection from tracking-number format. Formats overlap in the
 * real world, so the user can still override the result.
 */
object CarrierDetector {

    private val ups = Regex("^1Z[0-9A-Z]{16}$")
    private val usps = Regex("^(9[1-5]\\d{20}|9[1-5]\\d{24}|[A-Z]{2}\\d{9}US)$")
    private val fedex = Regex("^(\\d{12}|\\d{15}|\\d{20})$")
    private val dhl = Regex("^(\\d{10,11}|JJD\\d{18}|JD\\d{18})$")

    fun detect(trackingNumber: String): Carrier? {
        val n = trackingNumber.uppercase().filterNot(Char::isWhitespace)
        return when {
            n.isEmpty() -> null
            ups.matches(n) -> Carrier.UPS
            usps.matches(n) -> Carrier.USPS
            fedex.matches(n) -> Carrier.FEDEX
            dhl.matches(n) -> Carrier.DHL
            else -> null
        }
    }
}
