package com.example.shoeapp.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.shoeapp.screens.*
import androidx.navigation.NavType
import androidx.navigation.navArgument


sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Shop : Screen("shop")
    object ArrivingShoes : Screen("arriving_shoes") // ✅ new screen
    object Cart : Screen("cart")
    object Profile : Screen("profile")
}

@Composable
fun NavigationGraph(navController: NavHostController, toggleTheme: () -> Unit)
 {
    // ✅ ViewModel must be created inside the @Composable function
    val cartViewModel: CartViewModel = viewModel()

    NavHost(navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(
            route = "details/{name}/{image}/{price}/{desc}",
            arguments = listOf(
                navArgument("name") { type = NavType.StringType },
                navArgument("image") { type = NavType.IntType },
                navArgument("price") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("desc") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val image = backStackEntry.arguments?.getInt("image") ?: 0
            val price = backStackEntry.arguments?.getString("price") // nullable now
            val desc = backStackEntry.arguments?.getString("desc") ?: ""

            ShoeDetailScreen(navController, name, image, price, desc)
        }


        // Auth Screens
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Signup.route) {
            SignupScreen(navController)
        }

        // Main Screens
        composable(Screen.Home.route) {
            MainScreen(navController, Screen.Home.route) {
                HomeScreen(navController)
            }
        }

        composable(Screen.Shop.route) {
            MainScreen(navController, Screen.Shop.route) {
                ShopScreen(navController, cartViewModel)
            }
        }

        composable(Screen.ArrivingShoes.route) {
            MainScreen(navController, Screen.ArrivingShoes.route) {
                ArrivingShoesScreen(navController)
            }
        }
        composable(Screen.Cart.route) {
            MainScreen(navController, Screen.Cart.route) {
                CartScreen(navController, cartViewModel)
            }
        }
        composable(Screen.Profile.route) {
            MainScreen(navController, Screen.Profile.route) {
                ProfileScreen(navController, toggleTheme)
            }
        }
    }
}
