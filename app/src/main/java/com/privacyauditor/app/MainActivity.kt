package com.privacyauditor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.privacyauditor.app.ui.navigation.ScreenRoute
import com.privacyauditor.app.ui.screens.AppDetailScreen
import com.privacyauditor.app.ui.screens.DashboardScreen
import com.privacyauditor.app.ui.screens.SettingsScreen
import com.privacyauditor.app.ui.screens.TrackerMonitorScreen
import com.privacyauditor.app.ui.theme.AIPRIVACYAUDITORTheme
import com.privacyauditor.app.ui.viewmodel.PrivacyAuditorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PrivacyAuditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIPRIVACYAUDITORTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val backStack = rememberNavBackStack(ScreenRoute.Dashboard)

                    NavDisplay(
                        backStack = backStack,
                        entryProvider = entryProvider {
                            entry<ScreenRoute.Dashboard> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onAppClick = { packageName ->
                                        backStack.add(ScreenRoute.AppDetail(packageName))
                                    },
                                    onTrackerClick = {
                                        backStack.add(ScreenRoute.TrackerMonitor)
                                    },
                                    onSettingsClick = {
                                        backStack.add(ScreenRoute.Settings)
                                    }
                                )
                            }
                            entry<ScreenRoute.AppDetail> { route ->
                                AppDetailScreen(
                                    packageName = route.packageName,
                                    viewModel = viewModel,
                                    onBackClick = { backStack.removeLastOrNull() }
                                )
                            }
                            entry<ScreenRoute.TrackerMonitor> {
                                TrackerMonitorScreen(
                                    viewModel = viewModel,
                                    onBackClick = { backStack.removeLastOrNull() }
                                )
                            }
                            entry<ScreenRoute.Settings> {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onBackClick = { backStack.removeLastOrNull() }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
