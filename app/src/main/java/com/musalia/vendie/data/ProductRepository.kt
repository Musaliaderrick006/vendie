package com.musalia.vendie.data

import com.musalia.vendie.models.Product
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {

    fun getAllProductsForVendor(vendorId: String): Flow<List<Product>> {
        return productDao.getAllProductsForVendor(vendorId)
    }

    fun getProductById(productId: Int): Flow<Product?> {
        return productDao.getProductById(productId)
    }

    suspend fun insertProduct(product: Product): Long { // Return the row ID
        return productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }
}