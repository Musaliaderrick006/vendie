package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.musalia.vendie.domain.model.StockMovementType

@Entity(
    tableName = "catalog_items",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("businessId"),
        Index(value = ["businessId", "name"])
    ]
)
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val sku: String? = null,
    val unitLabel: String = "unit",
    val costPriceCents: Long,
    val sellingPriceCents: Long,
    val quantityOnHand: Double,
    val lowStockThreshold: Double = 5.0,
    val isActive: Boolean = true,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CatalogItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("businessId"),
        Index("itemId"),
        Index(value = ["businessId", "createdAtEpochMs"])
    ]
)
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val itemId: String,
    val type: StockMovementType,
    val quantityDelta: Double,
    val unitCostCents: Long,
    val note: String? = null,
    val createdAtEpochMs: Long
)