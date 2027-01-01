package com.omarzarifa.currencygold

import com.omarzarifa.currencygold.data.MarketRepository
import com.omarzarifa.currencygold.data.remote.CurrencyApiParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyApiParserTest {
    @Test
    fun parsesFawazFormat() {
        val r = CurrencyApiParser.parseFawaz("""{"date":"2026-12-30","usd":{"sek":10.5,"syp":13000.0,"xau":0.0004}}""")
        assertEquals("2026-12-30", r.date)
        assertEquals(10.5, r.rates["SEK"]!!, 1e-9)
        assertEquals(13000.0, r.rates["SYP"]!!, 1e-9)
    }

    @Test
    fun parsesErApiFormat() {
        val r = CurrencyApiParser.parseErApi("""{"result":"success","rates":{"SEK":10.58,"EUR":0.94}}""")
        assertEquals(10.58, r.rates["SEK"]!!, 1e-9)
    }

    @Test(expected = IllegalArgumentException::class)
    fun erApiFailureThrows() {
        CurrencyApiParser.parseErApi("""{"result":"error"}""")
    }

    @Test
    fun parsesGoldPrice() {
        assertEquals(3577.6, CurrencyApiParser.parseGoldPrice("""{"price":3577.6,"symbol":"XAU"}""")!!, 1e-9)
        assertNull(CurrencyApiParser.parseGoldPrice("""{"symbol":"XAU"}"""))
    }

    @Test
    fun assetValueLookup() {
        val rates = mapOf("SEK" to 10.0, "XAU" to 0.0005)
        assertEquals(10.0, MarketRepository.valueOf("CURRENCY:SEK", rates)!!, 1e-9)
        assertEquals(2000.0, MarketRepository.valueOf("GOLD:OZ", rates)!!, 1e-6)
        assertNull(MarketRepository.valueOf("CURRENCY:ZZZ", rates))
    }
}

class SampleDatesTest {
    @Test
    fun sevenDaysGivesSevenPointsEndingToday() {
        val today = java.time.LocalDate.of(2026, 12, 31)
        val d = MarketRepository.sampleDates(today, 7)
        assertEquals(7, d.size)
        assertEquals(today, d.last())
        assertEquals(today.minusDays(6), d.first())
    }

    @Test
    fun thirtyDaysGivesFifteenPoints() {
        val today = java.time.LocalDate.of(2026, 12, 31)
        val d = MarketRepository.sampleDates(today, 30)
        assertEquals(15, d.size)
        assertEquals(today.minusDays(29), d.first())
    }

    @Test
    fun extendedRangesScaleCleanly() {
        val today = java.time.LocalDate.of(2026, 12, 31)
        val q = MarketRepository.sampleDates(today, 90)
        assertEquals(18, q.size)
        assertEquals(today.minusDays(89), q.first())
        assertEquals(today, q.last())

        val h = MarketRepository.sampleDates(today, 180)
        assertEquals(20, h.size)
        assertEquals(today.minusDays(179), h.first())
        assertEquals(today, h.last())

        val y = MarketRepository.sampleDates(today, 365)
        assertEquals(24, y.size)
        assertEquals(today.minusDays(364), y.first())
        assertEquals(today, y.last())
    }
}

class GoldAssetKeyTest {
    @Test
    fun gramKeys() {
        val rates = mapOf("XAU" to 1.0 / 3110.34768)
        assertEquals(100.0, MarketRepository.valueOf("GOLD:24K", rates)!!, 1e-6)
        assertEquals(87.5, MarketRepository.valueOf("GOLD:21K", rates)!!, 1e-6)
    }
}
