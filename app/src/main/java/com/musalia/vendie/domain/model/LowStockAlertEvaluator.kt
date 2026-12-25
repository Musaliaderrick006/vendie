package com.musalia.vendie.domain.model

data class StockThresholdSnapshot(
    val itemId: String,
    val name: String,
    val currentQuantity: Double,
    val reorderLevel: Double
)

data class LowStockAlert(
    val itemId: String,
    val name: String,
    val currentQuantity: Double,
    val reorderLevel: Double,
    val deficit: Double
)

object LowStockAlertEvaluator {
    fun findAlerts(items: List<StockThresholdSnapshot>): List<LowStockAlert> =
        items
            .filter { it.currentQuantity <= it.reorderLevel }
            .map {
                LowStockAlert(
                    itemId = it.itemId,
                    name = it.name,
                    currentQuantity = it.currentQuantity,
                    reorderLevel = it.reorderLevel,
                    deficit = (it.reorderLevel - it.currentQuantity).coerceAtLeast(0.0)
                )
            }
            .sortedWith(compareByDescending<LowStockAlert> { it.deficit }.thenBy { it.name })
}