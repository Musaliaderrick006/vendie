package com.musalia.vendie.ui.screens.productlist

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.musalia.vendie.R
import com.musalia.vendie.data.ProductDatabase
import com.musalia.vendie.data.ProductRepository
import com.musalia.vendie.models.Product
import com.musalia.vendie.navigation.ROUT_ADD_PRODUCT
import com.musalia.vendie.navigation.ROUT_PRODUCT_LIST
import com.musalia.vendie.viewmodels.AuthViewModel
import com.musalia.vendie.viewmodels.ProductViewModel
import com.musalia.vendie.viewmodels.ProductViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController, authViewModel: AuthViewModel) {
    val context = LocalContext.current
    val productDao = remember { ProductDatabase.getDatabase(context).productDao() }
    val productRepository = remember { ProductRepository(productDao) }

    // Delay the ViewModel creation until vendorId is non-null
    val vendorId = authViewModel.currentUser?.uid

    // If vendorId is null, show a loading screen
    if (vendorId.isNullOrEmpty()) {
        // Show loading indicator until vendorId is available
        CircularProgressIndicator(modifier = Modifier.fillMaxSize())
        return
    }

    // Once vendorId is available, proceed with the ViewModel setup
    val productViewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(productRepository, vendorId)
    )

    // Using the correct product list
    val productList by productViewModel.productList.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val filteredProducts = productList.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.product_list_title), fontSize = 20.sp) },
                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = Color.LightGray),
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Product List") },
                            onClick = {
                                navController.navigate(ROUT_PRODUCT_LIST) { launchSingleTop = true }
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Product") },
                            onClick = {
                                navController.navigate(ROUT_ADD_PRODUCT) { launchSingleTop = true }
                                showMenu = false
                            }
                        )
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Products") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            )

            if (filteredProducts.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No matching products.", color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.navigate(ROUT_ADD_PRODUCT) }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Product")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add First Product")
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    // Use the 'items' extension function to iterate over the list
                    items(filteredProducts) { product ->
                        ProductItem(
                            navController = navController,
                            product = product,
                            onDelete = { productViewModel.deleteProduct(product) }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ProductItem(
    navController: NavController,
    product: Product,
    onDelete: (Product) -> Unit
) {
    val painter: Painter = rememberAsyncImagePainter(model = product.imageUrl?.let { Uri.parse(it) })
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete '${product.name}'?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(product)
                    showDialog = false
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                // Ensure product.id is correctly accessed
                if (product.id != 0) navController.navigate("edit_product/${product.id}")
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painter,
                contentDescription = "Product Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 16.dp)
            ) {
                Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Ksh ${product.price}", fontSize = 16.sp, color = Color.White)
                product.description?.let {
                    Text(it, fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                IconButton(onClick = {
                    // Ensure product.id is correctly accessed
                    if (product.id != 0) navController.navigate("edit_product/${product.id}")
                }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                }
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    NavigationBar(containerColor = Color(0xFFA2B9A2)) {
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(ROUT_ADD_PRODUCT) },
            icon = { Icon(Icons.Default.AddCircle, contentDescription = "Add") },
            label = { Text("Add") }
        )
    }
}