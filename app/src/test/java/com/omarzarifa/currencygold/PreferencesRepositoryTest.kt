package com.omarzarifa.currencygold

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.omarzarifa.currencygold.data.local.PreferencesRepository
import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.data.model.PriceAlert
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PreferencesRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun repo(): PreferencesRepository =
        PreferencesRepository(PreferenceDataStoreFactory.create { File(tmp.root, "t.preferences_pb") })

    @Test
    fun defaultsAndAddRemoveCurrency() = runTest {
        val r = repo()
        assertEquals(listOf("SEK", "SYP", "EUR"), r.trackedCurrencies.first())
        r.addCurrency("try")
        r.addCurrency("TRY")
        r.addCurrency("xx")
        assertEquals(listOf("SEK", "SYP", "EUR", "TRY"), r.trackedCurrencies.first())
        r.removeCurrency("syp")
        assertEquals(listOf("SEK", "EUR", "TRY"), r.trackedCurrencies.first())
    }

    @Test
    fun persistsAlertsAndSettings() = runTest {
        val r = repo()
        val a = PriceAlert("1", "CURRENCY:SEK", "USD/SEK", AlertCondition.BELOW, 10.0)
        r.setAlerts(listOf(a))
        assertEquals(listOf(a), r.alerts.first())
        r.updateSettings { it.copy(languageTag = "sv") }
        assertEquals("sv", r.settings.first().languageTag)
    }
}
