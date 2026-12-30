package com.musalia.vendie.feature.business

import com.musalia.vendie.domain.model.StockPurchase
import com.musalia.vendie.core.common.tr
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.CatalogItemRecord
import com.musalia.vendie.domain.model.StockMovementRecord
import com.musalia.vendie.domain.model.StockMovementType
import com.musalia.vendie.domain.repository.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CatalogUiState(
    val businessId: String? = null,
    val items: List<CatalogItemRecord> = emptyList(),
    val movements: List<StockMovementRecord> = emptyList(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class CatalogViewModel(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private var itemsJob: Job? = null
    private var movementsJob: Job? = null

    fun bindBusiness(businessId: String?) {
        if (_uiState.value.businessId == businessId) return
        itemsJob?.cancel()
        movementsJob?.cancel()

        if (businessId == null) {
            _uiState.value = CatalogUiState()
            return
        }

        _uiState.value = CatalogUiState(businessId = businessId)
        itemsJob = viewModelScope.launch {
            catalogRepository.observeItems(businessId).collect { items ->
                _uiState.value = _uiState.value.copy(items = items)
            }
        }
        movementsJob = viewModelScope.launch {
            catalogRepository.observeRecentMovements(businessId).collect { movements ->
                _uiState.value = _uiState.value.copy(movements = movements)
            }
        }
    }

    fun createItem(
        name: String,
        sku: String?,
        unitLabel: String,
        costMajor: String,
        sellingMajor: String,
        openingQtyText: String,
        lowStockText: String,
        onSuccess: () -> Unit = {}
    ) {
        val businessId = _uiState.value.businessId ?: return
        val costCents = parseMajorToCents(costMajor)
            ?: return setError("Enter a valid cost price.")
        val sellingCents = parseMajorToCents(sellingMajor)
            ?: return setError("Enter a valid selling price.")
        val openingQty = openingQtyText.trim().ifEmpty { "0" }.toDoubleOrNull()
            ?: return setError("Enter a valid opening quantity.")
        val lowStock = lowStockText.trim().ifEmpty { "5" }.toDoubleOrNull()
            ?: return setError("Enter a valid low-stock threshold.")

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (
                val res = catalogRepository.createItem(
                    businessId = businessId,
                    name = name,
                    sku = sku,
                    unitLabel = unitLabel,
                    costPriceCents = costCents,
                    sellingPriceCents = sellingCents,
                    openingQuantity = openingQty,
                    lowStockThreshold = lowStock
                )
            ) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        statusMessage = tr("Added {0}", res.data.name)
                    )
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    fun updateItem(
        itemId: String,
        name: String,
        unitLabel: String,
        costMajor: String,
        sellingMajor: String,
        lowStockText: String,
        onSuccess: () -> Unit
    ) {
        val businessId = _uiState.value.businessId ?: return
        val costCents = parseMajorToCents(costMajor) ?: return setError("Enter a valid cost price.")
        val sellingCents = parseMajorToCents(sellingMajor) ?: return setError("Enter a valid selling price.")
        val lowStock = lowStockText.trim().ifEmpty { "0" }.toDoubleOrNull()
            ?: return setError("Enter a valid low-stock level.")
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (val res = catalogRepository.updateItem(businessId, itemId, name, unitLabel, costCents, sellingCents, lowStock)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, statusMessage = "Saved changes")
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    fun archiveItem(itemId: String, onSuccess: () -> Unit) {
        val businessId = _uiState.value.businessId ?: return
        viewModelScope.launch {
            when (val res = catalogRepository.archiveItem(businessId, itemId)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(statusMessage = "Item removed", errorMessage = null)
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(errorMessage = res.message)
            }
        }
    }

    fun adjustStock(itemId: String, type: StockMovementType, qtyText: String, note: String? = null) {
        val businessId = _uiState.value.businessId ?: return
        val qty = qtyText.trim().toDoubleOrNull()
            ?: return setError("Enter a valid quantity.")

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, statusMessage = null)
            when (val res = catalogRepository.adjustStock(businessId, itemId, type, qty, note)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    statusMessage = tr("Updated {0}: {1} {2}", res.data.name, res.data.quantityOnHand, res.data.unitLabel)
                )
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = res.message)
            }
        }
    }

    /** Adds bought stock. A total cost also updates the item's buying price. */
    fun recordPurchase(
        itemId: String,
        qtyText: String,
        supplier: String,
        totalCostMajor: String,
        currencyCode: String,
        note: String?
    ) {
        val businessId = _uiState.value.businessId ?: return
        val item = _uiState.value.items.firstOrNull { it.id == itemId } ?: return
        val qty = qtyText.trim().toDoubleOrNull()
        if (qty == null || !(qty > 0.0)) return setError("Enter a valid quantity.")
        val totalCents = parseMajorToCents(totalCostMajor) ?: return setError("Enter a valid cost price.")

        viewModelScope.launch {
            val unitCost = StockPurchase.unitCostCents(totalCents, qty)
            if (unitCost != null) {
                val updated = catalogRepository.updateItem(
                    businessId, itemId, item.name, item.unitLabel, unitCost, item.sellingPriceCents, item.lowStockThreshold
                )
                if (updated is AppResult.Error) return@launch setError(updated.message)
            }
            adjustStock(itemId, StockMovementType.RESTOCK, qtyText, StockPurchase.note(supplier, totalCents, currencyCode, note))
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
        if (cleaned.isEmpty()) return 0L
        val bd = cleaned.toBigDecimalOrNull() ?: return null
        if (bd < java.math.BigDecimal.ZERO) return null
        return bd.movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact()
    }
}
