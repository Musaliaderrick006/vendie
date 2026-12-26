package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "business_profiles",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId")]
)
data class BusinessProfileEntity(
    @PrimaryKey val businessId: String,
    val tagline: String? = null,
    val locationLabel: String? = null,
    val shareLocation: Boolean = false,
    val shareOperatingHistory: Boolean = false,
    val sharePerformanceIndicators: Boolean = false,
    val shareContactDetails: Boolean = false,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index("ledgerEntryId")]
)
data class TransactionItemEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val ledgerEntryId: String,
    val catalogItemId: String? = null,
    val label: String,
    val quantity: Double,
    val unitPriceCents: Long,
    val unitCostCents: Long = 0L,
    val lineTotalCents: Long
)

@Entity(
    tableName = "business_activities",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index("occurredAtEpochMs")]
)
data class BusinessActivityEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val actorUserId: String? = null,
    val category: String,
    val title: String,
    val referenceId: String? = null,
    val occurredAtEpochMs: Long
)

@Entity(
    tableName = "insights",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index("periodKey")]
)
data class InsightEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val periodKey: String,
    val kind: String,
    val headline: String,
    val summary: String,
    val confidenceLabel: String,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "opportunities",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index("status")]
)
data class OpportunityEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val kind: String,
    val title: String,
    val providerName: String? = null,
    val status: String,
    val expiresAtEpochMs: Long? = null,
    val createdAtEpochMs: Long
)