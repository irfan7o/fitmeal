package com.fitmeal.app.ui.navigation

sealed class Screen(val route: String) {
    object Scan : Screen("scan")
    object ScanResult : Screen("scan_result")
    object Food : Screen("food")
    object Account : Screen("account")
}
