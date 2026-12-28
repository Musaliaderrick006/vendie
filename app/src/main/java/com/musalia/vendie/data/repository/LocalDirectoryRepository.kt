package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.data.local.dao.RunDao
import com.musalia.vendie.data.local.entity.CustomerEntity
import com.musalia.vendie.data.local.entity.PaymentEntity
import com.musalia.vendie.data.local.entity.SupplierEntity
import com.musalia.vendie.domain.model.CustomerRecord
import com.musalia.vendie.domain.model.PaymentSplitLeg
import com.musalia.vendie.domain.model.SplitPaymentValidator
import com.musalia.vendie.domain.model.SupplierRecord
import com.musalia.vendie.domain.repository.DirectoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalDirectoryRepository(
    private val runDao: RunDao
) : DirectoryRepository {

    override fun observeCustomers(businessId: String): Flow<List<CustomerRecord>> =
        runDao.observeCustomers(businessId).map { list -> list.map { it.toDomain() } }

    override fun observeSuppliers(businessId: String): Flow<List<SupplierRecord>> =
        runDao.observeSuppliers(businessId).map { list -> list.map { it.toDomain() } }

    override suspend fun addCustomer(businessId: String, name: String, phone: String?, notes: String?): AppResult<CustomerRecord> {
        val clean = name.trim()
        if (clean.isEmpty()) return AppResult.Error("Customer name is required.")
        val now = System.currentTimeMillis()
        val entity = CustomerEntity(IdGenerator.newId(), businessId, clean, phone?.trim()?.ifBlank { null }, notes?.trim()?.ifBlank { null }, true, now)
        runDao.insertCustomer(entity)
        return AppResult.Success(entity.toDomain())
    }

    override suspend fun addSupplier(businessId: String, name: String, phone: String?, supplyFocus: String?, notes: String?): AppResult<SupplierRecord> {
        val clean = name.trim()
        if (clean.isEmpty()) return AppResult.Error("Supplier name is required.")
        val now = System.currentTimeMillis()
        val entity = SupplierEntity(IdGenerator.newId(), businessId, clean, phone?.trim()?.ifBlank { null }, supplyFocus?.trim()?.ifBlank { null }, notes?.trim()?.ifBlank { null }, true, now)
        runDao.insertSupplier(entity)
        return AppResult.Success(entity.toDomain())
    }

    override suspend fun updateCustomer(businessId: String, id: String, name: String, phone: String?, notes: String?): AppResult<Unit> {
        val clean = name.trim()
        if (clean.isEmpty()) return AppResult.Error("Customer name is required.")
        runDao.updateCustomer(businessId, id, clean, phone?.trim()?.ifBlank { null }, notes?.trim()?.ifBlank { null })
        return AppResult.Success(Unit)
    }

    override suspend fun updateSupplier(businessId: String, id: String, name: String, phone: String?, supplyFocus: String?, notes: String?): AppResult<Unit> {
        val clean = name.trim()
        if (clean.isEmpty()) return AppResult.Error("Supplier name is required.")
        runDao.updateSupplier(businessId, id, clean, phone?.trim()?.ifBlank { null }, supplyFocus?.trim()?.ifBlank { null }, notes?.trim()?.ifBlank { null })
        return AppResult.Success(Unit)
    }

    override suspend fun removeCustomer(businessId: String, id: String) = runDao.archiveCustomer(businessId, id)

    override suspend fun removeSupplier(businessId: String, id: String) = runDao.archiveSupplier(businessId, id)

    override suspend fun recordSplitPayments(
        businessId: String,
        transactionRefId: String,
        totalAmountCents: Long,
        legs: List<PaymentSplitLeg>
    ): AppResult<Long> {
        val check = SplitPaymentValidator.reconcile(totalAmountCents, legs)
        if (check.isFailure) return AppResult.Error(check.exceptionOrNull()?.message ?: "Invalid split payment.")
        val now = System.currentTimeMillis()
        runDao.insertPayments(
            legs.map { leg ->
                PaymentEntity(
                    id = IdGenerator.newId(),
                    businessId = businessId,
                    transactionRefId = transactionRefId,
                    amountCents = leg.amountCents,
                    method = leg.method,
                    reference = leg.reference?.trim()?.ifBlank { null },
                    paidAtEpochMs = now
                )
            }
        )
        return AppResult.Success(check.getOrThrow())
    }

    private fun CustomerEntity.toDomain() = CustomerRecord(id, businessId, name, phone, notes, isActive, createdAtEpochMs)
    private fun SupplierEntity.toDomain() = SupplierRecord(id, businessId, name, phone, supplyFocus, notes, isActive, createdAtEpochMs)
}