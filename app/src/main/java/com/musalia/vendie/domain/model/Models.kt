package com.musalia.vendie.domain.model

data class UserRecord(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String?,
    val createdAtEpochMs: Long
)

data class BusinessRecord(
    val id: String,
    val ownerId: String,
    val name: String,
    val category: String,
    val description: String?,
    val country: String,
    val currencyCode: String,
    val locationLabel: String?,
    val isActive: Boolean,
    val createdAtEpochMs: Long
)

data class BusinessMemberRecord(
    val id: String,
    val businessId: String,
    val userId: String,
    val role: BusinessRole,
    val isActive: Boolean
)