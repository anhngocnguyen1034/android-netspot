package com.anhnn.android_netspot.ui.navigation

sealed class Screen(val route: String){

    data object Dashboard : Screen("dashboard_screen")

}