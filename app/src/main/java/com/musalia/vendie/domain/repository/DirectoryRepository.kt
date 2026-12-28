package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.CustomerRecord
import com.musalia.vendie.domain.model.PaymentSplitLeg
import com.musalia.vendie.domain.model.SupplierRecord
import kotlinx.coroutines.flow.Flow

interface DirectoryRepository {
    fun observeCustomers(businessId: String): Flow<List<CustomerRecord>>
    fun observeSuppliers(businessId: String): Flow<List<SupplierRecord>>
    suspend fun addCustomer(businessId: String, name: String, phone: String?, notes: String?): AppResult<CustomerRecord>
    suspend fun addSupplier(businessId: String, name: String, phone: String?, supplyFocus: String?, notes: String?): AppResult<SupplierRecord>
    suspend fun updateCustomer(businessId: String, id: String, name: String, phone: String?, notes: String?): AppResult<Unit>
    suspend fun updateSupplier(businessId: String, id: String, name: String, phone: String?, supplyFocus: String?, notes: String?): AppResult<Unit>
    suspend fun removeCustomer(businessId: String, id: String)
    suspend fun removeSupplier(businessId: String, id: String)
    suspend fun recordSplitPayments(businessId: String, transactionRefId: String, totalAmountCents: Long, legs: List<PaymentSplitLeg>): AppResult<Long>
}