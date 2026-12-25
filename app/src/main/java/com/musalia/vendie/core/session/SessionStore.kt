package com.musalia.vendie.core.session

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SessionState(
    val activeUserId: String? = null,
    val activeBusinessId: String? = null
)

class SessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("vendie_session", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        SessionState(
            activeUserId = prefs.getString(KEY_USER_ID, null),
            activeBusinessId = prefs.getString(KEY_BUSINESS_ID, null)
        )
    )
    val state: StateFlow<SessionState> = _state.asStateFlow()

    fun setActiveUser(userId: String?) {
        val editor = prefs.edit().putString(KEY_USER_ID, userId)
        if (userId == null) {
            editor.remove(KEY_BUSINESS_ID)
        }
        editor.apply()
        _state.value = SessionState(
            activeUserId = userId,
            activeBusinessId = if (userId == null) null else prefs.getString(KEY_BUSINESS_ID, null)
        )
    }

    fun setActiveBusiness(businessId: String?) {
        prefs.edit().putString(KEY_BUSINESS_ID, businessId).apply()
        _state.value = _state.value.copy(activeBusinessId = businessId)
    }

    fun clear() {
        prefs.edit().clear().apply()
        _state.value = SessionState()
    }

    private companion object {
        const val KEY_USER_ID = "active_user_id"
        const val KEY_BUSINESS_ID = "active_business_id"
    }
}