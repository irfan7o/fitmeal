package com.fitmeal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fitmeal.app.ui.account.AccountScreen
import com.fitmeal.app.ui.food.FoodScreen
import com.fitmeal.app.ui.navigation.Screen
import com.fitmeal.app.ui.scan.ScanResultScreen
import com.fitmeal.app.ui.scan.ScanScreen
import com.fitmeal.app.ui.theme.FitMealTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitMealTheme {
                FitMealApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitMealApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Show bottom bar only on main screens
    val showBottomBar = currentRoute in listOf(
        Screen.Scan.route,
        Screen.Food.route,
        Screen.Account.route
    )
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_scan)) },
                        selected = currentRoute == Screen.Scan.route,
                        onClick = {
                            navController.navigate(Screen.Scan.route) {
                                popUpTo(Screen.Scan.route) { inclusive = true }
                            }
                        }
                    )
                    
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_food)) },
                        selected = currentRoute == Screen.Food.route,
                        onClick = {
                            navController.navigate(Screen.Food.route) {
                                popUpTo(Screen.Scan.route)
                            }
                        }
                    )
                    
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_account)) },
                        selected = currentRoute == Screen.Account.route,
                        onClick = {
                            navController.navigate(Screen.Account.route) {
                                popUpTo(Screen.Scan.route)
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Scan.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Scan.route) {
                ScanScreen(
                    onNavigateToResult = { barcodeValue, barcodeFormat, ocrText ->
                        val route = buildString {
                            append(Screen.ScanResult.route)
                            append("?barcodeValue=${barcodeValue ?: ""}")
                            append("&barcodeFormat=${barcodeFormat ?: ""}")
                            append("&ocrText=${ocrText?.let { java.net.URLEncoder.encode(it, "UTF-8") } ?: ""}")
                        }
                        navController.navigate(route)
                    }
                )
            }
            
            composable(
                route = "${Screen.ScanResult.route}?barcodeValue={barcodeValue}&barcodeFormat={barcodeFormat}&ocrText={ocrText}",
                arguments = listOf(
                    navArgument("barcodeValue") { type = NavType.StringType; defaultValue = "" },
                    navArgument("barcodeFormat") { type = NavType.StringType; defaultValue = "" },
                    navArgument("ocrText") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val barcodeValue = backStackEntry.arguments?.getString("barcodeValue")?.takeIf { it.isNotBlank() }
                val barcodeFormat = backStackEntry.arguments?.getString("barcodeFormat")?.takeIf { it.isNotBlank() }
                val ocrText = backStackEntry.arguments?.getString("ocrText")?.takeIf { it.isNotBlank() }
                    ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                
                ScanResultScreen(
                    barcodeValue = barcodeValue,
                    barcodeFormat = barcodeFormat,
                    ocrText = ocrText,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Food.route) {
                FoodScreen()
            }
            
            composable(Screen.Account.route) {
                AccountScreen()
            }
        }
    }
}
