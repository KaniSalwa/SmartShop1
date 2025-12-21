package com.example.smartshop1.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartshop1.auth.AuthViewModel
import com.example.smartshop1.auth.LoginScreen
import com.example.smartshop1.domain.model.Product
import com.example.smartshop1.ui.HomeScreen
import com.example.smartshop1.ui.products.ProductFormScreen
import com.example.smartshop1.ui.products.ProductViewModel
import com.example.smartshop1.ui.products.ProductsScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Products : Screen("products")
    object AddProduct : Screen("add_product")
    object EditProduct : Screen("edit_product/{productJson}") {
        fun createRoute(product: Product): String {
            val json = Gson().toJson(product)
            return "edit_product/$json"
        }
    }
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()

    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Écran de connexion
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Écran d'accueil
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToProducts = {
                    navController.navigate(Screen.Products.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Liste des produits
        composable(Screen.Products.route) {
            ProductsScreen(
                viewModel = productViewModel,
                onAddProduct = {
                    navController.navigate(Screen.AddProduct.route)
                },
                onEditProduct = { product ->
                    navController.navigate(Screen.EditProduct.createRoute(product))
                }
            )
        }

        // Ajouter un produit
        composable(Screen.AddProduct.route) {
            ProductFormScreen(
                viewModel = productViewModel,
                product = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Modifier un produit
        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(
                navArgument("productJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val productJson = backStackEntry.arguments?.getString("productJson")
            val product = Gson().fromJson(productJson, Product::class.java)

            ProductFormScreen(
                viewModel = productViewModel,
                product = product,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}