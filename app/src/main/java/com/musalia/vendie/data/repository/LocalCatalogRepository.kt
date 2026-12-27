package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.core.common.VendieLogger
import com.musalia.vendie.data.local.dao.CatalogDao
import com.musalia.vendie.data.local.entity.CatalogItemEntity
import com.musalia.vendie.data.local.entity.StockMovementEntity
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.StockMovementRecord
import com.musalia.vendie.domain.model.StockMovementType
import com.musalia.vendie.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalCatalogRepository(
    private val catalogDao: CatalogDao
) : CatalogRepository {

    override fun observeItems(businessId: String): Flow<List<CatalogItemRecord>> =
        catalogDao.observeItems(businessId).map { list -> list.map { it.toDomain() } }

    override fun observeRecentMovements(businessId: String, limit: Int): Flow<List<StockMovementRecord>> =
        catalogDao.observeRecentMovements(businessId, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun createItem(
        businessId: String,
        name: String,
        sku: String?,
        unitLabel: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        openingQuantity: Double,
        lowStockThreshold: Double
    ): AppResult<CatalogItemRecord> {
        val cleanName = name.trim()
        if (cleanName.length < 2) return AppResult.Error("Item name is required.")
        if (costPriceCents < 0 || sellingPriceCents < 0) {
            return AppResult.Error("Prices cannot be negative.")
        }
        if (openingQuantity < 0.0 || lowStockThreshold < 0.0) {
            return AppResult.Error("Quantities cannot be negative.")
        }

        val now = System.currentTimeMillis()
        val itemId = IdGenerator.newId()
        val entity = CatalogItemEntity(
            id = itemId,
            businessId = businessId,
            name = cleanName,
            sku = sku?.trim()?.ifBlank { null },
            unitLabel = unitLabel.trim().ifBlank { "unit" },
            costPriceCents = costPriceCents,
            sellingPriceCents = sellingPriceCents,
            quantityOnHand = openingQuantity,
            lowStockThreshold = lowStockThreshold,
            isActive = true,
            updatedAtEpochMs = now
        )
        catalogDao.insertItem(entity)

        if (openingQuantity > 0.0) {
            catalogDao.insertMovement(
                StockMovementEntity(
                    id = IdGenerator.newId(),
                    businessId = businessId,
                    itemId = itemId,
                    type = StockMovementType.RESTOCK,
                    quantityDelta = openingQuantity,
                    unitCostCents = costPriceCents,
                    note = "Opening stock",
                    createdAtEpochMs = now
                )
            )
        }
        VendieLogger.i("CatalogRepo", "Created item $itemId in business $businessId")
        return AppResult.Success(entity.toDomain())
    }

    override suspend fun updatePricingAndThreshold(
        businessId: String,
        itemId: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        lowStockThreshold: Double
    ): AppResult<Unit> {
        if (costPriceCents < 0 || sellingPriceCents < 0 || lowStockThreshold < 0.0) {
            return AppResult.Error("Values cannot be negative.")
        }
        val existing = catalogDao.findItem(businessId, itemId)
            ?: return AppResult.Error("Item not found in active business.")
        catalogDao.updateItem(
            existing.copy(
                costPriceCents = costPriceCents,
                sellingPriceCents = sellingPriceCents,
                lowStockThreshold = lowStockThreshold,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return AppResult.Success(Unit)
    }

    override suspend fun updateItem(
        businessId: String,
        itemId: String,
        name: String,
        unitLabel: String,
        costPriceCents: Long,
        sellingPriceCents: Long,
        lowStockThreshold: Double
    ): AppResult<Unit> {
        val cleanName = name.trim()
        if (cleanName.length < 2) return AppResult.Error("Item name is required.")
        if (costPriceCents < 0 || sellingPriceCents < 0 || lowStockThreshold < 0.0) {
            return AppResult.Error("Values cannot be negative.")
        }
        val existing = catalogDao.findItem(businessId, itemId)
            ?: return AppResult.Error("Item not found in active business.")
        catalogDao.updateItem(
            existing.copy(
                name = cleanName,
                unitLabel = unitLabel.trim().ifBlank { "unit" },
                costPriceCents = costPriceCents,
                sellingPriceCents = sellingPriceCents,
                lowStockThreshold = lowStockThreshold,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return AppResult.Success(Unit)
    }

    override suspend fun archiveItem(businessId: String, itemId: String): AppResult<Unit> {
        val existing = catalogDao.findItem(businessId, itemId)
            ?: return AppResult.Error("Item not found in active business.")
        catalogDao.updateItem(existing.copy(isActive = false, updatedAtEpochMs = System.currentTimeMillis()))
        return AppResult.Success(Unit)
    }

    override suspend fun adjustStock(
        businessId: String,
        itemId: String,
        type: StockMovementType,
        quantityDelta: Double,
        note: String?
    ): AppResult<CatalogItemRecord> {
        val existing = catalogDao.findItem(businessId, itemId)
            ?: return AppResult.Error("Item not found in active business.")

        val signedDelta = when (type) {
            StockMovementType.RESTOCK -> {
                if (quantityDelta <= 0.0) return AppResult.Error("Restock quantity must be positive.")
                quantityDelta
            }
            StockMovementType.SALE_DEDUCTION, StockMovementType.WASTAGE -> {
                if (quantityDelta <= 0.0) return AppResult.Error("Quantity must be positive.")
                -quantityDelta
            }
            StockMovementType.ADJUSTMENT -> {
                if (quantityDelta == 0.0) return AppResult.Error("Adjustment cannot be zero.")
                quantityDelta
            }
        }

        val newQty = existing.quantityOnHand + signedDelta
        if (newQty < 0.0) {
            return AppResult.Error("Insufficient stock (${existing.quantityOnHand} ${existing.unitLabel} available).")
        }

        val now = System.currentTimeMillis()
        val movement = StockMovementEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            itemId = itemId,
            type = type,
            quantityDelta = signedDelta,
            unitCostCents = existing.costPriceCents,
            note = note?.trim()?.ifBlank { null },
            createdAtEpochMs = now
        )
        catalogDao.applyMovement(
            itemId = itemId,
            businessId = businessId,
            newQuantity = newQty,
            updatedAtEpochMs = now,
            movement = movement
        )
        return AppResult.Success(existing.copy(quantityOnHand = newQty, updatedAtEpochMs = now).toDomain())
    }

    private fun CatalogItemEntity.toDomain() = CatalogItemRecord(
        id = id,
        businessId = businessId,
        name = name,
        sku = sku,
        unitLabel = unitLabel,
        costPriceCents = costPriceCents,
        sellingPriceCents = sellingPriceCents,
        quantityOnHand = quantityOnHand,
        lowStockThreshold = lowStockThreshold,
        isActive = isActive,
        updatedAtEpochMs = updatedAtEpochMs
    )

    private fun StockMovementEntity.toDomain() = StockMovementRecord(
        id = id,
        businessId = businessId,
        itemId = itemId,
        type = type,
        quantityDelta = quantityDelta,
        unitCostCents = unitCostCents,
        note = note,
        createdAtEpochMs = createdAtEpochMs
    )
}