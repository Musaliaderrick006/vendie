package com.musalia.vendie

import java.util.Locale

@JvmInline
value class Money(val cents: Long) : Comparable<Money> {

    operator fun plus(other: Money) = Money(Math.addExact(cents, other.cents))

    operator fun minus(other: Money) = Money(Math.subtractExact(cents, other.cents))

    operator fun times(quantity: Int) = Money(Math.multiplyExact(cents, quantity.toLong()))

    override fun compareTo(other: Money) = cents.compareTo(other.cents)

    fun format(currency: String = "KSh"): String {
        val sign = if (cents < 0) "-" else ""
        val value = Math.abs(cents)
        return String.format(Locale.US, "%s%s %,d.%02d", sign, currency, value / 100, value % 100)
    }

    companion object {
        val ZERO = Money(0)

        /** Turns typed text like "1,000.50" into Money. Returns null if invalid. */
        fun parse(text: String): Money? {
            val number = text.replace(",", "").trim().toBigDecimalOrNull() ?: return null
            if (number.signum() < 0) return null
            return try {
                Money(number.movePointRight(2).longValueExact())
            } catch (e: ArithmeticException) {
                null
            }
        }
    }
}