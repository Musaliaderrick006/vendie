package com.musalia.vendie.data.repository

import com.musalia.vendie.core.common.tr
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.core.common.IdGenerator
import com.musalia.vendie.data.local.dao.BusinessMemberDao
import com.musalia.vendie.data.local.dao.UserDao
import com.musalia.vendie.data.local.entity.BusinessMemberEntity
import com.musalia.vendie.domain.model.BusinessMemberDetail
import com.musalia.vendie.domain.model.BusinessRole
import com.musalia.vendie.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow

class LocalTeamRepository(
    private val memberDao: BusinessMemberDao,
    private val userDao: UserDao
) : TeamRepository {

    override fun observeMembers(businessId: String): Flow<List<BusinessMemberDetail>> =
        memberDao.observeActiveMemberDetails(businessId)

    override suspend fun addMemberByEmail(businessId: String, email: String, role: BusinessRole): AppResult<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@")) return AppResult.Error("Enter a valid email address.")
        if (role == BusinessRole.OWNER) return AppResult.Error("Cannot assign OWNER role here.")

        val user = userDao.findByEmail(cleanEmail)
            ?: return AppResult.Error(tr("No local account found for {0}. Create that account first.", cleanEmail))

        val existing = memberDao.findAnyMembership(businessId, user.id)
        if (existing != null) {
            if (existing.isActive) return AppResult.Error(tr("{0} is already on this team.", user.fullName))
            memberDao.updateRoleAndActivate(businessId, existing.id, role)
            return AppResult.Success(Unit)
        }

        memberDao.insert(
            BusinessMemberEntity(
                id = IdGenerator.newId(),
                businessId = businessId,
                userId = user.id,
                role = role,
                isActive = true
            )
        )
        return AppResult.Success(Unit)
    }

    override suspend fun updateMemberRole(
        businessId: String,
        membershipId: String,
        currentRole: BusinessRole,
        newRole: BusinessRole
    ): AppResult<Unit> {
        if (currentRole == BusinessRole.OWNER) return AppResult.Error("Owner role cannot be changed.")
        if (newRole == BusinessRole.OWNER) return AppResult.Error("Cannot promote to OWNER here.")
        memberDao.updateRoleAndActivate(businessId, membershipId, newRole)
        return AppResult.Success(Unit)
    }

    override suspend fun removeMember(
        businessId: String,
        membershipId: String,
        currentRole: BusinessRole
    ): AppResult<Unit> {
        if (currentRole == BusinessRole.OWNER) return AppResult.Error("Owner cannot be removed.")
        memberDao.deactivate(businessId, membershipId)
        return AppResult.Success(Unit)
    }
}