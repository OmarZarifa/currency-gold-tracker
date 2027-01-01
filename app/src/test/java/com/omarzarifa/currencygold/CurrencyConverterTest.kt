package com.omarzarifa.currencygold

import com.omarzarifa.currencygold.data.MarketRepository
import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.data.model.PriceAlert
import com.omarzarifa.currencygold.domain.AlertEvaluator
import com.omarzarifa.currencygold.domain.CurrencyConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyConverterTest {
    private val usdRates = mapOf(
        "SEK" to 10.0,
        "EUR" to 0.9,
        "SYP" to 12600.0,
    )

    @Test
    fun convertsUsdAndInverse() {
        assertEquals(10.0, CurrencyConverter.rate("USD", "SEK", usdRates)!!, 1e-9)
        assertEquals(0.1, CurrencyConverter.rate("SEK", "USD", usdRates)!!, 1e-9)
        assertEquals(1000.0, CurrencyConverter.convert(100.0, "USD", "SEK", usdRates)!!, 1e-9)
        assertEquals(10.0, CurrencyConverter.convert(100.0, "SEK", "USD", usdRates)!!, 1e-9)
    }

    @Test
    fun convertsCrossPairs() {
        assertEquals(14000.0, CurrencyConverter.rate("EUR", "SYP", usdRates)!!, 1e-6)
        assertEquals(1.0 / 14000.0, CurrencyConverter.rate("SYP", "EUR", usdRates)!!, 1e-9)
        assertEquals(10.0 / 0.9, CurrencyConverter.rate("EUR", "SEK", usdRates)!!, 1e-9)
        assertEquals(0.9 / 10.0, CurrencyConverter.rate("SEK", "EUR", usdRates)!!, 1e-9)
    }

    @Test
    fun sameAndMissingCurrencies() {
        assertEquals(1.0, CurrencyConverter.rate("EUR", "eur", usdRates)!!, 1e-9)
        assertEquals(1.0, CurrencyConverter.rate("USD", "USD", emptyMap())!!, 1e-9)
        assertNull(CurrencyConverter.rate("EUR", "ZZZ", usdRates))
        assertNull(CurrencyConverter.convert(50.0, "ZZZ", "USD", usdRates))
    }

    @Test
    fun pairKeysInRepositoryAndAlertEvaluator() {
        assertEquals(14000.0, MarketRepository.valueOf("PAIR:EUR:SYP", usdRates)!!, 1e-6)
        assertEquals(0.1, MarketRepository.valueOf("PAIR:SEK:USD", usdRates)!!, 1e-9)
        val snap = MarketSnapshot(rates = usdRates)
        assertEquals(14000.0, AlertEvaluator.priceOf("PAIR:EUR:SYP", snap)!!, 1e-6)
        val alert = PriceAlert("p1", "PAIR:EUR:SYP", "EUR/SYP", AlertCondition.ABOVE, 13000.0)
        assertEquals(1, AlertEvaluator.evaluate(listOf(alert), snap, 1000L).size)
    }
}
