package com.omarzarifa.currencygold.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.CurrencyCatalog
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    title: String,
    available: Set<String>,
    excluded: Set<String> = emptySet(),
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val lang = Locale.getDefault().language
    val q = query.trim()

    val catalogCodes = CurrencyCatalog.all.map { it.code }.toSet()
    val extraCodes = available
        .map { it.uppercase() }
        .filter { it.length == 3 && it !in catalogCodes && it !in excluded }
        .sorted()

    val catalogMatches = CurrencyCatalog.all.filter {
        it.code !in excluded &&
            (q.isEmpty() || it.code.contains(q, true) || it.nameEn.contains(q, true) ||
                it.nameAr.contains(q) || it.nameSv.contains(q, true))
    }

    val extraMatches = if (q.isEmpty()) {
        emptyList()
    } else {
        extraCodes.filter { it.contains(q, true) }
    }

    val customCode = q.uppercase()
    val canAddCustom = customCode.length == 3 && customCode.all { it in 'A'..'Z' } &&
        customCode !in excluded &&
        CurrencyCatalog.find(customCode) == null &&
        customCode !in extraMatches &&
        (available.isEmpty() || customCode in available)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(24) },
                label = { Text(stringResource(R.string.search_or_code)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            LazyColumn(Modifier.height(340.dp)) {
                if (canAddCustom) {
                    item(key = "custom_$customCode") {
                        TextButton(onClick = { onSelect(customCode); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "${CurrencyCatalog.flagOf(customCode)}  $customCode",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                items(catalogMatches, key = { it.code }) { c ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onSelect(c.code); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "${c.flag}  ${c.code} — ${CurrencyCatalog.nameOf(c.code, lang)}",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                items(extraMatches, key = { "extra_$it" }) { code ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onSelect(code); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                            Text("${CurrencyCatalog.flagOf(code)}  $code", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
