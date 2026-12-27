package com.musalia.vendie.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

object MoneyText {
    /** "1,000.50" -> 100050. Blank is null. Returns null for negative or unreadable input. */
    fun parseCents(raw: String): Long? {
        val value = raw.trim().replace(",", "").toBigDecimalOrNull() ?: return null
        if (value.signum() < 0) return null
        return runCatching { value.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact() }.getOrNull()
    }

    fun format(cents: Long, currencyCode: String): String =
        String.format(Locale.US, "%s %,.2f", currencyCode, BigDecimal.valueOf(cents, 2))

    fun plain(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString()
}
