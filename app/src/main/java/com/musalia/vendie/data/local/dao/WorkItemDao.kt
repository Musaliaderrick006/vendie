package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musalia.vendie.data.local.entity.WorkItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkItemDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: WorkItemEntity)

    @Query("SELECT * FROM work_items WHERE businessId = :businessId ORDER BY createdAtEpochMs DESC")
    fun observeByBusiness(businessId: String): Flow<List<WorkItemEntity>>

    @Query("UPDATE work_items SET status = :status WHERE id = :id AND businessId = :businessId")
    suspend fun updateStatus(businessId: String, id: String, status: String)
}