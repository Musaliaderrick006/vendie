package com.musalia.vendie.core.database

import androidx.room.TypeConverter
import com.musalia.vendie.domain.model.BusinessRole

class Converters {
    @TypeConverter
    fun fromRole(role: BusinessRole): String = role.name

    @TypeConverter
    fun toRole(value: String): BusinessRole = BusinessRole.valueOf(value)
}