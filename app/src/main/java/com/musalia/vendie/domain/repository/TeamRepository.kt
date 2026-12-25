package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.BusinessMemberDetail
import com.musalia.vendie.domain.model.BusinessRole
import kotlinx.coroutines.flow.Flow

interface TeamRepository {
    fun observeMembers(businessId: String): Flow<List<BusinessMemberDetail>>
    suspend fun addMemberByEmail(businessId: String, email: String, role: BusinessRole): AppResult<Unit>
    suspend fun updateMemberRole(businessId: String, membershipId: String, currentRole: BusinessRole, newRole: BusinessRole): AppResult<Unit>
    suspend fun removeMember(businessId: String, membershipId: String, currentRole: BusinessRole): AppResult<Unit>
}