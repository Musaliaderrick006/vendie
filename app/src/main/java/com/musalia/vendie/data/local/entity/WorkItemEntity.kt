package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "work_items",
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
        Index(value = ["businessId", "status"]),
        Index(value = ["businessId", "createdAtEpochMs"])
    ]
)
data class WorkItemEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val kind: String,
    val title: String,
    val customerName: String?,
    val status: String,
    val estimatedAmountCents: Long?,
    val scheduledAtEpochMs: Long?,
    val createdAtEpochMs: Long
)