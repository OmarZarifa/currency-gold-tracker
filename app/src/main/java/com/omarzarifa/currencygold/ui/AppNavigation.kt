package com.omarzarifa.currencygold.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.ui.alerts.AlertsScreen
import com.omarzarifa.currencygold.ui.charts.ChartsScreen
import com.omarzarifa.currencygold.ui.rates.RatesScreen
import com.omarzarifa.currencygold.ui.settings.SettingsScreen

private enum class Tab(val route: String, val labelRes: Int, val icon: ImageVector) {
    RATES("rates", R.string.tab_rates, Icons.Filled.ShowChart),
    CHARTS("charts", R.string.tab_charts, Icons.Filled.Timeline),
    ALERTS("alerts", R.string.tab_alerts, Icons.Filled.Notifications),
    SETTINGS("settings", R.string.tab_settings, Icons.Filled.Settings),
}

@Composable
fun AppNavigation(vm: AppViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Tab.RATES.route, modifier = Modifier.padding(padding)) {
            composable(Tab.RATES.route) { RatesScreen(vm) }
            composable(Tab.CHARTS.route) { ChartsScreen(vm) }
            composable(Tab.ALERTS.route) { AlertsScreen(vm) }
            composable(Tab.SETTINGS.route) { SettingsScreen(vm) }
        }
    }
}
