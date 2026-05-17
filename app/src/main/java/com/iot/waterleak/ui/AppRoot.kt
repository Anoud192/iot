package com.iot.waterleak.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.iot.waterleak.R
import com.iot.waterleak.ui.screens.DashboardScreen
import com.iot.waterleak.ui.screens.HistoryScreen
import com.iot.waterleak.ui.screens.SettingsScreen
import com.iot.waterleak.viewmodel.MainViewModel

private sealed class Tab(val route: String, val labelRes: Int) {
    data object Dashboard : Tab("dashboard", R.string.tab_dashboard)
    data object History : Tab("history", R.string.tab_history)
    data object Settings : Tab("settings", R.string.tab_settings)
}

@Composable
fun AppRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Tab.Dashboard.route

    val tabs = listOf(Tab.Dashboard, Tab.History, Tab.Settings)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    Tab.Dashboard -> Icons.Filled.WaterDrop
                                    Tab.History -> Icons.Filled.History
                                    Tab.Settings -> Icons.Filled.Settings
                                },
                                contentDescription = stringResource(tab.labelRes)
                            )
                        },
                        label = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }
        }
    ) { padding ->
        val dashboard by viewModel.dashboard.collectAsStateWithLifecycle()
        val connection by viewModel.connection.collectAsStateWithLifecycle()
        val settings by viewModel.settings.collectAsStateWithLifecycle()
        val history by viewModel.history.collectAsStateWithLifecycle()
        val recentReadings by viewModel.recentReadings.collectAsStateWithLifecycle()
        val storedRows by viewModel.readingCount.collectAsStateWithLifecycle()

        NavHost(
            navController = navController,
            startDestination = Tab.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(Tab.Dashboard.route) {
                DashboardScreen(
                    state = dashboard,
                    connection = connection,
                    threshold = settings.threshold,
                    demoMode = settings.demoMode,
                    recentReadings = recentReadings,
                    storedRows = storedRows,
                    onReconnect = { viewModel.reconnect() },
                    onSimulateLeak = { viewModel.simulateLeak() },
                    onTestNotification = { viewModel.testNotification() },
                    onThresholdChange = { viewModel.adjustThreshold(it) }
                )
            }
            composable(Tab.History.route) {
                HistoryScreen(
                    events = history,
                    onClear = { viewModel.clearHistory() }
                )
            }
            composable(Tab.Settings.route) {
                SettingsScreen(
                    settings = settings,
                    onSave = { viewModel.updateSettings(it) },
                    onLanguageChange = { viewModel.setLanguage(it) }
                )
            }
        }
    }
}
