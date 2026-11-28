package com.arefin.ffpanel.data

import androidx.room.*

@Dao
interface KeyDao {
    @Insert
    suspend fun insert(key: KeyEntity)

    @Query("SELECT * FROM KeyEntity")
    suspend fun getAll(): List<KeyEntity>

    @Query("SELECT * FROM KeyEntity WHERE key = :key AND isUsed = 0")
    suspend fun getByKey(key: String): KeyEntity?

    @Query("UPDATE KeyEntity SET isUsed = 1, deviceID = :deviceID WHERE key = :key")
    suspend fun markAsUsed(key: String, deviceID: String)

    @Query("DELETE FROM KeyEntity WHERE key = :key")
    suspend fun delete(key: String)

    @Query("SELECT COUNT(*) FROM KeyEntity WHERE isUsed = 0")
    suspend fun countUnused(): Int
}

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM UserEntity WHERE deviceID = :deviceID")
    suspend fun getByDevice(deviceID: String): UserEntity?
}
