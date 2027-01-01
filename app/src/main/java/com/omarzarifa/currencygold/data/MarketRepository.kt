package com.omarzarifa.currencygold.data

import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.domain.CurrencyConverter
import com.omarzarifa.currencygold.domain.GoldCalculator
import com.omarzarifa.currencygold.data.model.PricePoint
import com.omarzarifa.currencygold.data.remote.MarketApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

class MarketRepository(private val api: MarketApi = MarketApi()) {

    /** Builds a snapshot with today's values and the previous-day values for daily change. */
    suspend fun fetchSnapshot(): MarketSnapshot = coroutineScope {
        val latest = api.latestRates()
        val previousDeferred = async {
            runCatching { api.ratesOn(LocalDate.now().minusDays(1)) }.getOrNull()
        }
        val gold = api.goldUsdPerOunce(latest.rates)
        val previous = previousDeferred.await()
        val previousGold = previous?.rates?.get("XAU")?.takeIf { it > 0 }?.let { 1.0 / it }
        MarketSnapshot(
            date = latest.date,
            fetchedAtMillis = System.currentTimeMillis(),
            goldUsdPerOz = gold,
            rates = latest.rates,
            previousRates = previous?.rates.orEmpty(),
            previousGoldUsdPerOz = previousGold,
        )
    }

    /** Returns USD-based price history. [assetKey] is "CURRENCY:SEK" or "GOLD:OZ". */
    suspend fun history(assetKey: String, days: Int): List<PricePoint> = coroutineScope {
        val dates = sampleDates(LocalDate.now(), days)
        val jobs = dates.map { d -> async { d to runCatching { api.ratesOn(d) }.getOrNull() } }
        jobs.mapNotNull { job ->
            val (date, parsed) = job.await()
            val value = parsed?.let { valueOf(assetKey, it.rates) } ?: return@mapNotNull null
            PricePoint(date.toString(), value)
        }
    }

    companion object {
        /** Evenly spaced dates ending today, scaling cleanly up to 1-year spans. */
        fun sampleDates(today: LocalDate, days: Int): List<LocalDate> {
            val count = when {
                days <= 14 -> days
                days <= 30 -> 15
                days <= 90 -> 18
                days <= 180 -> 20
                else -> 24
            }
            if (count <= 1) return listOf(today)
            return (0 until count).map { i ->
                today.minusDays(Math.round((days - 1) * (1.0 - i.toDouble() / (count - 1))))
            }.distinct()
        }

        fun valueOf(assetKey: String, rates: Map<String, Double>): Double? {
            val (type, id) = assetKey.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
            return when (type) {
                "CURRENCY" -> rates[id.uppercase()]
                "PAIR" -> {
                    val from = id.substringBefore(':')
                    val to = id.substringAfter(':', "")
                    if (from.isEmpty() || to.isEmpty()) null else CurrencyConverter.rate(from, to, rates)
                }
                "GOLD" -> rates["XAU"]?.takeIf { it > 0 }?.let { oz ->
                    val perOunce = 1.0 / oz
                    when (id) {
                        "24K" -> GoldCalculator.perGram24k(perOunce)
                        "21K" -> GoldCalculator.perGram21k(perOunce)
                        "18K" -> GoldCalculator.perGram18k(perOunce)
                        else -> perOunce
                    }
                }
                else -> null
            }
        }
    }
}
