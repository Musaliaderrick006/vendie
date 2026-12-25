package com.musalia.vendie.domain.model

data class BusinessMemberDetail(
    val membershipId: String,
    val businessId: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val role: BusinessRole,
    val isActive: Boolean
)