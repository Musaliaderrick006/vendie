package com.musalia.vendie.domain.model

data class CatalogItemRecord(
    val id: String,
    val businessId: String,
    val name: String,
    val sku: String?,
    val unitLabel: String,
    val costPriceCents: Long,
    val sellingPriceCents: Long,
    val quantityOnHand: Double,
    val lowStockThreshold: Double,
    val isActive: Boolean,
    val updatedAtEpochMs: Long
) {
    val isLowStock: Boolean
        get() = isActive && quantityOnHand <= lowStockThreshold
}

enum class StockMovementType {
    RESTOCK,
    SALE_DEDUCTION,
    ADJUSTMENT,
    WASTAGE
}

data class StockMovementRecord(
    val id: String,
    val businessId: String,
    val itemId: String,
    val type: StockMovementType,
    val quantityDelta: Double,
    val unitCostCents: Long,
    val note: String?,
    val createdAtEpochMs: Long
)