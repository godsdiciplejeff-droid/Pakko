package com.example.pakko.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pakko.ui.addpackage.AddPackageScreen
import com.example.pakko.ui.packagedetail.PackageDetailScreen
import com.example.pakko.ui.packagelist.PackageListScreen

@Composable
fun PakkoNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = PackageListRoute, modifier = modifier) {
        composable<PackageListRoute> {
            PackageListScreen(
                onPackageClick = { id -> navController.navigate(PackageDetailRoute(id)) },
                onAddClick = { navController.navigate(AddPackageRoute) },
            )
        }
        composable<PackageDetailRoute> {
            PackageDetailScreen(onBack = { navController.popBackStack() })
        }
        composable<AddPackageRoute> {
            AddPackageScreen(
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate(PackageDetailRoute(id)) {
                        popUpTo<AddPackageRoute> { inclusive = true }
                    }
                },
            )
        }
    }
}
