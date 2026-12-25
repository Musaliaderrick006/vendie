package com.musalia.vendie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import com.musalia.vendie.core.navigation.VendieNavHost
import com.musalia.vendie.core.ui.VendieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VendieTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    VendieNavHost()
                }
            }
        }
    }
}