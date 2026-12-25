package com.musalia.vendie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.musalia.vendie.domain.model.CreditStatus
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod

@Entity(
    tableName = "ledger_entries",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CatalogItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["catalogItemId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("businessId"),
        Index("catalogItemId"),
        Index(value = ["businessId", "createdAtEpochMs"])
    ]
)
data class LedgerEntryEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val type: LedgerEntryType,
    val paymentMethod: PaymentMethod,
    val amountCents: Long,
    val catalogItemId: String? = null,
    val quantity: Double? = null,
    val customerName: String? = null,
    val note: String? = null,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "credit_accounts",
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
        Index(value = ["businessId", "customerName"])
    ]
)
data class CreditAccountEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val customerName: String,
    val phone: String? = null,
    val totalOwedCents: Long,
    val balanceRemainingCents: Long,
    val status: CreditStatus,
    val updatedAtEpochMs: Long
)