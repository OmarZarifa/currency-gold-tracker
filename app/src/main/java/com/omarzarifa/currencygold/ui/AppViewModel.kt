package com.omarzarifa.currencygold.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.omarzarifa.currencygold.data.MarketRepository
import com.omarzarifa.currencygold.data.local.PreferencesRepository
import com.omarzarifa.currencygold.data.model.AppSettings
import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.data.model.PriceAlert
import com.omarzarifa.currencygold.data.model.PricePoint
import com.omarzarifa.currencygold.worker.PriceChecker
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val prefs = PreferencesRepository(app)
    val market = MarketRepository()

    val snapshot: StateFlow<MarketSnapshot?> =
        prefs.snapshot.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val tracked: StateFlow<List<String>> =
        prefs.trackedCurrencies.stateIn(viewModelScope, SharingStarted.Eagerly, PreferencesRepository.DEFAULT_CURRENCIES)
    val settings: StateFlow<AppSettings> =
        prefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val alerts: StateFlow<List<PriceAlert>> =
        prefs.alerts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val checking = MutableStateFlow(false)

    fun addAlert(a: PriceAlert) = viewModelScope.launch { prefs.setAlerts(alerts.value + a) }
    fun deleteAlert(id: String) = viewModelScope.launch { prefs.setAlerts(alerts.value.filterNot { it.id == id }) }
    fun updateAlert(a: PriceAlert) = viewModelScope.launch {
        prefs.setAlerts(alerts.value.map { if (it.id == a.id) a else it })
    }

    /** Runs an immediate check; returns the number of alerts fired, or null on failure. */
    suspend fun checkNow(): Int? {
        checking.value = true
        return try {
            PriceChecker.run(getApplication(), ignoreCooldown = true)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } finally {
            checking.value = false
        }
    }

    val refreshing = MutableStateFlow(false)
    val error = MutableStateFlow(false)

    val history = MutableStateFlow<List<PricePoint>>(emptyList())
    val historyLoading = MutableStateFlow(false)
    val historyError = MutableStateFlow(false)
    private var historyJob: Job? = null

    fun loadHistory(assetKey: String, days: Int) {
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            historyLoading.value = true
            historyError.value = false
            try {
                val points = market.history(assetKey, days)
                history.value = points
                historyError.value = points.size < 2
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                history.value = emptyList()
                historyError.value = true
            } finally {
                historyLoading.value = false
            }
        }
    }

    init {
        refresh()
    }

    fun refresh() {
        if (refreshing.value) return
        viewModelScope.launch {
            refreshing.value = true
            try {
                prefs.saveSnapshot(market.fetchSnapshot())
                error.value = false
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = true
            } finally {
                refreshing.value = false
            }
        }
    }

    fun addCurrency(code: String) = viewModelScope.launch { prefs.addCurrency(code) }
    fun removeCurrency(code: String) = viewModelScope.launch { prefs.removeCurrency(code) }
    fun updateSettings(t: (AppSettings) -> AppSettings) = viewModelScope.launch { prefs.updateSettings(t) }
}
