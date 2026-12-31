package com.omarzarifa.currencygold.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.ThemeMode
import com.omarzarifa.currencygold.ui.AppViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val settings by vm.settings.collectAsState()

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Section(stringResource(R.string.language))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("system" to stringResource(R.string.system_default), "ar" to "العربية", "en" to "English", "sv" to "Svenska")
                .forEach { (tag, label) ->
                    FilterChip(
                        selected = settings.languageTag == tag,
                        onClick = {
                            vm.updateSettings { it.copy(languageTag = tag) }
                            AppCompatDelegate.setApplicationLocales(
                                if (tag == "system") LocaleListCompat.getEmptyLocaleList()
                                else LocaleListCompat.forLanguageTags(tag)
                            )
                        },
                        label = { Text(label) },
                    )
                }
        }

        Section(stringResource(R.string.check_frequency))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15L to "15 min", 30L to "30 min", 60L to "1 h", 360L to "6 h").forEach { (min, label) ->
                FilterChip(
                    selected = settings.checkIntervalMinutes == min,
                    onClick = { vm.updateSettings { it.copy(checkIntervalMinutes = min) } },
                    label = { Text(label) },
                )
            }
        }

        Section(stringResource(R.string.gold_currency))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("USD", "SEK", "EUR").forEach { code ->
                FilterChip(
                    selected = settings.goldDisplayCurrency == code,
                    onClick = { vm.updateSettings { it.copy(goldDisplayCurrency = code) } },
                    label = { Text(code) },
                )
            }
        }

        Section(stringResource(R.string.theme))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ThemeMode.SYSTEM to stringResource(R.string.system_default),
                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                ThemeMode.DARK to stringResource(R.string.theme_dark),
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = settings.themeMode == mode,
                    onClick = { vm.updateSettings { it.copy(themeMode = mode) } },
                    label = { Text(label) },
                )
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
    )
}
