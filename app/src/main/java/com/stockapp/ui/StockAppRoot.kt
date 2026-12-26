package com.stockapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.stockapp.ui.detail.DetailScreen
import com.stockapp.ui.main.MainScreen
import com.stockapp.ui.main.MainViewModel
import com.stockapp.ui.theme.StockAppTheme

@Composable
fun StockAppRoot() {
    val mainViewModel: MainViewModel = viewModel()
    val mainState by mainViewModel.state.collectAsStateWithLifecycle()
    StockAppTheme(convention = mainState.colorConvention) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "main") {
            composable("main") {
                MainScreen(
                    onStockClick = { symbol -> navController.navigate("detail/$symbol") },
                    viewModel = mainViewModel,
                )
            }
            composable(
                route = "detail/{symbol}",
                arguments = listOf(navArgument("symbol") { type = NavType.StringType }),
            ) { entry ->
                val symbol = entry.arguments?.getString("symbol").orEmpty()
                DetailScreen(
                    symbol = symbol,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
