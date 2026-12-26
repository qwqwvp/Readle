package com.readle.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.readle.app.ui.details.DetailsScreen
import com.readle.app.ui.import.ImportScreen
import com.readle.app.ui.library.LibraryScreen
import com.readle.app.ui.reader.ReaderScreen
import com.readle.app.ui.settings.SettingsScreen
import com.readle.app.ui.theme.ReadleBackground
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Library.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.background(ReadleBackground)
    ) {
        composable(Screen.Library.route) {
            LibraryScreen(
                onNavigateToReader = { bookId ->
                    navController.navigate(Screen.Reader.createRoute(bookId))
                },
                onNavigateToDetails = { bookId ->
                    navController.navigate(Screen.Details.createRoute(bookId))
                },
                onNavigateToImport = {
                    navController.navigate(Screen.Import.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.Reader.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: return@composable
            ReaderScreen(
                bookId = bookId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Import.route) {
            ImportScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Details.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: return@composable
            DetailsScreen(
                bookId = bookId,
                onBack = { navController.popBackStack() },
                onRead = { navController.navigate(Screen.Reader.createRoute(bookId)) }
            )
        }
    }
}
