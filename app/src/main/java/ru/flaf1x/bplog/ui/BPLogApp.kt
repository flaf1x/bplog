package ru.flaf1x.bplog.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.flaf1x.bplog.ui.add.AddEntryScreen
import ru.flaf1x.bplog.ui.home.HomeScreen
import ru.flaf1x.bplog.ui.settings.SettingsScreen

import androidx.navigation.NavHostController
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

@Composable
fun BPLogApp(
    viewModel: BPViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
    ) {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddEntryClick = { navController.navigate("add_entry/-1") },
                onEditEntryClick = { id -> navController.navigate("add_entry/$id") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable(
            route = "add_entry/{entryId}",
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getInt("entryId") ?: -1
            AddEntryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                entryId = entryId
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
