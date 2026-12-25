package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musalia.vendie.data.local.entity.WorkItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkItemDao {
    @Query("SELECT * FROM work_items WHERE businessId = :businessId ORDER BY createdAtEpochMs DESC")
    fun observeByBusiness(businessId: String): Flow<List<WorkItemEntity>>

    @Query("SELECT * FROM work_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WorkItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WorkItemEntity)

    @Query("UPDATE work_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}