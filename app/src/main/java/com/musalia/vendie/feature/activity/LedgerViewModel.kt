package com.musalia.vendie.feature.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.CreditAccountRecord
import com.musalia.vendie.domain.model.LedgerEntryRecord
import com.musalia.vendie.domain.model.AdjustmentKind
import com.musalia.vendie.domain.model.LedgerAdjustmentPolicy
import com.musalia.vendie.domain.model.LedgerEntryType
import com.musalia.vendie.domain.model.PaymentMethod
import com.musalia.vendie.domain.model.SaleCheckout
import com.musalia.vendie.domain.model.SaleForm
import com.musalia.vendie.domain.repository.LedgerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

data class LedgerUiState(
    val businessId: String? = null,
    val entries: List<LedgerEntryRecord> = emptyList(),
    val creditAccounts: List<CreditAccountRecord> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class LedgerViewModel(
    private val ledgerRepository: LedgerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LedgerUiState())
    val uiState: StateFlow<LedgerUiState> = _uiState.asStateFlow()

    private var entriesJob: Job? = null
    private var creditJob: Job? = null

    fun bindBusiness(businessId: String?) {
        if (_uiState.value.businessId == businessId) return
        entriesJob?.cancel()
        creditJob?.cancel()

        if (businessId == null) {
            _uiState.value = LedgerUiState()
            return
        }

        _uiState.value = LedgerUiState(businessId = businessId)
        entriesJob = viewModelScope.launch {
            ledgerRepository.observeEntries(businessId, Int.MAX_VALUE).collect { entries ->
                _uiState.value = _uiState.value.copy(entries = entries)
            }
        }
        creditJob = viewModelScope.launch {
            ledgerRepository.observeCreditAccounts(businessId).collect { accounts ->
                _uiState.value = _uiState.value.copy(creditAccounts = accounts)
            }
        }
    }

    fun recordSale(
        amountMajor: String,
        paymentMethod: PaymentMethod,
        catalogItemId: String?,
        quantityText: String,
        customerName: String?,
        customerPhone: String?,
        note: String?,
        onSuccess: () -> Unit = {}
    ) {
        val businessId = _uiState.value.businessId ?: return
        val amountCents = parseMajorToCents(amountMajor) ?: return setError("Enter a valid sale amount.")
        val qty = if (catalogItemId != null) {
            quantityText.trim().toDoubleOrNull() ?: return setError("Enter a valid quantity.")
        } else null

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (
                val res = ledgerRepository.recordSale(
                    businessId = businessId,
                    amountCents = amountCents,
                    paymentMethod = paymentMethod,
                    catalogItemId = catalogItemId,
                    quantity = qty,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    note = note
                )
            ) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, statusMessage = "Recorded sale")
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    fun recordCheckout(form: SaleForm, onSuccess: () -> Unit = {}) {
        val businessId = _uiState.value.businessId ?: return
        if (_uiState.value.isSaving) return
        val total = parseMajorToCents(form.total) ?: return setError("Enter a valid sale amount.")
        fun paid(text: String): Long? = if (text.isBlank()) 0L else parseMajorToCents(text)
        val cash = paid(form.cash) ?: return setError("Enter a valid cash amount.")
        val mpesa = paid(form.mpesa) ?: return setError("Enter a valid M-Pesa amount.")
        val bank = paid(form.bank) ?: return setError("Enter a valid bank amount.")
        val legs = SaleCheckout.legs(total, cash, mpesa, bank)
            .getOrElse { return setError(it.message ?: "Invalid payment.") }
            .map { leg ->
                if (leg.method == PaymentMethod.MOBILE_MONEY) {
                    leg.copy(reference = form.mpesaReference.trim().ifBlank { null })
                } else leg
            }
        val qty = if (form.catalogItemId != null) {
            form.quantity.trim().toDoubleOrNull() ?: return setError("Enter a valid quantity.")
        } else null

        _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
        viewModelScope.launch {
            val result = ledgerRepository.recordSplitSale(
                businessId, total, legs, form.catalogItemId, qty,
                form.customerName, form.customerPhone, form.note
            )
            when (result) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, statusMessage = "Recorded sale")
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = result.message)
            }
        }
    }

    fun recordExpense(
        amountMajor: String,
        paymentMethod: PaymentMethod,
        note: String?,
        onSuccess: () -> Unit = {}
    ) {
        val businessId = _uiState.value.businessId ?: return
        val amountCents = parseMajorToCents(amountMajor) ?: return setError("Enter a valid expense amount.")

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (val res = ledgerRepository.recordExpense(businessId, amountCents, paymentMethod, note)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, statusMessage = "Recorded expense")
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    fun recordCreditPayment(
        accountId: String,
        amountMajor: String,
        paymentMethod: PaymentMethod,
        note: String?,
        onSuccess: () -> Unit = {}
    ) {
        val businessId = _uiState.value.businessId ?: return
        val amountCents = parseMajorToCents(amountMajor) ?: return setError("Enter a valid payment amount.")

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (val res = ledgerRepository.recordCreditPayment(businessId, accountId, amountCents, paymentMethod, note)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        statusMessage = "Updated ${res.data.customerName} (${res.data.status.name})"
                    )
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, statusMessage = null)
    }

    private fun setError(msg: String) {
        _uiState.value = _uiState.value.copy(errorMessage = msg)
    }

    private fun parseMajorToCents(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val bd = cleaned.toBigDecimalOrNull() ?: return null
        if (bd < BigDecimal.ZERO) return null
        return bd.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    }

    fun recordAdjustment(
        entry: LedgerEntryRecord,
        kind: AdjustmentKind,
        reason: String,
        correctedAmountMajor: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        val businessId = _uiState.value.businessId ?: return
        val correctedCents = if (kind == AdjustmentKind.CORRECTION) {
            parseMajorToCents(correctedAmountMajor.orEmpty())
                ?: return setError("Enter a valid corrected amount.")
        } else null

        val specResult = LedgerAdjustmentPolicy.buildAdjustment(
            originalEntryId = entry.id,
            originalAmountCents = entry.amountCents,
            kind = kind,
            reason = reason,
            correctedAmountCents = correctedCents
        )
        val spec = specResult.getOrElse { return setError(it.message ?: "Invalid adjustment.") }
        val absCents = kotlin.math.abs(spec.deltaAmountCents)
        if (absCents == 0L) {
            _uiState.value = _uiState.value.copy(statusMessage = "No balance delta needed.")
            onSuccess()
            return
        }

        val label = "${LedgerAdjustmentPolicy.adjustmentLabel(kind, entry.id)} — ${spec.reason}"
        val amountFormatted = java.math.BigDecimal(absCents).movePointLeft(2).toPlainString()
        val isPositiveDelta = spec.deltaAmountCents > 0L

        val offsetAsSale = when (entry.type) {
            LedgerEntryType.EXPENSE -> isPositiveDelta
            else -> !isPositiveDelta
        }

        if (offsetAsSale) {
            recordSale(
                amountMajor = amountFormatted,
                paymentMethod = entry.paymentMethod,
                catalogItemId = null,
                quantityText = "",
                customerName = null,
                customerPhone = null,
                note = label,
                onSuccess = onSuccess
            )
        } else {
            recordExpense(
                amountMajor = amountFormatted,
                paymentMethod = entry.paymentMethod,
                note = label,
                onSuccess = onSuccess
            )
        }
    }
}