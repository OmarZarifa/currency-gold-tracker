package com.omarzarifa.currencygold.ui

import java.util.Locale
import kotlin.math.abs

object Format {
    fun price(v: Double): String {
        val decimals = when {
            abs(v) >= 1000 -> 2
            abs(v) >= 100 -> 2
            abs(v) >= 1 -> 3
            else -> 5
        }
        return String.format(Locale.US, "%,.${decimals}f", v)
    }

    fun percent(v: Double): String = String.format(Locale.US, "%+.2f%%", v)

    fun changePercent(current: Double?, previous: Double?): Double? {
        if (current == null || previous == null || previous == 0.0) return null
        return (current - previous) / previous * 100.0
    }
}
