package com.omarzarifa.currencygold

import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.data.model.MarketSnapshot
import com.omarzarifa.currencygold.data.model.PriceAlert
import com.omarzarifa.currencygold.domain.AlertEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEvaluatorTest {
    private val snap = MarketSnapshot(goldUsdPerOz = 3000.0, rates = mapOf("SEK" to 10.0))
    private val now = 1_000_000_000L

    private fun alert(c: AlertCondition, t: Double, ref: Double? = null, last: Long? = null, enabled: Boolean = true) =
        PriceAlert("a", "CURRENCY:SEK", "USD/SEK", c, t, enabled, ref, last)

    @Test
    fun belowAndAbove() {
        assertEquals(1, AlertEvaluator.evaluate(listOf(alert(AlertCondition.BELOW, 10.0)), snap, now).size)
        assertTrue(AlertEvaluator.evaluate(listOf(alert(AlertCondition.BELOW, 9.9)), snap, now).isEmpty())
        assertEquals(1, AlertEvaluator.evaluate(listOf(alert(AlertCondition.ABOVE, 10.0)), snap, now).size)
        assertTrue(AlertEvaluator.evaluate(listOf(alert(AlertCondition.ABOVE, 10.1)), snap, now).isEmpty())
    }

    @Test
    fun percentChangeUsesReferenceInBothDirections() {
        assertEquals(1, AlertEvaluator.evaluate(listOf(alert(AlertCondition.CHANGE_PERCENT, 5.0, ref = 10.6)), snap, now).size)
        assertEquals(1, AlertEvaluator.evaluate(listOf(alert(AlertCondition.CHANGE_PERCENT, 5.0, ref = 9.0)), snap, now).size)
        assertTrue(AlertEvaluator.evaluate(listOf(alert(AlertCondition.CHANGE_PERCENT, 5.0, ref = 10.2)), snap, now).isEmpty())
        assertTrue(AlertEvaluator.evaluate(listOf(alert(AlertCondition.CHANGE_PERCENT, 5.0, ref = null)), snap, now).isEmpty())
    }

    @Test
    fun cooldownAndDisabled() {
        val recent = alert(AlertCondition.BELOW, 11.0, last = now - 1000)
        assertTrue(AlertEvaluator.evaluate(listOf(recent), snap, now).isEmpty())
        assertEquals(1, AlertEvaluator.evaluate(listOf(recent), snap, now, ignoreCooldown = true).size)
        assertTrue(AlertEvaluator.evaluate(listOf(alert(AlertCondition.BELOW, 11.0, enabled = false)), snap, now).isEmpty())
    }

    @Test
    fun goldKeys() {
        assertEquals(3000.0, AlertEvaluator.priceOf("GOLD:OZ", snap)!!, 1e-9)
        assertEquals(3000.0 / 31.1034768, AlertEvaluator.priceOf("GOLD:24K", snap)!!, 1e-9)
    }
}
