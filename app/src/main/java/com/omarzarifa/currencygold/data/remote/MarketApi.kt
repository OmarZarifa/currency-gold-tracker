package com.omarzarifa.currencygold.data.remote

import java.time.LocalDate

/** Fetches live and historical prices from free, key-less public APIs with fallbacks. */
class MarketApi(private val http: HttpFetcher = OkHttpFetcher()) {

    suspend fun latestRates(): ParsedRates = firstSuccess(
        listOf(
            { CurrencyApiParser.parseFawaz(http.get("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json")) },
            { CurrencyApiParser.parseFawaz(http.get("https://latest.currency-api.pages.dev/v1/currencies/usd.json")) },
            { CurrencyApiParser.parseErApi(http.get("https://open.er-api.com/v6/latest/USD")) },
        )
    )

    suspend fun ratesOn(date: LocalDate): ParsedRates = firstSuccess(
        listOf(
            { CurrencyApiParser.parseFawaz(http.get("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@$date/v1/currencies/usd.json")) },
            { CurrencyApiParser.parseFawaz(http.get("https://$date.currency-api.pages.dev/v1/currencies/usd.json")) },
        )
    )

    /** USD per troy ounce, or null when no source is reachable. */
    suspend fun goldUsdPerOunce(fallbackRates: Map<String, Double>? = null): Double? {
        runCatching { CurrencyApiParser.parseGoldPrice(http.get("https://api.gold-api.com/price/XAU")) }
            .getOrNull()?.takeIf { it > 0 }?.let { return it }
        val xau = fallbackRates?.get("XAU") ?: runCatching { latestRates().rates["XAU"] }.getOrNull()
        return xau?.takeIf { it > 0 }?.let { 1.0 / it }
    }

    private suspend fun <T> firstSuccess(sources: List<suspend () -> T>): T {
        var last: Throwable? = null
        for (source in sources) {
            try {
                return source()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                last = e
            }
        }
        throw last ?: IllegalStateException("No sources")
    }
}
