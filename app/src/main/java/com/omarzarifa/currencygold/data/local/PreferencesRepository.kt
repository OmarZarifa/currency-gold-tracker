package com.omarzarifa.currencygold.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.omarzarifa.currencygold.data.model.AppSettings
import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.data.model.PriceAlert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tracker_prefs")

class PreferencesRepository(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.dataStore)

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val currenciesKey = stringPreferencesKey("tracked_currencies")
    private val alertsKey = stringPreferencesKey("alerts")
    private val snapshotKey = stringPreferencesKey("snapshot")
    private val settingsKey = stringPreferencesKey("settings")

    val trackedCurrencies: Flow<List<String>> = store.data.map { p ->
        p[currenciesKey]?.let { decode(ListSerializer(String.serializer()), it) } ?: DEFAULT_CURRENCIES
    }

    val alerts: Flow<List<PriceAlert>> = store.data.map { p ->
        p[alertsKey]?.let { decode(ListSerializer(PriceAlert.serializer()), it) } ?: emptyList()
    }

    val snapshot: Flow<MarketSnapshot?> = store.data.map { p ->
        p[snapshotKey]?.let { decode(MarketSnapshot.serializer(), it) }
    }

    val settings: Flow<AppSettings> = store.data.map { p ->
        p[settingsKey]?.let { decode(AppSettings.serializer(), it) } ?: AppSettings()
    }

    suspend fun addCurrency(code: String) {
        val c = code.trim().uppercase()
        if (c.length != 3 || c == "USD") return
        setCurrencies((trackedCurrencies.first() + c).distinct())
    }

    suspend fun removeCurrency(code: String) {
        setCurrencies(trackedCurrencies.first() - code.uppercase())
    }

    suspend fun setAlerts(list: List<PriceAlert>) = store.edit {
        it[alertsKey] = json.encodeToString(ListSerializer(PriceAlert.serializer()), list)
    }

    suspend fun saveSnapshot(s: MarketSnapshot) = store.edit {
        it[snapshotKey] = json.encodeToString(MarketSnapshot.serializer(), s)
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(settings.first())
        store.edit { it[settingsKey] = json.encodeToString(AppSettings.serializer(), updated) }
    }

    private suspend fun setCurrencies(list: List<String>) = store.edit {
        it[currenciesKey] = json.encodeToString(ListSerializer(String.serializer()), list)
    }

    private fun <T> decode(s: kotlinx.serialization.KSerializer<T>, text: String): T? =
        runCatching { json.decodeFromString(s, text) }.getOrNull()

    companion object {
        val DEFAULT_CURRENCIES = listOf("SEK", "SYP", "EUR")
    }
}
