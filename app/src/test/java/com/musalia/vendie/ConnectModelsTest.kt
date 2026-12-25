package com.musalia.vendie

import com.musalia.vendie.domain.model.OpportunityMatcher
import com.musalia.vendie.domain.model.OpportunityRecord
import com.musalia.vendie.domain.model.OpportunityType
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectModelsTest {
    @Test
    fun filterForCategory_includesAllAndMatchingCategoriesOnly() {
        val list = listOf(
            OpportunityRecord("1", OpportunityType.GROUP_PURCHASE, "Wholesale Flour", "Retail", "K-Supply", "Bulk deal"),
            OpportunityRecord("2", OpportunityType.SUPPLIER_DEAL, "Salon Kit", "Salon", "BeautyHub", "Clippers discount"),
            OpportunityRecord("3", OpportunityType.REFERRAL, "M-Pesa Guide", "All", "Vendie", "General resource")
        )
        val filtered = OpportunityMatcher.filterForCategory(list, "Retail & Kiosk")
        assertEquals(2, filtered.size)
        assertEquals(listOf("1", "3"), filtered.map { it.id })
    }
}