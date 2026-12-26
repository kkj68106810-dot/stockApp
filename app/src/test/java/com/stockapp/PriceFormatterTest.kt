package com.stockapp

import com.stockapp.domain.PriceFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFormatterTest {
    @Test
    fun formatsUsdAndSignedValues() {
        assertEquals("$141.83", PriceFormatter.usd(141.83))
        assertEquals("+$1.02", PriceFormatter.signedChange(1.02))
        assertEquals("-$1.02", PriceFormatter.signedChange(-1.02))
        assertEquals("+0.72%", PriceFormatter.signedPercent(0.72))
        assertEquals("-1.20%", PriceFormatter.signedPercent(-1.20))
    }

    @Test
    fun formatsCompactKrwFromUsdPrice() {
        assertEquals("₩18.9만", PriceFormatter.compactKrw(141.83, 1332.78))
        assertEquals("1,332.78원", PriceFormatter.usdKrwRate(1332.78))
        assertEquals("₩1,332", PriceFormatter.krw(1332.4))
    }

    @Test
    fun formatsIndexAndVolume() {
        assertEquals("25,187.15", PriceFormatter.index(25187.15))
        assertEquals("116,821,516", PriceFormatter.volume(116821516))
    }
}
