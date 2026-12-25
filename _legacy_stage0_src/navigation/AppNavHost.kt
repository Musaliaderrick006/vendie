package com.musalia.vendie.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.musalia.vendie.data.ProductDatabase
import com.musalia.vendie.data.ProductRepository
import com.musalia.vendie.ui.screens.addproduct.AddProductScreen
import com.musalia.vendie.ui.screens.editproduct.EditProductScreen
import com.musalia.vendie.ui.screens.editproduct.SelectProductToEditScreen
import com.musalia.vendie.ui.screens.home.VendorHomeScreen
import com.musalia.vendie.ui.screens.productlist.ProductListScreen
import com.musalia.vendie.ui.screens.auth.LoginScreen
import com.musalia.vendie.ui.screens.auth.SignupScreen
import com.musalia.vendie.ui.screens.notes.NotesScreen
import com.musalia.vendie.viewmodels.AuthViewModel
import com.musalia.vendie.viewmodels.ProductViewModel
import com.musalia.vendie.viewmodels.ProductViewModelFactory
import com.musalia.vendie.ui.screens.splash.SplashScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var isLoading by remember { mutableStateOf(true) }

    val vendorName = remember { "Vendor One" } // Replace with actual vendor UID or name
    val context = LocalContext.current
    val productDao = remember { ProductDatabase.getDatabase(context).productDao() }
    val productRepository = remember { ProductRepository(productDao) }

    val productViewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(productRepository, vendorName)
    )

    LaunchedEffect(Unit) {
        delay(2000)
        isLoading = false
        navController.navigate(ROUT_SIGNUP) {
            popUpTo(ROUT_SPLASH_SCREEN) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUT_SPLASH_SCREEN
    ) {
        composable(ROUT_SPLASH_SCREEN) {
            SplashScreen(navController = navController)
        }

        composable(ROUT_SIGNUP) {
            SignupScreen(navController = navController)
        }

        composable(ROUT_LOGIN) {
            LoginScreen(navController = navController)
        }

        composable(ROUT_VENDOR_HOME_SCREEN) {
            VendorHomeScreen(navController = navController, vendorName = vendorName)
        }

        composable(ROUT_ADD_PRODUCT) {
            AddProductScreen(navController = navController, viewModel = productViewModel)
        }

        composable(ROUT_PRODUCT_LIST) {
            val authViewModel: AuthViewModel = viewModel()
            ProductListScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(
            route = "$ROUT_EDIT_PRODUCT/{$ARG_PRODUCT_ID}",
            arguments = listOf(navArgument(ARG_PRODUCT_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt(ARG_PRODUCT_ID)
            if (productId != null) {
                EditProductScreen(
                    productId = productId,
                    navController = navController,
                    viewModel = productViewModel
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: Product ID not provided", fontSize = 18.sp)
                }
            }
        }

        composable(ROUT_SELECT_EDIT_PRODUCT) {
            SelectProductToEditScreen(
                navController = navController,
                viewModel = productViewModel
            )
        }
        // Add NotesScreen to the NavHost
        composable(ROUT_NOTES) {
            NotesScreen(navController = navController)
        }
    }
}



