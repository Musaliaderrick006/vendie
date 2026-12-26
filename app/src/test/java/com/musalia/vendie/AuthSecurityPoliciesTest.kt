package com.musalia.vendie

import com.musalia.vendie.domain.model.AuthSecurityPolicies
import com.musalia.vendie.domain.model.DataDeletionPlan
import com.musalia.vendie.domain.model.PasswordResetRequest
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSecurityPoliciesTest {
    @Test
    fun rejectsDeletionWithoutBackupExport() {
        val result = AuthSecurityPolicies.validateDeletionPlan(
            DataDeletionPlan(
                businessId = "biz-1",
                exportedBackupFirst = false,
                confirmedByOwner = true
            )
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun acceptsValidResetAndDeletionPlan() {
        val reset = AuthSecurityPolicies.validatePasswordReset(
            PasswordResetRequest(
                identifier = "owner@vendie.local",
                recoveryCode = "948201",
                newPassword = "StrongPassword1"
            )
        )
        assertTrue(reset.isSuccess)

        val deletion = AuthSecurityPolicies.validateDeletionPlan(
            DataDeletionPlan(
                businessId = "biz-1",
                exportedBackupFirst = true,
                confirmedByOwner = true
            )
        )
        assertTrue(deletion.isSuccess)
    }
}