package com.example.pakko.domain

import com.example.pakko.domain.model.Carrier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarrierDetectorTest {

    @Test
    fun detectsKnownFormats() {
        assertEquals(Carrier.UPS, CarrierDetector.detect("1Z999AA10123456784"))
        assertEquals(Carrier.USPS, CarrierDetector.detect("9400100000000000000000"))
        assertEquals(Carrier.FEDEX, CarrierDetector.detect("784920194821"))
        assertEquals(Carrier.DHL, CarrierDetector.detect("4920184729"))
    }

    @Test
    fun normalizesCaseAndSpaces() {
        assertEquals(Carrier.UPS, CarrierDetector.detect("1z999aa1 0123 456784"))
    }

    @Test
    fun unknownOrEmpty_returnsNull() {
        assertNull(CarrierDetector.detect(""))
        assertNull(CarrierDetector.detect("ABC123"))
    }
}
