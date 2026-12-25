package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("SELECT * FROM users WHERE lower(email) = lower(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("UPDATE users SET passwordHash = :passwordHash, passwordSalt = :passwordSalt WHERE id = :userId")
    suspend fun updatePassword(userId: String, passwordHash: String, passwordSalt: String)
}

@Dao
interface BusinessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(business: BusinessEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMember(member: BusinessMemberEntity)

    @Transaction
    suspend fun createBusinessWithOwner(business: BusinessEntity, ownerMembership: BusinessMemberEntity) {
        insert(business)
        insertMember(ownerMembership)
    }

    @Query(
        """
        SELECT b.* FROM businesses b
        INNER JOIN business_members m ON b.id = m.businessId
        WHERE m.userId = :userId AND m.isActive = 1 AND b.isActive = 1
        ORDER BY b.createdAtEpochMs DESC
        """
    )
    fun observeAccessibleBusinesses(userId: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE id = :businessId LIMIT 1")
    suspend fun findById(businessId: String): BusinessEntity?
}

@Dao
interface BusinessMemberDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(member: BusinessMemberEntity)

    @Query("SELECT * FROM business_members WHERE businessId = :businessId AND userId = :userId AND isActive = 1 LIMIT 1")
    suspend fun findMembership(businessId: String, userId: String): BusinessMemberEntity?

    @Query("SELECT * FROM business_members WHERE businessId = :businessId AND isActive = 1")
    fun observeActiveMembers(businessId: String): Flow<List<BusinessMemberEntity>>
}