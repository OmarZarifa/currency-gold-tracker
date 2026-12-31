package com.omarzarifa.currencygold

import com.omarzarifa.currencygold.domain.GoldCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class GoldCalculatorTest {
    @Test
    fun gramPrices() {
        val oz = 3110.34768
        assertEquals(100.0, GoldCalculator.perGram24k(oz), 1e-9)
        assertEquals(87.5, GoldCalculator.perGram21k(oz), 1e-9)
        assertEquals(75.0, GoldCalculator.perGram18k(oz), 1e-9)
    }

    @Test
    fun convertsCurrency() {
        assertEquals(1050.0, GoldCalculator.convert(100.0, 10.5), 1e-9)
    }
}
