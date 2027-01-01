package com.omarzarifa.currencygold.domain

object CurrencyConverter {
    /**
     * Returns the exchange rate from [from] to [to] using a USD-based rate map.
     * USD itself is treated as 1.0 even when absent from [usdRates].
     */
    fun rate(from: String, to: String, usdRates: Map<String, Double>): Double? {
        val f = from.trim().uppercase()
        val t = to.trim().uppercase()
        if (f.isEmpty() || t.isEmpty()) return null
        if (f == t) return 1.0
        val fromRate = if (f == "USD") 1.0 else usdRates[f]
        val toRate = if (t == "USD") 1.0 else usdRates[t]
        if (fromRate == null || toRate == null || fromRate <= 0.0 || toRate <= 0.0) return null
        return toRate / fromRate
    }

    /** Converts [amount] from [from] currency to [to] currency using [usdRates]. */
    fun convert(amount: Double, from: String, to: String, usdRates: Map<String, Double>): Double? {
        val r = rate(from, to, usdRates) ?: return null
        return amount * r
    }
}
