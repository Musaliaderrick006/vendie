package com.musalia.vendie.ui.screens.editproduct

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.musalia.vendie.R
import com.musalia.vendie.navigation.ROUT_ADD_PRODUCT
import com.musalia.vendie.navigation.ROUT_PRODUCT_LIST
import com.musalia.vendie.viewmodels.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(
    productId: Int?,
    navController: NavController,
    viewModel: ProductViewModel
) {
    val context = LocalContext.current
    val product by viewModel.getProductById(productId ?: -1).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("0") }
    var category by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState() // Remember the scroll state

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val errorColor = MaterialTheme.colorScheme.error
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageUrl = it.toString()
                Toast.makeText(context, R.string.image_selected, Toast.LENGTH_SHORT).show()
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_product)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = primaryColor
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.menu),
                            tint = primaryColor
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(surfaceVariantColor)
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.home), color = onSurfaceColor) },
                            onClick = {
                                navController.navigate(ROUT_PRODUCT_LIST) { launchSingleTop = true }
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.add_product),
                                    color = onSurfaceColor
                                )
                            },
                            onClick = {
                                navController.navigate(ROUT_ADD_PRODUCT) { launchSingleTop = true }
                                showMenu = false
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surfaceVariantColor)
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.edit_product),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp),
                color = onSurfaceColor
            )

            if (product != null) {
                LaunchedEffect(productId) {
                    name = product?.name ?: ""
                    description = product?.description ?: ""
                    price = product?.price?.toString() ?: ""
                    imageUrl = product?.imageUrl ?: ""
                    quantity = product?.quantity?.toString() ?: "0"
                    category = product?.category ?: ""
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.product_name)) },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.name)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.description)) },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = stringResource(R.string.description)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    )
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(stringResource(R.string.price)) },
                    leadingIcon = { Icon(Icons.Filled.MonetizationOn, contentDescription = stringResource(R.string.price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    )
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text(stringResource(R.string.quantity)) },
                    leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = stringResource(R.string.quantity)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    )
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(stringResource(R.string.category)) },
                    leadingIcon = { Icon(Icons.Default.List, contentDescription = stringResource(R.string.category)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        focusedLabelColor = primaryColor
                    )
                )

                if (imageUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(model = imageUrl),
                        contentDescription = stringResource(R.string.product_image),
                        modifier = Modifier
                            .size(200.dp)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .background(Color.LightGray, shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = stringResource(R.string.pick_image))
                            Text(stringResource(R.string.tap_to_pick_image), color = Color.DarkGray)
                        }
                    }
                }

                Button(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = surfaceVariantColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = stringResource(R.string.change_image), color = onSurfaceColor)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val updatedPrice = price.toDoubleOrNull()
                        val updatedQuantity = quantity.toIntOrNull() ?: 0
                        if (updatedPrice != null) {
                            viewModel.updateProduct(
                                product!!.copy(
                                    name = name,
                                    description = description,
                                    price = updatedPrice,
                                    imageUrl = imageUrl,
                                    quantity = updatedQuantity,
                                    category = category
                                )
                            )
                            Toast.makeText(context, R.string.product_updated, Toast.LENGTH_SHORT)
                                .show()
                            navController.popBackStack()
                        } else {
                            Toast.makeText(context, R.string.invalid_price, Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text(stringResource(R.string.update_product_button), color = onPrimaryColor)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        product?.let {
                            viewModel.deleteProduct(it)
                            Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                            navController.navigate(ROUT_PRODUCT_LIST) {
                                popUpTo(ROUT_PRODUCT_LIST) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = errorColor)
                ) {
                    Text("Delete Product", color = onPrimaryColor)
                }
            } else if (productId == null) {
                Text(stringResource(R.string.no_product_id), color = errorColor)
                GoBackButton(navController, primaryColor, onPrimaryColor, RoundedCornerShape(12.dp))
            } else {
                Text(stringResource(R.string.product_not_found), color = errorColor)
                GoBackButton(navController, primaryColor, onPrimaryColor, RoundedCornerShape(12.dp))
            }
        }
    }
}

@Composable
fun GoBackButton(navController: NavController, buttonColor: Color, textColor: Color, shape: RoundedCornerShape) {
    Button(
        onClick = { navController.popBackStack() },
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .height(50.dp),
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
    ) {
        Text(stringResource(R.string.go_back), color = textColor)
    }
}