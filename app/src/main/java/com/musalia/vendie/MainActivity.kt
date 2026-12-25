package com.musalia.vendie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.musalia.vendie.core.navigation.VendieNavHost
import com.musalia.vendie.ui.theme.VendieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VendieTheme {
                VendieNavHost()
            }
        }
    }
}