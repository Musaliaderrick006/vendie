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
    /** Services are sold without stock. */
    val isService: Boolean
        get() = unitLabel.equals(SERVICE_UNIT, ignoreCase = true)

    val isLowStock: Boolean
        get() = isActive && !isService && quantityOnHand <= lowStockThreshold
}

const val SERVICE_UNIT = "service"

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