package com.omarzarifa.currencygold.ui.rates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.omarzarifa.currencygold.domain.GoldCalculator
import com.omarzarifa.currencygold.ui.AppViewModel
import com.omarzarifa.currencygold.ui.Format
import com.omarzarifa.currencygold.ui.theme.Gain
import com.omarzarifa.currencygold.ui.theme.Loss
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen(vm: AppViewModel) {
    val snapshot by vm.snapshot.collectAsState()
    val tracked by vm.tracked.collectAsState()
    val settings by vm.settings.collectAsState()
    val refreshing by vm.refreshing.collectAsState()
    val error by vm.error.collectAsState()
    var amount by remember { mutableStateOf("1") }
    var showAdd by remember { mutableStateOf(false) }
    val lang = Locale.getDefault().language
    val amountValue = amount.replace(',', '.').toDoubleOrNull() ?: 1.0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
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
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(12) },
                        label = { Text(stringResource(R.string.converter_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                items(tracked, key = { it }) { code ->
                    val snap = snapshot
                    val rate = snap?.rates?.get(code)
                    CurrencyCard(
                        code = code,
                        name = CurrencyCatalog.nameOf(code, lang),
                        rate = rate,
                        changePct = Format.changePercent(rate, snap?.previousRates?.get(code)),
                        converted = rate?.let { it * amountValue },
                        amount = amountValue,
                        onDelete = { vm.removeCurrency(code) },
                    )
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showAdd) {
        AddCurrencySheet(
            alreadyTracked = tracked,
            available = snapshot?.rates?.keys.orEmpty(),
            onAdd = { vm.addCurrency(it) },
            onDismiss = { showAdd = false },
        )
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
    code: String,
    name: String,
    rate: Double?,
    changePct: Double?,
    converted: Double?,
    amount: Double,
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
                Text("USD/$code", fontWeight = FontWeight.SemiBold)
                Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (converted != null && amount != 1.0) {
                    Text(
                        "${Format.price(amount)} USD = ${Format.price(converted)} $code",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCurrencySheet(
    alreadyTracked: List<String>,
    available: Set<String>,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val lang = Locale.getDefault().language
    val q = query.trim()
    val matches = CurrencyCatalog.all.filter {
        it.code != "USD" && it.code !in alreadyTracked &&
            (q.isEmpty() || it.code.contains(q, true) || it.nameEn.contains(q, true) ||
                it.nameAr.contains(q) || it.nameSv.contains(q, true))
    }
    val customCode = q.uppercase()
    val canAddCustom = customCode.length == 3 && customCode.all { it in 'A'..'Z' } &&
        customCode != "USD" && customCode !in alreadyTracked &&
        CurrencyCatalog.find(customCode) == null && (available.isEmpty() || customCode in available)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(stringResource(R.string.add_currency), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(24) },
                label = { Text(stringResource(R.string.search_or_code)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            LazyColumn(Modifier.height(320.dp)) {
                if (canAddCustom) {
                    item {
                        TextButton(onClick = { onAdd(customCode); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.add_custom_code, customCode))
                        }
                    }
                }
                items(matches, key = { it.code }) { c ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onAdd(c.code); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                            Text("${c.flag}  ${c.code} — ${CurrencyCatalog.nameOf(c.code, lang)}", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
