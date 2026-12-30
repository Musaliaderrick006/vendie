package com.musalia.vendie.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.core.common.VendieLogger
import com.musalia.vendie.core.security.PasswordHasher
import com.musalia.vendie.core.session.SessionStore
import com.musalia.vendie.data.local.dao.BusinessDao
import com.musalia.vendie.data.local.dao.BusinessMemberDao
import com.musalia.vendie.data.local.dao.UserDao
import com.musalia.vendie.data.local.entity.BusinessEntity
import com.musalia.vendie.data.local.entity.BusinessMemberEntity
import com.musalia.vendie.data.local.entity.UserEntity
import com.musalia.vendie.domain.model.BusinessRecord
import com.musalia.vendie.domain.model.BusinessRole
import com.musalia.vendie.domain.model.UserRecord
import com.musalia.vendie.domain.repository.AuthRepository
import com.musalia.vendie.domain.repository.BusinessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalAuthRepository(
    private val userDao: UserDao,
    private val sessionStore: SessionStore
) : AuthRepository {

    override fun observeUser(userId: String): Flow<UserRecord?> =
        userDao.observeById(userId).map { it?.toDomain() }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String?,
        password: String
    ): AppResult<UserRecord> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return AppResult.Error("Enter your full name.")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AppResult.Error("Enter a valid email address.")
        }
        if (password.length < 6) {
            return AppResult.Error("Password must be at least 6 characters.")
        }

        val existing = userDao.findByEmail(cleanEmail)
        if (existing != null) {
            return AppResult.Error("An account with this email already exists.")
        }

        val hashed = PasswordHasher.hash(password)
        val user = UserEntity(
            id = IdGenerator.newId(),
            fullName = cleanName,
            email = cleanEmail,
            phone = phone?.trim()?.ifBlank { null },
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            createdAtEpochMs = System.currentTimeMillis()
        )

        return try {
            userDao.insert(user)
            sessionStore.setActiveUser(user.id)
            VendieLogger.i("AuthRepo", "Registered local account ${user.id}")
            AppResult.Success(user.toDomain())
        } catch (e: SQLiteConstraintException) {
            AppResult.Error("Account already exists for this email.", e)
        }
    }

    override suspend fun login(email: String, password: String): AppResult<UserRecord> {
        val cleanEmail = email.trim().lowercase()
        val user = userDao.findByEmail(cleanEmail)
            ?: return AppResult.Error("No local account found for that email.")

        val valid = PasswordHasher.verify(password, user.passwordHash, user.passwordSalt)
        if (!valid) {
            return AppResult.Error("Incorrect password.")
        }

        sessionStore.setActiveUser(user.id)
        VendieLogger.i("AuthRepo", "Logged in local account ${user.id}")
        return AppResult.Success(user.toDomain())
    }

    override suspend fun resetPassword(
        email: String,
        phone: String?,
        newPassword: String
    ): AppResult<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (newPassword.length < 6) {
            return AppResult.Error("New password must be at least 6 characters.")
        }
        val user = userDao.findByEmail(cleanEmail)
            ?: return AppResult.Error("No local account found for that email.")

        val storedPhone = user.phone?.replace(Regex("\\s+"), "")
        val providedPhone = phone?.trim()?.replace(Regex("\\s+"), "")?.ifBlank { null }
        // Knowing the email alone must not be enough to take over an account.
        if (storedPhone == null) {
            return AppResult.Error("This account has no saved phone number, so the password cannot be reset.")
        }
        if (storedPhone != providedPhone) {
            return AppResult.Error("Enter the phone number saved on this account.")
        }

        val hashed = PasswordHasher.hash(newPassword)
        userDao.updatePassword(user.id, hashed.hashBase64, hashed.saltBase64)
        VendieLogger.i("AuthRepo", "Rotated local password for ${user.id}")
        return AppResult.Success(Unit)
    }

    override fun logout() {
        sessionStore.clear()
    }

    private fun UserEntity.toDomain() = UserRecord(
        id = id,
        fullName = fullName,
        email = email,
        phone = phone,
        createdAtEpochMs = createdAtEpochMs
    )
}

class LocalBusinessRepository(
    private val businessDao: BusinessDao,
    private val memberDao: BusinessMemberDao,
    private val sessionStore: SessionStore
) : BusinessRepository {

    override fun observeAccessibleBusinesses(userId: String): Flow<List<BusinessRecord>> =
        businessDao.observeAccessibleBusinesses(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun createBusiness(
        ownerId: String,
        name: String,
        category: String,
        description: String?,
        country: String,
        currencyCode: String,
        locationLabel: String?
    ): AppResult<BusinessRecord> {
        val cleanName = name.trim()
        if (cleanName.length < 2) return AppResult.Error("Business name is required.")

        val businessId = IdGenerator.newId()
        val now = System.currentTimeMillis()
        val entity = BusinessEntity(
            id = businessId,
            ownerId = ownerId,
            name = cleanName,
            category = category.trim().ifBlank { "Retail & Kiosk" },
            description = description?.trim()?.ifBlank { null },
            country = country.trim().ifBlank { "Kenya" },
            currencyCode = currencyCode.trim().uppercase().ifBlank { "KES" },
            locationLabel = locationLabel?.trim()?.ifBlank { null },
            isActive = true,
            createdAtEpochMs = now
        )
        val ownerMembership = BusinessMemberEntity(
            id = IdGenerator.newId(),
            businessId = businessId,
            userId = ownerId,
            role = BusinessRole.OWNER,
            isActive = true
        )

        businessDao.createBusinessWithOwner(entity, ownerMembership)
        sessionStore.setActiveBusiness(businessId)
        VendieLogger.i("BusinessRepo", "Created business $businessId for owner $ownerId")
        return AppResult.Success(entity.toDomain())
    }

    override suspend fun canAccessBusiness(businessId: String, userId: String): BusinessRole? =
        memberDao.findMembership(businessId, userId)?.role

    private fun BusinessEntity.toDomain() = BusinessRecord(
        id = id,
        ownerId = ownerId,
        name = name,
        category = category,
        description = description,
        country = country,
        currencyCode = currencyCode,
        locationLabel = locationLabel,
        isActive = isActive,
        createdAtEpochMs = createdAtEpochMs
    )
}