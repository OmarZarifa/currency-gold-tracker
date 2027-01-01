package com.omarzarifa.currencygold.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MarketSnapshot(
    val date: String = "",
    val fetchedAtMillis: Long = 0L,
    val goldUsdPerOz: Double? = null,
    val rates: Map<String, Double> = emptyMap(),
    val previousRates: Map<String, Double> = emptyMap(),
    val previousGoldUsdPerOz: Double? = null,
)

@Serializable
data class PricePoint(val date: String, val value: Double)

@Serializable
enum class AlertCondition { BELOW, ABOVE, CHANGE_PERCENT }

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class PriceAlert(
    val id: String,
    val assetKey: String,
    val displayName: String,
    val condition: AlertCondition,
    val threshold: Double,
    val enabled: Boolean = true,
    val referencePrice: Double? = null,
    val lastTriggeredAt: Long? = null,
)

@Serializable
data class AppSettings(
    val languageTag: String = "system",
    val checkIntervalMinutes: Long = 30L,
    val goldDisplayCurrency: String = "USD",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val baseCurrency: String = "USD",
)

data class CurrencyInfo(
    val code: String,
    val nameEn: String,
    val nameAr: String,
    val nameSv: String,
    val flag: String,
)

object CurrencyCatalog {
    val all: List<CurrencyInfo> = listOf(
        CurrencyInfo("SEK", "Swedish Krona", "الكرون السويدي", "Svensk krona", "🇸🇪"),
        CurrencyInfo("SYP", "Syrian Pound", "الليرة السورية", "Syriskt pund", "🇸🇾"),
        CurrencyInfo("EUR", "Euro", "اليورو", "Euro", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "الجنيه الإسترليني", "Brittiskt pund", "🇬🇧"),
        CurrencyInfo("TRY", "Turkish Lira", "الليرة التركية", "Turkisk lira", "🇹🇷"),
        CurrencyInfo("SAR", "Saudi Riyal", "الريال السعودي", "Saudisk riyal", "🇸🇦"),
        CurrencyInfo("AED", "UAE Dirham", "الدرهم الإماراتي", "Emiratisk dirham", "🇦🇪"),
        CurrencyInfo("EGP", "Egyptian Pound", "الجنيه المصري", "Egyptiskt pund", "🇪🇬"),
        CurrencyInfo("JOD", "Jordanian Dinar", "الدينار الأردني", "Jordansk dinar", "🇯🇴"),
        CurrencyInfo("LBP", "Lebanese Pound", "الليرة اللبنانية", "Libanesiskt pund", "🇱🇧"),
        CurrencyInfo("IQD", "Iraqi Dinar", "الدينار العراقي", "Irakisk dinar", "🇮🇶"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "الدينار الكويتي", "Kuwaitisk dinar", "🇰🇼"),
        CurrencyInfo("QAR", "Qatari Riyal", "الريال القطري", "Qatarisk rial", "🇶🇦"),
        CurrencyInfo("BHD", "Bahraini Dinar", "الدينار البحريني", "Bahrainsk dinar", "🇧🇭"),
        CurrencyInfo("OMR", "Omani Rial", "الريال العماني", "Omansk rial", "🇴🇲"),
        CurrencyInfo("MAD", "Moroccan Dirham", "الدرهم المغربي", "Marockansk dirham", "🇲🇦"),
        CurrencyInfo("DZD", "Algerian Dinar", "الدينار الجزائري", "Algerisk dinar", "🇩🇿"),
        CurrencyInfo("TND", "Tunisian Dinar", "الدينار التونسي", "Tunisisk dinar", "🇹🇳"),
        CurrencyInfo("NOK", "Norwegian Krone", "الكرون النرويجي", "Norsk krona", "🇳🇴"),
        CurrencyInfo("DKK", "Danish Krone", "الكرون الدنماركي", "Dansk krona", "🇩🇰"),
        CurrencyInfo("CHF", "Swiss Franc", "الفرنك السويسري", "Schweizisk franc", "🇨🇭"),
        CurrencyInfo("CAD", "Canadian Dollar", "الدولار الكندي", "Kanadensisk dollar", "🇨🇦"),
        CurrencyInfo("AUD", "Australian Dollar", "الدولار الأسترالي", "Australisk dollar", "🇦🇺"),
        CurrencyInfo("JPY", "Japanese Yen", "الين الياباني", "Japansk yen", "🇯🇵"),
        CurrencyInfo("CNY", "Chinese Yuan", "اليوان الصيني", "Kinesisk yuan", "🇨🇳"),
        CurrencyInfo("INR", "Indian Rupee", "الروبية الهندية", "Indisk rupie", "🇮🇳"),
        CurrencyInfo("RUB", "Russian Ruble", "الروبل الروسي", "Rysk rubel", "🇷🇺"),
        CurrencyInfo("PLN", "Polish Zloty", "الزلوتي البولندي", "Polsk zloty", "🇵🇱"),
        CurrencyInfo("BRL", "Brazilian Real", "الريال البرازيلي", "Brasiliansk real", "🇧🇷"),
        CurrencyInfo("USD", "US Dollar", "الدولار الأمريكي", "US-dollar", "🇺🇸"),
    )

    fun find(code: String): CurrencyInfo? = all.firstOrNull { it.code.equals(code, true) }

    fun flagOf(code: String): String = find(code)?.flag ?: "🏳️"

    fun nameOf(code: String, lang: String): String {
        val c = find(code) ?: return code.uppercase()
        return when (lang) {
            "ar" -> c.nameAr
            "sv" -> c.nameSv
            else -> c.nameEn
        }
    }
}
