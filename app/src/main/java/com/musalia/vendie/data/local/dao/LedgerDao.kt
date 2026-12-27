package com.musalia.vendie.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.musalia.vendie.data.local.entity.CreditAccountEntity
import com.musalia.vendie.data.local.entity.LedgerEntryEntity
import com.musalia.vendie.data.local.entity.StockMovementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Query(
        """
        SELECT * FROM ledger_entries
        WHERE businessId = :businessId
        ORDER BY createdAtEpochMs DESC
        LIMIT :limit
        """
    )
    fun observeEntries(businessId: String, limit: Int = 100): Flow<List<LedgerEntryEntity>>

    @Query(
        """
        SELECT * FROM credit_accounts
        WHERE businessId = :businessId
        ORDER BY balanceRemainingCents DESC, customerName COLLATE NOCASE ASC
        """
    )
    fun observeCreditAccounts(businessId: String): Flow<List<CreditAccountEntity>>

    @Query(
        """
        SELECT * FROM credit_accounts
        WHERE businessId = :businessId AND lower(customerName) = lower(:customerName)
        LIMIT 1
        """
    )
    suspend fun findCreditAccountByName(businessId: String, customerName: String): CreditAccountEntity?

    @Query("SELECT * FROM credit_accounts WHERE id = :accountId AND businessId = :businessId LIMIT 1")
    suspend fun findCreditAccountById(businessId: String, accountId: String): CreditAccountEntity?

    @Query("SELECT * FROM ledger_entries WHERE id = :entryId AND businessId = :businessId LIMIT 1")
    suspend fun findEntry(businessId: String, entryId: String): LedgerEntryEntity?

    @Query(
        """
        SELECT * FROM ledger_entries
        WHERE businessId = :businessId AND createdAtEpochMs = :createdAtEpochMs
        ORDER BY id
        """
    )
    suspend fun entriesCreatedAt(businessId: String, createdAtEpochMs: Long): List<LedgerEntryEntity>

    @Query("SELECT COUNT(*) FROM ledger_entries WHERE businessId = :businessId AND note LIKE :prefix || '%'")
    suspend fun countNotesStartingWith(businessId: String, prefix: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEntry(entry: LedgerEntryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCreditAccount(account: CreditAccountEntity)

    @Update
    suspend fun updateCreditAccount(account: CreditAccountEntity)

    @Transaction
    suspend fun recordSaleTransaction(
        entry: LedgerEntryEntity,
        stockUpdate: StockUpdateSpec?,
        creditAccountUpsert: CreditAccountEntity?
    ) {
        insertEntry(entry)
        if (stockUpdate != null) {
            stockUpdate.dao.applyMovement(
                itemId = stockUpdate.itemId,
                businessId = stockUpdate.businessId,
                newQuantity = stockUpdate.newQuantity,
                updatedAtEpochMs = stockUpdate.updatedAtEpochMs,
                movement = stockUpdate.movement
            )
        }
        if (creditAccountUpsert != null) {
            val existing = findCreditAccountByName(creditAccountUpsert.businessId, creditAccountUpsert.customerName)
            if (existing == null) {
                insertCreditAccount(creditAccountUpsert)
            } else {
                updateCreditAccount(
                    existing.copy(
                        phone = creditAccountUpsert.phone ?: existing.phone,
                        totalOwedCents = existing.totalOwedCents + creditAccountUpsert.balanceRemainingCents,
                        balanceRemainingCents = existing.balanceRemainingCents + creditAccountUpsert.balanceRemainingCents,
                        status = com.musalia.vendie.domain.model.CreditStatus.OPEN,
                        updatedAtEpochMs = creditAccountUpsert.updatedAtEpochMs
                    )
                )
            }
        }
    }

    @Transaction
    suspend fun recordSplitSaleTransaction(
        entries: List<LedgerEntryEntity>,
        stockUpdate: StockUpdateSpec?,
        creditAccountUpsert: CreditAccountEntity?
    ) {
        recordSaleTransaction(entries.first(), stockUpdate, creditAccountUpsert)
        entries.drop(1).forEach { insertEntry(it) }
    }

    /** Returns false if this was already cancelled. */
    @Transaction
    suspend fun recordReversalTransaction(
        businessId: String,
        notePrefix: String,
        reversals: List<LedgerEntryEntity>,
        stockUpdate: StockUpdateSpec?,
        updatedAccount: CreditAccountEntity?
    ): Boolean {
        if (countNotesStartingWith(businessId, notePrefix) > 0) return false
        reversals.forEach { insertEntry(it) }
        if (stockUpdate != null) {
            stockUpdate.dao.applyMovement(
                itemId = stockUpdate.itemId,
                businessId = stockUpdate.businessId,
                newQuantity = stockUpdate.newQuantity,
                updatedAtEpochMs = stockUpdate.updatedAtEpochMs,
                movement = stockUpdate.movement
            )
        }
        if (updatedAccount != null) updateCreditAccount(updatedAccount)
        return true
    }

    @Transaction
    suspend fun recordCreditPaymentTransaction(
        entry: LedgerEntryEntity,
        updatedAccount: CreditAccountEntity
    ) {
        insertEntry(entry)
        updateCreditAccount(updatedAccount)
    }

    data class StockUpdateSpec(
        val dao: CatalogDao,
        val businessId: String,
        val itemId: String,
        val newQuantity: Double,
        val updatedAtEpochMs: Long,
        val movement: StockMovementEntity
    )
}