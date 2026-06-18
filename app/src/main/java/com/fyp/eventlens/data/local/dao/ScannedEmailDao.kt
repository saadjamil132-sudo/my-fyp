package com.fyp.eventlens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fyp.eventlens.data.local.entity.ScannedEmailEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannedEmailDao {

    @Query("SELECT * FROM scanned_emails ORDER BY receivedAtEpoch DESC")
    fun observeAll(): Flow<List<ScannedEmailEntity>>

    @Query("SELECT * FROM scanned_emails WHERE accountEmail = :accountEmail ORDER BY receivedAtEpoch DESC")
    fun observeForAccount(accountEmail: String): Flow<List<ScannedEmailEntity>>

    @Query("SELECT gmailMessageId FROM scanned_emails WHERE accountEmail = :accountEmail")
    suspend fun getSeenMessageIds(accountEmail: String): List<String>

    @Query("SELECT * FROM scanned_emails WHERE id = :id")
    suspend fun getById(id: Long): ScannedEmailEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(email: ScannedEmailEntity): Long

    @Update
    suspend fun update(email: ScannedEmailEntity)
}
