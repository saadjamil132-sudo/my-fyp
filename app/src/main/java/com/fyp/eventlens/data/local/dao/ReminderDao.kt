package com.fyp.eventlens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fyp.eventlens.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE state = :state ORDER BY triggerAtEpoch ASC")
    fun observeByState(state: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE eventId = :eventId ORDER BY triggerAtEpoch ASC")
    fun observeForEvent(eventId: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE state = 'ACTIVE' OR state = 'SNOOZED'")
    suspend fun getAllActive(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity): Long

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("UPDATE reminders SET state = :state WHERE id = :id")
    suspend fun updateState(id: Long, state: String)

    @Query("UPDATE reminders SET state = 'SNOOZED', snoozedUntilEpoch = :until, triggerAtEpoch = :until WHERE id = :id")
    suspend fun snooze(id: Long, until: Long)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: Long)
}
