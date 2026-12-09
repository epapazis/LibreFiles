package org.librefiles.app

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.librefiles.core.common.AppearanceSettings
import org.librefiles.core.common.ThemeMode
import org.librefiles.feature.dashboard.DashboardScreen
import org.librefiles.feature.dashboard.DashboardViewModel
import org.librefiles.feature.settings.SettingsScreen

private object Routes {
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
}

@Composable
fun LibreFilesApp(
    container: AppContainer,
    settings: AppearanceSettings,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.DASHBOARD) {
        composable(Routes.DASHBOARD) {
            val viewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.factory(container.storageRepository),
            )
            DashboardScreen(
                viewModel = viewModel,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                versionName = BuildConfig.VERSION_NAME,
                onThemeModeSelected = onThemeModeSelected,
                onDynamicColorChanged = onDynamicColorChanged,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
