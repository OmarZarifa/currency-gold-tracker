package com.omarzarifa.currencygold.ui.charts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.CurrencyCatalog
import com.omarzarifa.currencygold.ui.AppViewModel
import com.omarzarifa.currencygold.ui.Format
import com.omarzarifa.currencygold.ui.components.CurrencyPickerSheet
import com.omarzarifa.currencygold.ui.rates.ChangeBadge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartsScreen(vm: AppViewModel) {
    val snapshot by vm.snapshot.collectAsState()
    val points by vm.history.collectAsState()
    val loading by vm.historyLoading.collectAsState()
    val failed by vm.historyError.collectAsState()

    var isPairMode by rememberSaveable { mutableStateOf(true) }
    var goldAsset by rememberSaveable { mutableStateOf("GOLD:OZ") }
    var fromCurrency by rememberSaveable { mutableStateOf("USD") }
    var toCurrency by rememberSaveable { mutableStateOf("SEK") }
    var pickingFor by remember { mutableStateOf<String?>(null) }
    var days by rememberSaveable { mutableIntStateOf(30) }
    val context = LocalContext.current

    val goldOptions = listOf(
        "GOLD:OZ" to stringResource(R.string.gold_oz),
        "GOLD:24K" to stringResource(R.string.gold_24k_gram),
    )
    val assetKey = if (isPairMode) "PAIR:$fromCurrency:$toCurrency" else goldAsset
    val title = if (isPairMode) {
        "$fromCurrency/$toCurrency"
    } else {
        goldOptions.firstOrNull { it.first == goldAsset }?.second ?: goldAsset
    }

    LaunchedEffect(assetKey, days) { vm.loadHistory(assetKey, days) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.tab_charts), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isPairMode,
                onClick = { isPairMode = true },
                label = { Text(stringResource(R.string.mode_currency_pair)) },
            )
            FilterChip(
                selected = !isPairMode,
                onClick = { isPairMode = false },
                label = { Text(stringResource(R.string.gold)) },
            )
        }
        if (isPairMode) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = { pickingFor = "FROM" }, modifier = Modifier.weight(1f)) {
                    Text("${CurrencyCatalog.flagOf(fromCurrency)}  $fromCurrency", fontWeight = FontWeight.SemiBold)
                }
                FilledTonalIconButton(onClick = {
                    val tmp = fromCurrency
                    fromCurrency = toCurrency
                    toCurrency = tmp
                }) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.swap))
                }
                OutlinedButton(onClick = { pickingFor = "TO" }, modifier = Modifier.weight(1f)) {
                    Text("${CurrencyCatalog.flagOf(toCurrency)}  $toCurrency", fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                goldOptions.forEach { (key, label) ->
                    FilterChip(selected = goldAsset == key, onClick = { goldAsset = key }, label = { Text(label) })
                }
            }
        }

        val options = listOf(
            7 to stringResource(R.string.range_7d),
            30 to stringResource(R.string.range_1m),
            90 to stringResource(R.string.range_3m),
            180 to stringResource(R.string.range_6m),
            365 to stringResource(R.string.range_1y),
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, (d, label) ->
                SegmentedButton(
                    selected = days == d,
                    onClick = { days = d },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                ) { Text(label, maxLines = 1) }
            }
        }

        Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
            when {
                loading -> CircularProgressIndicator()
                failed || points.size < 2 -> Text(stringResource(R.string.chart_unavailable), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> PriceLineChart(points)
            }
        }
        if (!loading && points.size >= 2) {
            val cur = points.last().value
            val first = points.first().value
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat(stringResource(R.string.stat_current), Format.price(cur))
                Stat(stringResource(R.string.stat_high), Format.price(points.maxOf { it.value }))
                Stat(stringResource(R.string.stat_low), Format.price(points.minOf { it.value }))
                Column {
                    Text(stringResource(R.string.stat_change), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ChangeBadge(Format.changePercent(cur, first))
                }
            }
            Button(onClick = { ChartExporter.share(context, title, points) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Text(stringResource(R.string.share_chart), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }

    if (pickingFor != null) {
        CurrencyPickerSheet(
            title = stringResource(if (pickingFor == "FROM") R.string.from_currency else R.string.to_currency),
            available = snapshot?.rates?.keys.orEmpty(),
            onSelect = {
                if (pickingFor == "FROM") fromCurrency = it else toCurrency = it
            },
            onDismiss = { pickingFor = null },
        )
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
