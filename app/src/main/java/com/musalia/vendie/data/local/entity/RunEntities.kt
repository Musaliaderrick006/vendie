package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.musalia.vendie.domain.model.PaymentMethod

@Entity(
    tableName = "customers",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index(value = ["businessId", "name"])]
)
data class CustomerEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val phone: String?,
    val notes: String?,
    val isActive: Boolean,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "suppliers",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index(value = ["businessId", "name"])]
)
data class SupplierEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val phone: String?,
    val supplyFocus: String?,
    val notes: String?,
    val isActive: Boolean,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId"), Index("transactionRefId")]
)
data class PaymentEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val transactionRefId: String,
    val amountCents: Long,
    val method: PaymentMethod,
    val reference: String?,
    val paidAtEpochMs: Long
)