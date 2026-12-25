package com.musalia.vendie.domain.repository

import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.BusinessRecord
import com.musalia.vendie.domain.model.BusinessRole
import com.musalia.vendie.domain.model.UserRecord
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeUser(userId: String): Flow<UserRecord?>
    suspend fun register(fullName: String, email: String, phone: String?, password: String): AppResult<UserRecord>
    suspend fun login(email: String, password: String): AppResult<UserRecord>
    suspend fun resetPassword(email: String, phone: String?, newPassword: String): AppResult<Unit>
    fun logout()
}

interface BusinessRepository {
    fun observeAccessibleBusinesses(userId: String): Flow<List<BusinessRecord>>
    suspend fun createBusiness(
        ownerId: String,
        name: String,
        category: String,
        description: String?,
        country: String,
        currencyCode: String,
        locationLabel: String?
    ): AppResult<BusinessRecord>
    suspend fun canAccessBusiness(businessId: String, userId: String): BusinessRole?
}