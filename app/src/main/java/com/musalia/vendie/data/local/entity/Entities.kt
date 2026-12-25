package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.musalia.vendie.domain.model.BusinessRole

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val passwordHash: String,
    val passwordSalt: String,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "businesses",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ownerId")]
)
data class BusinessEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val category: String,
    val description: String? = null,
    val country: String,
    val currencyCode: String,
    val locationLabel: String? = null,
    val isActive: Boolean = true,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "business_members",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("businessId"),
        Index("userId"),
        Index(value = ["businessId", "userId"], unique = true)
    ]
)
data class BusinessMemberEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val userId: String,
    val role: BusinessRole,
    val isActive: Boolean = true
)