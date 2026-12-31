package com.omarzarifa.currencygold.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class ParsedRates(val date: String, val rates: Map<String, Double>)

object CurrencyApiParser {
    private val json = Json { ignoreUnknownKeys = true }

    /** Parses the fawazahmed0 currency-api format: {"date": "...", "usd": {"sek": 10.5, ...}} */
    fun parseFawaz(body: String): ParsedRates {
        val root = json.parseToJsonElement(body).jsonObject
        val date = root["date"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val usd = root["usd"]?.jsonObject ?: JsonObject(emptyMap())
        val rates = usd.mapNotNull { (k, v) ->
            v.jsonPrimitive.doubleOrNull?.let { k.uppercase() to it }
        }.toMap()
        return ParsedRates(date, rates)
    }

    /** Parses open.er-api.com format: {"result":"success","rates":{"SEK":10.5}} */
    fun parseErApi(body: String): ParsedRates {
        val root = json.parseToJsonElement(body).jsonObject
        require(root["result"]?.jsonPrimitive?.contentOrNull == "success") { "API error" }
        val rates = root["rates"]?.jsonObject.orEmpty().mapNotNull { (k, v) ->
            v.jsonPrimitive.doubleOrNull?.let { k.uppercase() to it }
        }.toMap()
        return ParsedRates("", rates)
    }

    /** Parses gold-api.com format: {"price": 3577.6, ...} */
    fun parseGoldPrice(body: String): Double? =
        json.parseToJsonElement(body).jsonObject["price"]?.jsonPrimitive?.doubleOrNull
}
