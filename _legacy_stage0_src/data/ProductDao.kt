package com.musalia.vendie.data

import androidx.room.*
import com.musalia.vendie.models.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long // Good practice to return the ID

    @Query("SELECT * FROM products WHERE vendorId = :vendorId")
    fun getAllProductsForVendor(vendorId: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :productId")
    fun getProductById(productId: Int): Flow<Product?>

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    // You can remove or comment out the getAllProducts() if you are strictly using the vendor-specific one
    // @Query("SELECT * FROM products")
    // fun getAllProducts(): Flow<List<Product>>
}