package com.musalia.vendie.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.musalia.vendie.data.local.dao.BusinessDao
import com.musalia.vendie.data.local.dao.BusinessMemberDao
import com.musalia.vendie.data.local.dao.UserDao
import com.musalia.vendie.data.local.entity.BusinessEntity
import com.musalia.vendie.data.local.entity.BusinessMemberEntity
import com.musalia.vendie.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        BusinessEntity::class,
        BusinessMemberEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class VendieDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun businessDao(): BusinessDao
    abstract fun businessMemberDao(): BusinessMemberDao

    companion object {
        @Volatile
        private var INSTANCE: VendieDatabase? = null

        fun getInstance(context: Context): VendieDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VendieDatabase::class.java,
                    "vendie.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}