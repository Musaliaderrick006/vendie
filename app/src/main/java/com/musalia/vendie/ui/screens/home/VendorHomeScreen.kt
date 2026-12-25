package com.musalia.vendie.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import com.google.firebase.auth.FirebaseAuth
import com.musalia.vendie.R
import com.musalia.vendie.navigation.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPagerApi::class)
@Composable
fun VendorHomeScreen(
    navController: NavController,
    vendorName: String
) {
    var selectedTab by remember { mutableStateOf(ROUT_VENDOR_HOME_SCREEN) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    val images = listOf(
        R.drawable.vendie_banner1,
        R.drawable.vendie_banner2,
        R.drawable.vendie_banner3
    )

    val pagerState = rememberPagerState(initialPage = 0)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        coroutineScope.launch {
            delay(3000)
            val nextPage = (pagerState.currentPage + 1) % images.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Welcome to Vendie...",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = onPrimaryColor
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryColor),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = surfaceVariantColor) {
                NavigationBarItem(
                    selected = selectedTab == ROUT_VENDOR_HOME_SCREEN,
                    onClick = {
                        selectedTab = ROUT_VENDOR_HOME_SCREEN
                        navController.navigate(ROUT_VENDOR_HOME_SCREEN) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == ROUT_ADD_PRODUCT,
                    onClick = {
                        selectedTab = ROUT_ADD_PRODUCT
                        navController.navigate(ROUT_ADD_PRODUCT) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                    label = { Text("Add") }
                )
                NavigationBarItem(
                    selected = selectedTab == ROUT_SELECT_EDIT_PRODUCT,
                    onClick = {
                        selectedTab = ROUT_SELECT_EDIT_PRODUCT
                        navController.navigate(ROUT_SELECT_EDIT_PRODUCT) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Edit") },
                    label = { Text("Edit") }
                )
                NavigationBarItem(
                    selected = selectedTab == ROUT_NOTES,
                    onClick = {
                        selectedTab = ROUT_NOTES
                        navController.navigate(ROUT_NOTES) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.StickyNote2, contentDescription = "Notes") },
                    label = { Text("Notes") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showLogoutDialog = true },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = "Logout") },
                    label = { Text("Logout") }
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            HorizontalPager(
                count = images.size,
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(bottom = 16.dp)
            ) { page ->
                Image(
                    painter = painterResource(id = images[page]),
                    contentDescription = "Banner ${page + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                HomeCard(
                    title = "Total Products",
                    value = "150",
                    onClick = { navController.navigate(ROUT_PRODUCT_LIST) },
                    shape = RoundedCornerShape(12.dp),
                    titleColor = onSurfaceVariantColor,
                    valueColor = primaryColor,
                    cardColor = surfaceVariantColor
                )
                HomeCard(
                    title = "In Stock",
                    value = "120",
                    shape = RoundedCornerShape(12.dp),
                    titleColor = onSurfaceVariantColor,
                    valueColor = primaryColor,
                    cardColor = surfaceVariantColor
                )
            }

            TipOfTheDayCard()
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Confirm Logout") },
                text = { Text("Are you sure you want to log out?") },
                confirmButton = {
                    TextButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        showLogoutDialog = false
                        navController.navigate(ROUT_LOGIN) {
                            popUpTo(0) { inclusive = true } // Clears the back stack
                        }
                    }) {
                        Text("Logout")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun HomeCard(
    title: String,
    value: String? = null,
    onClick: () -> Unit = {},
    shape: RoundedCornerShape = RoundedCornerShape(8.dp),
    titleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: Color = MaterialTheme.colorScheme.primary,
    cardColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Surface(
        modifier = Modifier
            .wrapContentSize()
            .clickable(onClick = onClick),
        shape = shape,
        color = cardColor,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = titleColor)
            value?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(it, color = valueColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TipOfTheDayCard() {
    val tips = listOf(
        "Smile! A friendly face sells more than a great product.",
        "Keep your stall clean and organized.",
        "Offer loyalty rewards to returning customers.",
        "Display your top-sellers visibly.",
        "Use clear signage for products and prices."
    )
    val tip = remember { tips.random() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("💡 Tip of the Day", style = MaterialTheme.typography.titleMedium, color = Color(0xFF92400E))
            Spacer(modifier = Modifier.height(8.dp))
            Text(tip, color = Color.Black)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VendorHomeScreenPreview() {
    VendorHomeScreen(rememberNavController(), "TestVendor")
}
