package com.omarzarifa.currencygold.domain

import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.data.model.PriceAlert
import kotlin.math.abs

data class TriggeredAlert(val alert: PriceAlert, val price: Double, val changePercent: Double?)

object AlertEvaluator {
    const val COOLDOWN_MILLIS = 6L * 60 * 60 * 1000

    /** Current price for keys such as PAIR:EUR:SYP, CURRENCY:SEK, GOLD:OZ, GOLD:24K, GOLD:21K, GOLD:18K. */
    fun priceOf(assetKey: String, snapshot: MarketSnapshot): Double? {
        val type = assetKey.substringBefore(':')
        val id = assetKey.substringAfter(':', "")
        return when (type) {
            "CURRENCY" -> snapshot.rates[id.uppercase()]
            "PAIR" -> {
                val from = id.substringBefore(':')
                val to = id.substringAfter(':', "")
                if (from.isEmpty() || to.isEmpty()) null else CurrencyConverter.rate(from, to, snapshot.rates)
            }
            "GOLD" -> snapshot.goldUsdPerOz?.let { oz ->
                when (id) {
                    "24K" -> GoldCalculator.perGram24k(oz)
                    "21K" -> GoldCalculator.perGram21k(oz)
                    "18K" -> GoldCalculator.perGram18k(oz)
                    else -> oz
                }
            }
            else -> null
        }
    }

    fun evaluate(
        alerts: List<PriceAlert>,
        snapshot: MarketSnapshot,
        now: Long,
        ignoreCooldown: Boolean = false,
    ): List<TriggeredAlert> = alerts.mapNotNull { alert ->
        if (!alert.enabled) return@mapNotNull null
        val last = alert.lastTriggeredAt
        if (!ignoreCooldown && last != null && now - last < COOLDOWN_MILLIS) return@mapNotNull null
        val price = priceOf(alert.assetKey, snapshot) ?: return@mapNotNull null
        val ref = alert.referencePrice
        val change = if (ref != null && ref > 0) (price - ref) / ref * 100.0 else null
        val hit = when (alert.condition) {
            AlertCondition.BELOW -> price <= alert.threshold
            AlertCondition.ABOVE -> price >= alert.threshold
            AlertCondition.CHANGE_PERCENT -> change != null && abs(change) >= alert.threshold
        }
        if (hit) TriggeredAlert(alert, price, change) else null
    }
}
