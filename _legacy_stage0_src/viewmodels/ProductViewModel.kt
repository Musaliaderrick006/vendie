package com.musalia.vendie.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.data.ProductRepository
import com.musalia.vendie.models.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(
    private val repository: ProductRepository,
    private val vendorId: String
) : ViewModel() {

    // Product list for the current vendor
    val productList: StateFlow<List<Product>> =
        repository.getAllProductsForVendor(vendorId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Get a single product by ID
    fun getProductById(productId: Int): StateFlow<Product?> =
        repository.getProductById(productId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Add a new product
    fun addProduct(
        name: String,
        description: String? = null,
        price: Double,
        quantity: Int = 0,
        imageUrl: String? = null,
        category: String? = null
    ) {
        viewModelScope.launch {
            val product = Product(
                name = name,
                description = description,
                price = price,
                quantity = quantity,
                imageUrl = imageUrl,
                category = category,
                vendorId = vendorId
            )
            repository.insertProduct(product)
        }
    }

    // Update an existing product
    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }

    // Delete a product
    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }
}
