// ProductViewModelFactory.kt
package com.musalia.vendie.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.musalia.vendie.data.ProductRepository

class ProductViewModelFactory(
    private val repository: ProductRepository,
    private val vendorId: String // Add vendorId as a parameter
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(repository, vendorId) as T // Pass vendorId here
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}