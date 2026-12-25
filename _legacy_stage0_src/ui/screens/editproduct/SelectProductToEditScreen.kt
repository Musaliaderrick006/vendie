package com.musalia.vendie.ui.screens.editproduct

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.DismissDirection
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.musalia.vendie.models.Product
import com.musalia.vendie.navigation.ROUT_EDIT_PRODUCT
import com.musalia.vendie.viewmodels.ProductViewModel


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun SelectProductToEditScreen(
    navController: NavController,
    viewModel: ProductViewModel
) {
    MaterialTheme {
        val productList by viewModel.productList.collectAsState(initial = emptyList())
        var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
        val scope = rememberCoroutineScope()

        // Group products by category
        val groupedProducts = productList
            .filter { it.name.contains(searchQuery.text, ignoreCase = true) }
            .groupBy { it.category ?: "Uncategorized" }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Manage Products") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search products...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.large
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Grouped Product List
                LazyColumn {
                    groupedProducts.forEach { (category, products) ->
                        item {
                            // Category Header
                            Text(
                                text = category,
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        items(products, key = { it.id }) { product ->
                            val dismissState = rememberDismissState()

                            if (dismissState.isDismissed(DismissDirection.EndToStart)) {
                                // Delete action
                                LaunchedEffect(dismissState) {
                                    viewModel.deleteProduct(product)
                                }
                            } else if (dismissState.isDismissed(DismissDirection.StartToEnd)) {
                                // Edit action
                                navController.navigate("$ROUT_EDIT_PRODUCT/${product.id}")
                            }

                            SwipeToDismiss(
                                state = dismissState,
                                directions = setOf(
                                    DismissDirection.EndToStart,
                                    DismissDirection.StartToEnd
                                ),
                                background = {
                                    val color = when (dismissState.dismissDirection) {
                                        DismissDirection.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                                        DismissDirection.EndToStart -> MaterialTheme.colorScheme.errorContainer
                                        null -> MaterialTheme.colorScheme.surface
                                    }

                                    val icon = when (dismissState.dismissDirection) {
                                        DismissDirection.StartToEnd -> Icons.Default.Edit
                                        DismissDirection.EndToStart -> Icons.Default.Delete
                                        else -> null
                                    }

                                    val iconTint = when (dismissState.dismissDirection) {
                                        DismissDirection.StartToEnd -> MaterialTheme.colorScheme.primary
                                        DismissDirection.EndToStart -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = when (dismissState.dismissDirection) {
                                            DismissDirection.StartToEnd -> Alignment.CenterStart
                                            DismissDirection.EndToStart -> Alignment.CenterEnd
                                            else -> Alignment.Center
                                        }
                                    ) {
                                        icon?.let {
                                            Icon(
                                                imageVector = it,
                                                contentDescription = null,
                                                tint = iconTint
                                            )
                                        }
                                    }
                                },
                                dismissContent = {
                                    ProductItem(product = product) {
                                        navController.navigate("$ROUT_EDIT_PRODUCT/${product.id}")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            product.imageUrl?.let { imageUrl ->
                Image(
                    painter = rememberAsyncImagePainter(model = imageUrl),
                    contentDescription = "${product.name} image",
                    modifier = Modifier
                        .size(80.dp)
                        .padding(end = 16.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Price: \$${product.price}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Quantity: ${product.quantity}",
                    style = MaterialTheme.typography.bodyMedium
                )

                product.category?.let {
                    Text(
                        text = "Category: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                product.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val availability = if (product.quantity > 0) "In Stock" else "Out of Stock"
                Text(
                    text = availability,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (product.quantity > 0)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
        }
    }
}