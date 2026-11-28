package com.arefin.ffpanel.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

data class KeyEntity(
    val id: Int = 0,
    val key: String,
    val expiryType: String, // "2H", "4H", etc.
    val expiryTimestamp: Long,
    val isUsed: Boolean = false,
    val deviceID: String? = null,
    val isActive: Boolean = true
)

data class UserEntity(
    val id: Int = 0,
    val username: String,
    val key: String,
    val deviceID: String,
    val lastLogin: Long
)

@TypeConverters
class Converters {
    // Add converters if needed
}

@Database(entities = [KeyEntity::class, UserEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun keyDao(): KeyDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            if (INSTANCE == null) {
                synchronized(AppDatabase) {
                    if (INSTANCE == null) {
                        INSTANCE = Room.databaseBuilder(
                            context.applicationContext,
                            AppDatabase::class.java,
                            "arefin_ff_db"
                        ).fallbackToDestructiveMigration().build()
                    }
                }
            }
            return INSTANCE!!
        }
    }
}
