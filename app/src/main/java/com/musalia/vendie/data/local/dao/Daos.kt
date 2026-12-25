package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musalia.vendie.data.local.entity.BusinessEntity
import com.musalia.vendie.data.local.entity.BusinessMemberEntity
import com.musalia.vendie.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>
}

@Dao
interface BusinessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(business: BusinessEntity)

    @Query("SELECT * FROM businesses WHERE ownerId = :ownerId ORDER BY createdAtEpochMs DESC")
    fun observeByOwner(ownerId: String): Flow<List<BusinessEntity>>
}

@Dao
interface BusinessMemberDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(member: BusinessMemberEntity)

    @Query("SELECT * FROM business_members WHERE businessId = :businessId AND isActive = 1")
    fun observeActiveMembers(businessId: String): Flow<List<BusinessMemberEntity>>
}