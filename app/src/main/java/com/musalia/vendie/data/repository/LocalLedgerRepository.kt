package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.data.local.dao.CatalogDao
import com.musalia.vendie.data.local.dao.LedgerDao
import com.musalia.vendie.data.local.entity.CreditAccountEntity
import com.musalia.vendie.data.local.entity.LedgerEntryEntity
import com.musalia.vendie.data.local.entity.StockMovementEntity
import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.CreditStatus
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.LedgerReversal
import com.musalia.vendie.domain.model.MoneyText
import com.musalia.vendie.domain.model.PaymentLeg
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.SERVICE_UNIT
import com.musalia.vendie.domain.model.StockMovementType
import com.musalia.vendie.domain.repository.LedgerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalLedgerRepository(
    private val ledgerDao: LedgerDao,
    private val catalogDao: CatalogDao
) : LedgerRepository {

    override fun observeEntries(businessId: String, limit: Int): Flow<List<LedgerEntryRecord>> =
        ledgerDao.observeEntries(businessId, limit).map { list -> list.map { it.toDomain() } }

    override fun observeCreditAccounts(businessId: String): Flow<List<CreditAccountRecord>> =
        ledgerDao.observeCreditAccounts(businessId).map { list -> list.map { it.toDomain() } }

    override suspend fun recordSale(
        businessId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        catalogItemId: String?,
        quantity: Double?,
        customerName: String?,
        customerPhone: String?,
        note: String?
    ): AppResult<LedgerEntryRecord> {
        if (amountCents <= 0L) return AppResult.Error("Sale amount must be greater than zero.")
        val cleanCustomer = customerName?.trim()?.ifBlank { null }
        if (paymentMethod == PaymentMethod.CREDIT && cleanCustomer == null) {
            return AppResult.Error("Customer name is required for credit sales.")
        }

        val now = System.currentTimeMillis()
        var stockSpec: LedgerDao.StockUpdateSpec? = null
        var resolvedQty: Double? = null

        if (catalogItemId != null) {
            val qty = quantity ?: 1.0
            if (qty <= 0.0) return AppResult.Error("Quantity must be positive.")
            val item = catalogDao.findItem(businessId, catalogItemId)
                ?: return AppResult.Error("Selected item not found in active business.")
            val newQty = item.quantityOnHand - qty
            if (newQty < 0.0) {
                return AppResult.Error("Insufficient stock for ${item.name} (${item.quantityOnHand} ${item.unitLabel} left).")
            }
            resolvedQty = qty
            stockSpec = LedgerDao.StockUpdateSpec(
                dao = catalogDao,
                businessId = businessId,
                itemId = item.id,
                newQuantity = newQty,
                updatedAtEpochMs = now,
                movement = StockMovementEntity(
                    id = IdGenerator.newId(),
                    businessId = businessId,
                    itemId = item.id,
                    type = StockMovementType.SALE_DEDUCTION,
                    quantityDelta = -qty,
                    unitCostCents = item.costPriceCents,
                    note = note?.trim()?.ifBlank { "Sale ledger deduction" },
                    createdAtEpochMs = now
                )
            )
        }

        val creditAccount = if (paymentMethod == PaymentMethod.CREDIT && cleanCustomer != null) {
            CreditAccountEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                customerName = cleanCustomer,
                phone = customerPhone?.trim()?.ifBlank { null },
                totalOwedCents = amountCents,
                balanceRemainingCents = amountCents,
                status = CreditStatus.OPEN,
                updatedAtEpochMs = now
            )
        } else null

        val entry = LedgerEntryEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            type = LedgerEntryType.SALE,
            paymentMethod = paymentMethod,
            amountCents = amountCents,
            catalogItemId = catalogItemId,
            quantity = resolvedQty,
            customerName = cleanCustomer,
            note = note?.trim()?.ifBlank { null },
            createdAtEpochMs = now
        )

        ledgerDao.recordSaleTransaction(entry, stockSpec, creditAccount)
        return AppResult.Success(entry.toDomain())
    }

    override suspend fun recordSplitSale(
        businessId: String,
        totalCents: Long,
        legs: List<PaymentLeg>,
        catalogItemId: String?,
        quantity: Double?,
        customerName: String?,
        customerPhone: String?,
        note: String?
    ): AppResult<Unit> {
        if (legs.isEmpty() || legs.sumOf { it.amountCents } != totalCents) {
            return AppResult.Error("Payments do not add up to the sale total.")
        }
        val cleanCustomer = customerName?.trim()?.ifBlank { null }
        val unpaid = legs.filter { it.method == PaymentMethod.CREDIT }.sumOf { it.amountCents }
        if (unpaid > 0L && cleanCustomer == null) {
            return AppResult.Error("Enter the customer name for the unpaid balance.")
        }

        val now = System.currentTimeMillis()
        var stockSpec: LedgerDao.StockUpdateSpec? = null
        var soldQuantity: Double? = null

        if (catalogItemId != null) {
            val qty = quantity ?: return AppResult.Error("Enter a valid quantity.")
            if (!(qty > 0.0)) return AppResult.Error("Quantity must be positive.")
            val item = catalogDao.findItem(businessId, catalogItemId)
                ?: return AppResult.Error("Selected item not found in active business.")
            soldQuantity = qty
            val isService = item.unitLabel.equals(SERVICE_UNIT, ignoreCase = true)
            val newQty = item.quantityOnHand - qty
            if (!isService && newQty < 0.0) {
                return AppResult.Error("Insufficient stock for ${item.name} (${item.quantityOnHand} ${item.unitLabel} left).")
            }
            if (!isService) stockSpec = LedgerDao.StockUpdateSpec(
                dao = catalogDao,
                businessId = businessId,
                itemId = item.id,
                newQuantity = newQty,
                updatedAtEpochMs = now,
                movement = StockMovementEntity(
                    id = IdGenerator.newId(),
                    businessId = businessId,
                    itemId = item.id,
                    type = StockMovementType.SALE_DEDUCTION,
                    quantityDelta = -qty,
                    unitCostCents = item.costPriceCents,
                    note = "Sale ledger deduction",
                    createdAtEpochMs = now
                )
            )
        }

        val entries = legs.mapIndexed { index, leg ->
            LedgerEntryEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                type = LedgerEntryType.SALE,
                paymentMethod = leg.method,
                amountCents = leg.amountCents,
                catalogItemId = catalogItemId,
                quantity = if (index == 0) soldQuantity else null,
                customerName = cleanCustomer,
                note = listOfNotNull(
                    note?.trim()?.ifBlank { null },
                    leg.reference?.let { "Ref $it" },
                    if (legs.size > 1) "Part of ${MoneyText.plain(totalCents)} sale" else null
                ).joinToString(" • ").ifBlank { null },
                createdAtEpochMs = now
            )
        }

        val creditAccount = if (unpaid > 0L && cleanCustomer != null) {
            CreditAccountEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                customerName = cleanCustomer,
                phone = customerPhone?.trim()?.ifBlank { null },
                totalOwedCents = unpaid,
                balanceRemainingCents = unpaid,
                status = CreditStatus.OPEN,
                updatedAtEpochMs = now
            )
        } else null

        ledgerDao.recordSplitSaleTransaction(entries, stockSpec, creditAccount)
        return AppResult.Success(Unit)
    }

    override suspend fun reverseEntry(businessId: String, entryId: String, reason: String): AppResult<Unit> {
        val cleanReason = reason.trim()
        if (cleanReason.isEmpty()) return AppResult.Error("Enter a reason.")
        val target = ledgerDao.findEntry(businessId, entryId) ?: return AppResult.Error("Record not found.")
        if (target.amountCents <= 0L || target.type == LedgerEntryType.CREDIT_PAYMENT) {
            return AppResult.Error("This record cannot be cancelled.")
        }
        val group = ledgerDao.entriesCreatedAt(businessId, target.createdAtEpochMs)
            .filter { it.type == target.type && it.amountCents > 0L }
        val prefix = LedgerReversal.notePrefix(group.first().id)
        val now = System.currentTimeMillis()

        var account: CreditAccountEntity? = null
        val debt = group.filter { it.type == LedgerEntryType.SALE && it.paymentMethod == PaymentMethod.CREDIT }
        if (debt.isNotEmpty()) {
            val amount = debt.sumOf { it.amountCents }
            val name = debt.first().customerName ?: return AppResult.Error("Customer not found.")
            val found = ledgerDao.findCreditAccountByName(businessId, name)
                ?: return AppResult.Error("Customer debt account not found.")
            if (found.balanceRemainingCents < amount) {
                return AppResult.Error("$name has already paid part of this debt, so it cannot be cancelled yet.")
            }
            val remaining = found.balanceRemainingCents - amount
            val total = found.totalOwedCents - amount
            account = found.copy(
                totalOwedCents = total,
                balanceRemainingCents = remaining,
                status = when {
                    remaining == 0L -> CreditStatus.SETTLED
                    remaining < total -> CreditStatus.PARTIAL
                    else -> CreditStatus.OPEN
                },
                updatedAtEpochMs = now
            )
        }

        var stockSpec: LedgerDao.StockUpdateSpec? = null
        val sold = group.firstOrNull { it.catalogItemId != null && it.quantity != null }
        if (sold != null) {
            val item = catalogDao.findItem(businessId, sold.catalogItemId!!)
            val qty = sold.quantity!!
            if (item != null && !item.unitLabel.equals(SERVICE_UNIT, ignoreCase = true)) {
                stockSpec = LedgerDao.StockUpdateSpec(
                    dao = catalogDao,
                    businessId = businessId,
                    itemId = item.id,
                    newQuantity = item.quantityOnHand + qty,
                    updatedAtEpochMs = now,
                    movement = StockMovementEntity(
                        id = IdGenerator.newId(),
                        businessId = businessId,
                        itemId = item.id,
                        type = StockMovementType.ADJUSTMENT,
                        quantityDelta = qty,
                        unitCostCents = item.costPriceCents,
                        note = "Sale cancelled",
                        createdAtEpochMs = now
                    )
                )
            }
        }

        val reversals = group.map {
            it.copy(
                id = IdGenerator.newId(),
                amountCents = -it.amountCents,
                quantity = it.quantity?.let { q -> -q },
                note = "$prefix • $cleanReason",
                createdAtEpochMs = now
            )
        }
        val saved = ledgerDao.recordReversalTransaction(businessId, prefix, reversals, stockSpec, account)
        return if (saved) AppResult.Success(Unit) else AppResult.Error("This was already cancelled.")
    }

    override suspend fun recordExpense(
        businessId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        note: String?
    ): AppResult<LedgerEntryRecord> {
        if (amountCents <= 0L) return AppResult.Error("Expense amount must be greater than zero.")
        val effectiveMethod = if (paymentMethod == PaymentMethod.CREDIT) PaymentMethod.CASH else paymentMethod
        val entry = LedgerEntryEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            type = LedgerEntryType.EXPENSE,
            paymentMethod = effectiveMethod,
            amountCents = amountCents,
            note = note?.trim()?.ifBlank { null },
            createdAtEpochMs = System.currentTimeMillis()
        )
        ledgerDao.insertEntry(entry)
        return AppResult.Success(entry.toDomain())
    }

    override suspend fun recordCreditPayment(
        businessId: String,
        accountId: String,
        amountCents: Long,
        paymentMethod: PaymentMethod,
        note: String?
    ): AppResult<CreditAccountRecord> {
        if (amountCents <= 0L) return AppResult.Error("Payment amount must be greater than zero.")
        val account = ledgerDao.findCreditAccountById(businessId, accountId)
            ?: return AppResult.Error("Credit account not found.")
        if (account.balanceRemainingCents <= 0L) {
            return AppResult.Error("This credit account is already settled.")
        }

        if (amountCents > account.balanceRemainingCents) {
            return AppResult.Error("Payment is more than the balance owed.")
        }
        val applied = amountCents
        val remaining = account.balanceRemainingCents - applied
        val now = System.currentTimeMillis()
        val updated = account.copy(
            balanceRemainingCents = remaining,
            status = if (remaining == 0L) CreditStatus.SETTLED else CreditStatus.PARTIAL,
            updatedAtEpochMs = now
        )
        val entry = LedgerEntryEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            type = LedgerEntryType.CREDIT_PAYMENT,
            paymentMethod = if (paymentMethod == PaymentMethod.CREDIT) PaymentMethod.CASH else paymentMethod,
            amountCents = applied,
            customerName = account.customerName,
            note = note?.trim()?.ifBlank { "Credit repayment" },
            createdAtEpochMs = now
        )
        ledgerDao.recordCreditPaymentTransaction(entry, updated)
        return AppResult.Success(updated.toDomain())
    }

    private fun LedgerEntryEntity.toDomain() = LedgerEntryRecord(
        id = id,
        businessId = businessId,
        type = type,
        paymentMethod = paymentMethod,
        amountCents = amountCents,
        catalogItemId = catalogItemId,
        quantity = quantity,
        customerName = customerName,
        note = note,
        createdAtEpochMs = createdAtEpochMs
    )

    private fun CreditAccountEntity.toDomain() = CreditAccountRecord(
        id = id,
        businessId = businessId,
        customerName = customerName,
        phone = phone,
        totalOwedCents = totalOwedCents,
        balanceRemainingCents = balanceRemainingCents,
        status = status,
        updatedAtEpochMs = updatedAtEpochMs
    )
}