package com.musalia.vendie.domain.model

object BusinessProfileValidator {
    fun validate(name: String, category: String, currencyCode: String): Result<Unit> {
        val cleanName = name.trim()
        val cleanCategory = category.trim()
        val cleanCurrency = currencyCode.trim().uppercase()

        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Business name must be at least 2 characters."))
        }
        if (cleanCategory.isEmpty()) {
            return Result.failure(IllegalArgumentException("Business category is required."))
        }
        if (cleanCurrency.length != 3 || !cleanCurrency.all { it in 'A'..'Z' }) {
            return Result.failure(IllegalArgumentException("Currency code must be a 3-letter ISO code (e.g., KES)."))
        }
        return Result.success(Unit)
    }
}