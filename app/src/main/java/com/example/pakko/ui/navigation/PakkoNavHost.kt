package com.example.pakko.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pakko.data.repository.AuthState
import com.example.pakko.ui.alerts.AlertsScreen
import com.example.pakko.ui.auth.AuthScreen
import com.example.pakko.ui.components.PakkoHeader
import com.example.pakko.ui.history.HistoryScreen
import com.example.pakko.ui.home.TrackHomeScreen
import com.example.pakko.ui.packagedetail.PackageDetailScreen
import kotlin.reflect.KClass

private enum class Tab(val route: Any, val routeClass: KClass<*>, val label: String, val icon: ImageVector) {
    TRACK(TrackRoute, TrackRoute::class, "Track", Icons.Outlined.LocalShipping),
    ALERTS(AlertsRoute, AlertsRoute::class, "Alerts", Icons.Outlined.Notifications),
    HISTORY(HistoryRoute, HistoryRoute::class, "History", Icons.Outlined.History),
}

@Composable
fun PakkoApp(viewModel: PakkoAppViewModel = hiltViewModel()) {
    val shell by viewModel.uiState.collectAsStateWithLifecycle()
    when (val auth = shell.authState) {
        AuthState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        AuthState.SignedOut -> AuthScreen()
        is AuthState.SignedIn -> PakkoMainShell(
            shell = shell,
            accountEmail = shell.profile?.email ?: auth.email,
            onSignOut = viewModel::onSignOut,
        )
    }
}

@Composable
private fun PakkoMainShell(shell: PakkoAppUiState, accountEmail: String?, onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentTab = Tab.entries.firstOrNull { destination?.hasRoute(it.routeClass) == true }

    Scaffold(
        // Insets are handled by the header/nav bar here and by each full-screen destination.
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (currentTab != null) {
                PakkoHeader(
                    activeCount = shell.activeCount,
                    accountEmail = accountEmail,
                    onSignOut = onSignOut,
                    modifier = Modifier.statusBarsPadding(),
                )
            }
        },
        bottomBar = {
            if (currentTab != null) {
                PakkoBottomBar(destination, shell.unreadAlerts) { tab -> navController.navigateToTab(tab) }
            }
        },
    ) { innerPadding ->
        NavHost(navController, startDestination = TrackRoute, modifier = Modifier.padding(innerPadding)) {
            val openPackage: (Long) -> Unit = { id -> navController.navigate(PackageDetailRoute(id)) }
            composable<TrackRoute> { TrackHomeScreen(onPackageClick = openPackage) }
            composable<AlertsRoute> { AlertsScreen(onPackageClick = openPackage) }
            composable<HistoryRoute> { HistoryScreen(onPackageClick = openPackage) }
            composable<PackageDetailRoute> { PackageDetailScreen(onBack = { navController.popBackStack() }) }
        }
    }
}

@Composable
private fun PakkoBottomBar(destination: NavDestination?, unreadAlerts: Int, onSelect: (Tab) -> Unit) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = destination?.hasRoute(tab.routeClass) == true,
                    onClick = { onSelect(tab) },
                    icon = {
                        if (tab == Tab.ALERTS && unreadAlerts > 0) {
                            BadgedBox(badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.primary) { Text("$unreadAlerts") }
                            }) { Icon(tab.icon, contentDescription = null) }
                        } else {
                            Icon(tab.icon, contentDescription = null)
                        }
                    },
                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.tertiary,
                        selectedTextColor = MaterialTheme.colorScheme.tertiary,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

private fun NavHostController.navigateToTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
