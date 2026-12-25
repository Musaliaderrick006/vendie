package com.musalia.vendie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.musalia.vendie.navigation.AppNavHost
import com.musalia.vendie.ui.theme.VendieTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VendieTheme {
                AppNavHost()
            }
        }
    }
}
