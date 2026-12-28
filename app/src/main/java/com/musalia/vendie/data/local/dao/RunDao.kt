package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musalia.vendie.data.local.entity.CustomerEntity
import com.musalia.vendie.data.local.entity.PaymentEntity
import com.musalia.vendie.data.local.entity.SupplierEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND isActive = 1 ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomers(businessId: String): Flow<List<CustomerEntity>>

    @Query("UPDATE customers SET isActive = 0 WHERE id = :id AND businessId = :businessId")
    suspend fun archiveCustomer(businessId: String, id: String)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplier(supplier: SupplierEntity)

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND isActive = 1 ORDER BY name COLLATE NOCASE ASC")
    fun observeSuppliers(businessId: String): Flow<List<SupplierEntity>>

    @Query("UPDATE suppliers SET isActive = 0 WHERE id = :id AND businessId = :businessId")
    suspend fun archiveSupplier(businessId: String, id: String)

    @Query("UPDATE customers SET name = :name, phone = :phone, notes = :notes WHERE id = :id AND businessId = :businessId")
    suspend fun updateCustomer(businessId: String, id: String, name: String, phone: String?, notes: String?)

    @Query("UPDATE suppliers SET name = :name, phone = :phone, supplyFocus = :supplyFocus, notes = :notes WHERE id = :id AND businessId = :businessId")
    suspend fun updateSupplier(businessId: String, id: String, name: String, phone: String?, supplyFocus: String?, notes: String?)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayments(payments: List<PaymentEntity>)

    @Query("SELECT * FROM payments WHERE businessId = :businessId AND transactionRefId = :refId ORDER BY paidAtEpochMs ASC")
    suspend fun paymentsForRef(businessId: String, refId: String): List<PaymentEntity>
}