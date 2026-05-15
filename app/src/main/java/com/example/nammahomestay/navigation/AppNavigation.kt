package com.example.nammahomestay.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nammahomestay.screens.auth.LoginScreen
import com.example.nammahomestay.screens.auth.ProfileScreen
import com.example.nammahomestay.screens.auth.RegisterScreen
import com.example.nammahomestay.screens.auth.RoleSelectionScreen
import com.example.nammahomestay.screens.booking.BookingScreen
import com.example.nammahomestay.screens.home.DetailsScreen
import com.example.nammahomestay.screens.home.HomeScreen
import com.example.nammahomestay.screens.owner.AddHomestayScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        composable("role_selection") {
            RoleSelectionScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable(
            "details/{homestayId}",
            arguments = listOf(navArgument("homestayId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("homestayId") ?: ""
            DetailsScreen(navController, id)
        }

        composable(
            "booking/{homestayId}",
            arguments = listOf(navArgument("homestayId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("homestayId") ?: ""
            BookingScreen(navController, id)
        }

        composable("owner_dashboard") {
            // Updated to go straight to add homestay for now
            AddHomestayScreen(navController)
        }

        composable("profile") {
            ProfileScreen(navController)
        }
    }
}