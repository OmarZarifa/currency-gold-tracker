package com.omarzarifa.currencygold

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.omarzarifa.currencygold.ui.AppNavigation
import com.omarzarifa.currencygold.ui.AppViewModel
import com.omarzarifa.currencygold.ui.theme.CurrencyGoldTheme

class MainActivity : AppCompatActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by vm.settings.collectAsState()
            CurrencyGoldTheme(settings.themeMode) {
                AppNavigation(vm)
            }
        }
    }
}
