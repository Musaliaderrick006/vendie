package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.StockMovementRecord
import com.musalia.vendie.domain.model.StockMovementType
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeItems(businessId: String): Flow<List<CatalogItemRecord>>
    fun observeRecentMovements(businessId: String, limit: Int = 50): Flow<List<StockMovementRecord>>
    suspend fun createItem(
        businessId: String,
        name: String,
        sku: String?,
        unitLabel: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        openingQuantity: Double,
        lowStockThreshold: Double
    ): AppResult<CatalogItemRecord>
    suspend fun updatePricingAndThreshold(
        businessId: String,
        itemId: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        lowStockThreshold: Double
    ): AppResult<Unit>
    suspend fun updateItem(
        businessId: String,
        itemId: String,
        name: String,
        unitLabel: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        lowStockThreshold: Double
    ): AppResult<Unit>
    suspend fun archiveItem(businessId: String, itemId: String): AppResult<Unit>
    suspend fun adjustStock(
        businessId: String,
        itemId: String,
        type: StockMovementType,
        quantityDelta: Double,
        note: String?
    ): AppResult<CatalogItemRecord>
}