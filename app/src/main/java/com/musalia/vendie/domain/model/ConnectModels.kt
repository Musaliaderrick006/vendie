package com.musalia.vendie.domain.model

enum class OpportunityType {
    SUPPLIER_DEAL,
    GROUP_PURCHASE,
    B2B_CONNECTION,
    REFERRAL
}

data class OpportunityRecord(
    val id: String,
    val type: OpportunityType,
    val title: String,
    val category: String,
    val providerName: String,
    val summary: String,
    val isVerifiedSource: Boolean = false
)

object OpportunityMatcher {
    fun filterForCategory(
        opportunities: List<OpportunityRecord>,
        businessCategory: String
    ): List<OpportunityRecord> {
        val needle = businessCategory.trim().lowercase()
        if (needle.isEmpty()) return opportunities
        return opportunities.filter {
            val cat = it.category.lowercase()
            cat == "all" || cat.contains(needle) || needle.contains(cat)
        }
    }
}