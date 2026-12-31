package com.omarzarifa.currencygold.domain

object GoldCalculator {
    const val TROY_OUNCE_GRAMS = 31.1034768

    fun perGram24k(pricePerOunce: Double): Double = pricePerOunce / TROY_OUNCE_GRAMS
    fun perGram21k(pricePerOunce: Double): Double = perGram24k(pricePerOunce) * (21.0 / 24.0)
    fun perGram18k(pricePerOunce: Double): Double = perGram24k(pricePerOunce) * (18.0 / 24.0)

    fun convert(usdPrice: Double, usdToCurrencyRate: Double): Double = usdPrice * usdToCurrencyRate
}
