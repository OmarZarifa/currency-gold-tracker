package com.omarzarifa.currencygold.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.CurrencyCatalog
import com.omarzarifa.currencygold.domain.CurrencyConverter
import com.omarzarifa.currencygold.domain.GoldCalculator
import com.omarzarifa.currencygold.ui.AppViewModel
import com.omarzarifa.currencygold.ui.Format
import com.omarzarifa.currencygold.ui.components.CurrencyPickerSheet
import com.omarzarifa.currencygold.ui.theme.Gain
import com.omarzarifa.currencygold.ui.theme.Loss
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private enum class PickerTarget { FROM, TO, ADD }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RatesScreen(vm: AppViewModel) {
    val snapshot by vm.snapshot.collectAsState()
    val tracked by vm.tracked.collectAsState()
    val settings by vm.settings.collectAsState()
    val refreshing by vm.refreshing.collectAsState()
    val error by vm.error.collectAsState()

    var fromCurrency by rememberSaveable { mutableStateOf("USD") }
    var toCurrency by rememberSaveable { mutableStateOf("SEK") }
    var amount by rememberSaveable { mutableStateOf("100") }
    var pickerTarget by remember { mutableStateOf<PickerTarget?>(null) }

    val lang = Locale.getDefault().language
    val base = settings.baseCurrency
    val amountValue = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
    val baseOptions = remember(tracked) {
        (listOf("USD", "EUR", "SEK", "SYP") + tracked).distinct()
    }
    val visibleTracked = remember(tracked, base) {
        tracked.filterNot { it.equals(base, ignoreCase = true) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { pickerTarget = PickerTarget.ADD }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_currency))
            }
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = { vm.refresh() },
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    val updated = snapshot?.fetchedAtMillis?.takeIf { it > 0 }?.let {
                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(it))
                    }
                    Text(
                        if (updated != null) stringResource(R.string.last_updated, updated) else stringResource(R.string.loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (error) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Loss.copy(alpha = 0.18f))) {
                            Text(
                                stringResource(R.string.error_offline),
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                item {
                    val snap = snapshot
                    GoldCard(
                        goldUsd = snap?.goldUsdPerOz,
                        previousGoldUsd = snap?.previousGoldUsdPerOz,
                        displayCode = settings.goldDisplayCurrency,
                        rate = if (settings.goldDisplayCurrency == "USD") 1.0 else snap?.rates?.get(settings.goldDisplayCurrency),
                    )
                }
                item {
                    ConverterCard(
                        from = fromCurrency,
                        to = toCurrency,
                        amount = amount,
                        amountValue = amountValue,
                        usdRates = snapshot?.rates.orEmpty(),
                        onAmountChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(14) },
                        onPickFrom = { pickerTarget = PickerTarget.FROM },
                        onPickTo = { pickerTarget = PickerTarget.TO },
                        onSwap = {
                            val oldFrom = fromCurrency
                            fromCurrency = toCurrency
                            toCurrency = oldFrom
                        },
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.base_currency),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            baseOptions.forEach { code ->
                                FilterChip(
                                    selected = base.equals(code, ignoreCase = true),
                                    onClick = { vm.updateSettings { it.copy(baseCurrency = code) } },
                                    label = { Text("${CurrencyCatalog.flagOf(code)} $code") },
                                )
                            }
                        }
                    }
                }
                items(visibleTracked, key = { it }) { code ->
                    val snap = snapshot
                    val rates = snap?.rates.orEmpty()
                    val prevRates = snap?.previousRates.orEmpty()
                    val rate = CurrencyConverter.rate(base, code, rates)
                    val prevRate = CurrencyConverter.rate(base, code, prevRates)
                    CurrencyCard(
                        base = base,
                        code = code,
                        name = CurrencyCatalog.nameOf(code, lang),
                        rate = rate,
                        changePct = Format.changePercent(rate, prevRate),
                        onDelete = { vm.removeCurrency(code) },
                    )
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    when (pickerTarget) {
        PickerTarget.FROM -> CurrencyPickerSheet(
            title = stringResource(R.string.from_currency),
            available = snapshot?.rates?.keys.orEmpty(),
            onSelect = { fromCurrency = it },
            onDismiss = { pickerTarget = null },
        )
        PickerTarget.TO -> CurrencyPickerSheet(
            title = stringResource(R.string.to_currency),
            available = snapshot?.rates?.keys.orEmpty(),
            onSelect = { toCurrency = it },
            onDismiss = { pickerTarget = null },
        )
        PickerTarget.ADD -> CurrencyPickerSheet(
            title = stringResource(R.string.add_currency),
            available = snapshot?.rates?.keys.orEmpty(),
            excluded = tracked.toSet(),
            onSelect = { vm.addCurrency(it) },
            onDismiss = { pickerTarget = null },
        )
        null -> Unit
    }
}

