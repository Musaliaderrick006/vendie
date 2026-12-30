package com.musalia.vendie.domain.model

import com.musalia.vendie.core.common.tr

/** Stock bought from a supplier: who it came from and what it cost. */
object StockPurchase {
    /** Buying price of one unit, or null when no total was entered. */
    fun unitCostCents(totalCostCents: Long, quantity: Double): Long? =
        if (totalCostCents > 0L && quantity > 0.0) Math.round(totalCostCents / quantity) else null

    fun note(supplier: String, totalCostCents: Long, currencyCode: String, extra: String?): String? =
        listOfNotNull(
            supplier.trim().takeIf { it.isNotEmpty() }?.let { tr("From {0}", it) },
            totalCostCents.takeIf { it > 0L }?.let { tr("Cost: {0}", MoneyText.format(it, currencyCode)) },
            extra?.trim()?.takeIf { it.isNotEmpty() }
        ).joinToString(" • ").ifEmpty { null }
}
