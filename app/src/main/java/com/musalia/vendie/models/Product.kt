package com.musalia.vendie.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String? = null, // Optional description
    val price: Double,
    val quantity: Int = 0,
    val imageUrl: String? = null, // URL or path to the product image
    val category: String? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val vendorId: String // To associate the product with a specific vendor (Firebase UID)
)