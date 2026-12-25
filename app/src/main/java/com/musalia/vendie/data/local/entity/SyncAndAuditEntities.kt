package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sync_operations",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("businessId"),
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["businessId", "status"])
    ]
)
data class SyncOperationEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val operationType: String,
    val recordId: String,
    val idempotencyKey: String,
    val status: String,
    val retryCount: Int,
    val lastError: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "audit_events",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index(value = ["businessId", "createdAtEpochMs"])]
)
data class AuditEventEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val userId: String?,
    val action: String,
    val recordRef: String?,
    val details: String?,
    val createdAtEpochMs: Long
)