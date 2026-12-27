package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.PaymentLeg
import com.musalia.vendie.domain.model.PaymentMethod
import kotlinx.coroutines.flow.Flow

interface LedgerRepository {
    fun observeEntries(businessId: String, limit: Int = 100): Flow<List<LedgerEntryRecord>>
    fun observeCreditAccounts(businessId: String): Flow<List<CreditAccountRecord>>
    suspend fun recordSale(
        businessId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        catalogItemId: String?,
        quantity: Double?,
        customerName: String?,
        customerPhone: String?,
        note: String?
    ): AppResult<LedgerEntryRecord>
    suspend fun recordSplitSale(
        businessId: String,
        totalCents: Long,
        legs: List<PaymentLeg>,
        catalogItemId: String?,
        quantity: Double?,
        customerName: String?,
        customerPhone: String?,
        note: String?
    ): AppResult<Unit>
    suspend fun reverseEntry(businessId: String, entryId: String, reason: String): AppResult<Unit>
    suspend fun recordExpense(
        businessId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        note: String?
    ): AppResult<LedgerEntryRecord>
    suspend fun recordCreditPayment(
        businessId: String,
        accountId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        note: String?
    ): AppResult<CreditAccountRecord>
}