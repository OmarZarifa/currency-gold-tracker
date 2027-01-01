package com.omarzarifa.currencygold.ui.alerts

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.data.model.CurrencyCatalog
import com.omarzarifa.currencygold.data.model.PriceAlert
import com.omarzarifa.currencygold.domain.AlertEvaluator
import com.omarzarifa.currencygold.notifications.NotificationHelper
import com.omarzarifa.currencygold.ui.AppViewModel
import com.omarzarifa.currencygold.ui.Format
import com.omarzarifa.currencygold.ui.components.CurrencyPickerSheet
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun AlertsScreen(vm: AppViewModel) {
    val alerts by vm.alerts.collectAsState()
    val snapshot by vm.snapshot.collectAsState()
    val checking by vm.checking.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showCreate by remember { mutableStateOf(false) }
    var permissionGranted by remember { mutableStateOf(NotificationHelper.hasPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permissionGranted = it }
    val noneFired = stringResource(R.string.check_none_fired)
    val firedFmt = stringResource(R.string.check_fired)
    val failedMsg = stringResource(R.string.check_failed)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.new_alert))
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(stringResource(R.string.tab_alerts), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            if (!permissionGranted && Build.VERSION.SDK_INT >= 33) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.permission_needed))
                            Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text(stringResource(R.string.allow_notifications))
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    enabled = !checking,
                    onClick = {
                        scope.launch {
                            val n = vm.checkNow()
                            snackbar.showSnackbar(
                                when {
                                    n == null -> failedMsg
                                    n == 0 -> noneFired
                                    else -> firedFmt.format(n)
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.check_now)) }
            }
            if (alerts.isEmpty()) {
                item { Text(stringResource(R.string.no_alerts), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(alerts, key = { it.id }) { alert ->
                val current = snapshot?.let { AlertEvaluator.priceOf(alert.assetKey, it) }
                AlertCard(
                    alert = alert,
                    current = current,
                    onToggle = { on -> vm.updateAlert(alert.copy(enabled = on)) },
                    onDelete = { vm.deleteAlert(alert.id) },
                )
            }
            item { Spacer72() }
        }
    }

    if (showCreate) {
        CreateAlertDialog(
            vm = vm,
            onDismiss = { showCreate = false },
            onCreate = { vm.addAlert(it); showCreate = false },
        )
    }
}

@Composable
private fun Spacer72() = androidx.compose.foundation.layout.Spacer(Modifier.height(72.dp))

@Composable
private fun conditionLabel(c: AlertCondition): String = stringResource(
    when (c) {
        AlertCondition.BELOW -> R.string.cond_below
        AlertCondition.ABOVE -> R.string.cond_above
        AlertCondition.CHANGE_PERCENT -> R.string.cond_change
    }
)

@Composable
private fun AlertCard(alert: PriceAlert, current: Double?, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(alert.displayName, fontWeight = FontWeight.SemiBold)
                val target = if (alert.condition == AlertCondition.CHANGE_PERCENT) "${Format.price(alert.threshold)}%" else Format.price(alert.threshold)
                Text("${conditionLabel(alert.condition)} $target", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    stringResource(R.string.current_price, current?.let { Format.price(it) } ?: "—"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = alert.enabled, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateAlertDialog(vm: AppViewModel, onDismiss: () -> Unit, onCreate: (PriceAlert) -> Unit) {
    val snapshot by vm.snapshot.collectAsState()
    var isPairMode by remember { mutableStateOf(true) }
    var goldAsset by remember { mutableStateOf("GOLD:OZ") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("SEK") }
    var pickingFor by remember { mutableStateOf<String?>(null) }
    var condition by remember { mutableStateOf(AlertCondition.BELOW) }
    var value by remember { mutableStateOf("") }

    val goldOptions = listOf(
        "GOLD:OZ" to stringResource(R.string.gold_oz),
        "GOLD:24K" to stringResource(R.string.gold_24k_gram),
    )
    val assetKey = if (isPairMode) "PAIR:$fromCurrency:$toCurrency" else goldAsset
    val displayName = if (isPairMode) {
        "$fromCurrency/$toCurrency"
    } else {
        goldOptions.first { it.first == goldAsset }.second
    }
    val hint = snapshot?.let { AlertEvaluator.priceOf(assetKey, it) }
    val threshold = value.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_alert)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(onClick = { pickingFor = "FROM" }, modifier = Modifier.weight(1f)) {
                            Text("${CurrencyCatalog.flagOf(fromCurrency)} $fromCurrency")
                        }
                        FilledTonalIconButton(onClick = {
                            val tmp = fromCurrency
                            fromCurrency = toCurrency
                            toCurrency = tmp
                        }) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.swap))
                        }
                        OutlinedButton(onClick = { pickingFor = "TO" }, modifier = Modifier.weight(1f)) {
                            Text("${CurrencyCatalog.flagOf(toCurrency)} $toCurrency")
                        }
                    }
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        goldOptions.forEach { (k, l) ->
                            FilterChip(selected = goldAsset == k, onClick = { goldAsset = k }, label = { Text(l) })
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AlertCondition.entries.forEach { c ->
                        FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(conditionLabel(c)) })
                    }
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(14) },
                    label = {
                        Text(
                            if (condition == AlertCondition.CHANGE_PERCENT) stringResource(R.string.percent_label)
                            else stringResource(R.string.target_label, hint?.let { Format.price(it) } ?: "—")
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = threshold != null && threshold > 0,
                onClick = {
                    onCreate(
                        PriceAlert(
                            id = UUID.randomUUID().toString(),
                            assetKey = assetKey,
                            displayName = displayName,
                            condition = condition,
                            threshold = threshold!!,
                            referencePrice = hint,
                        )
                    )
                },
            ) { Text(stringResource(R.string.create)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )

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