@Composable
private fun ConverterCard(
    from: String,
    to: String,
    amount: String,
    amountValue: Double,
    usdRates: Map<String, Double>,
    onAmountChange: (String) -> Unit,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwap: () -> Unit,
) {
    val forward = CurrencyConverter.rate(from, to, usdRates)
    val inverse = CurrencyConverter.rate(to, from, usdRates)
    val converted = forward?.let { amountValue * it }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.converter_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onPickFrom, modifier = Modifier.weight(1f)) {
                    Text("${CurrencyCatalog.flagOf(from)}  $from", fontWeight = FontWeight.SemiBold)
                }
                FilledTonalIconButton(onClick = onSwap) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.swap))
                }
                OutlinedButton(onClick = onPickTo, modifier = Modifier.weight(1f)) {
                    Text("${CurrencyCatalog.flagOf(to)}  $to", fontWeight = FontWeight.SemiBold)
                }
            }
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.amount_label, from)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (converted != null && forward != null) {
                Text(
                    "${Format.price(amountValue)} $from = ${Format.price(converted)} $to",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                val unitLine = buildString {
                    append("1 $from = ${Format.price(forward)} $to")
                    if (inverse != null) {
                        append("  ·  1 $to = ${Format.price(inverse)} $from")
                    }
                }
                Text(
                    unitLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    stringResource(R.string.loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GoldCard(goldUsd: Double?, previousGoldUsd: Double?, displayCode: String, rate: Double?) {
    val factor = rate ?: 1.0
    val shownCode = if (rate == null) "USD" else displayCode
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🥇", fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.gold), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                ChangeBadge(Format.changePercent(goldUsd, previousGoldUsd))
            }
            Spacer(Modifier.height(6.dp))
            if (goldUsd == null) {
                Text(stringResource(R.string.loading), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(
                    "${Format.price(GoldCalculator.convert(goldUsd, factor))} $shownCode",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(stringResource(R.string.per_ounce), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text("24K  ${Format.price(GoldCalculator.perGram24k(goldUsd) * factor)}") })
                    AssistChip(onClick = {}, label = { Text("21K  ${Format.price(GoldCalculator.perGram21k(goldUsd) * factor)}") })
                    AssistChip(onClick = {}, label = { Text("18K  ${Format.price(GoldCalculator.perGram18k(goldUsd) * factor)}") })
                }
                Text(stringResource(R.string.per_gram), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CurrencyCard(
    base: String,
    code: String,
    name: String,
    rate: Double?,
    changePct: Double?,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(CurrencyCatalog.flagOf(code), fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("$base/$code", fontWeight = FontWeight.SemiBold)
                Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(rate?.let { Format.price(it) } ?: "—", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                ChangeBadge(changePct)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ChangeBadge(pct: Double?) {
    if (pct == null) return
    Text(
        Format.percent(pct),
        color = if (pct >= 0) Gain else Loss,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
    )
}
