package com.omarzarifa.currencygold.worker

import android.content.Context
import com.omarzarifa.currencygold.data.MarketRepository
import com.omarzarifa.currencygold.data.local.PreferencesRepository
import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.domain.AlertEvaluator
import com.omarzarifa.currencygold.notifications.NotificationHelper
import kotlinx.coroutines.flow.first

/** Fetches fresh prices, evaluates alerts, posts notifications and persists the new state. */
object PriceChecker {
    /** Returns the number of alerts that fired. Throws when prices cannot be fetched. */
    suspend fun run(context: Context, ignoreCooldown: Boolean): Int {
        val prefs = PreferencesRepository(context)
        val snapshot = MarketRepository().fetchSnapshot()
        prefs.saveSnapshot(snapshot)

        val alerts = prefs.alerts.first()
        val now = System.currentTimeMillis()
        val triggered = AlertEvaluator.evaluate(alerts, snapshot, now, ignoreCooldown)
        triggered.forEach { NotificationHelper.notify(context, it) }

        if (triggered.isNotEmpty()) {
            val byId = triggered.associateBy { it.alert.id }
            prefs.setAlerts(prefs.alerts.first().map { a ->
                val t = byId[a.id] ?: return@map a
                a.copy(
                    lastTriggeredAt = now,
                    referencePrice = if (a.condition == AlertCondition.CHANGE_PERCENT) t.price else a.referencePrice,
                )
            })
        }
        return triggered.size
    }
}
