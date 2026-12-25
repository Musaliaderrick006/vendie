package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.musalia.vendie.data.local.entity.CatalogItemEntity
import com.musalia.vendie.data.local.entity.StockMovementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query(
        """
        SELECT * FROM catalog_items
        WHERE businessId = :businessId AND isActive = 1
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun observeItems(businessId: String): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM catalog_items WHERE id = :itemId AND businessId = :businessId LIMIT 1")
    suspend fun findItem(businessId: String, itemId: String): CatalogItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItem(item: CatalogItemEntity)

    @Update
    suspend fun updateItem(item: CatalogItemEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMovement(movement: StockMovementEntity)

    @Query(
        """
        SELECT * FROM stock_movements
        WHERE businessId = :businessId
        ORDER BY createdAtEpochMs DESC
        LIMIT :limit
        """
    )
    fun observeRecentMovements(businessId: String, limit: Int = 50): Flow<List<StockMovementEntity>>

    @Transaction
    suspend fun applyMovement(
        itemId: String,
        businessId: String,
        newQuantity: Double,
        updatedAtEpochMs: Long,
        movement: StockMovementEntity
    ) {
        updateQuantity(itemId = itemId, businessId = businessId, newQuantity = newQuantity, updatedAtEpochMs = updatedAtEpochMs)
        insertMovement(movement)
    }

    @Query(
        """
        UPDATE catalog_items
        SET quantityOnHand = :newQuantity, updatedAtEpochMs = :updatedAtEpochMs
        WHERE id = :itemId AND businessId = :businessId
        """
    )
    suspend fun updateQuantity(
        itemId: String,
        businessId: String,
        newQuantity: Double,
        updatedAtEpochMs: Long
    )
}