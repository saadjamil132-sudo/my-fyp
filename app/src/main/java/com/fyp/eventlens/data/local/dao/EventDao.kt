package com.fyp.eventlens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fyp.eventlens.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Query("SELECT * FROM events WHERE startTimeEpoch >= :nowEpoch AND status != 'DISMISSED' ORDER BY startTimeEpoch ASC LIMIT :limit")
    fun observeUpcoming(nowEpoch: Long, limit: Int): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE status = :status ORDER BY startTimeEpoch ASC")
    fun observeByStatus(status: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE startTimeEpoch BETWEEN :startEpoch AND :endEpoch AND status != 'DISMISSED' ORDER BY startTimeEpoch ASC")
    fun observeBetween(startEpoch: Long, endEpoch: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE (title LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') AND status != 'DISMISSED' ORDER BY startTimeEpoch ASC")
    fun search(query: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: Long): EventEntity?

    @Query("SELECT * FROM events WHERE dedupeKey = :key LIMIT 1")
    suspend fun getByDedupeKey(key: String): EventEntity?

    @Query("SELECT * FROM events WHERE status = 'APPROVED' AND (googleCalendarEventId IS NULL OR deviceCalendarEventId IS NULL)")
    suspend fun getApprovedNotSynced(): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: EventEntity): Long

    @Update
    suspend fun update(event: EventEntity)

    @Query("UPDATE events SET status = :status, updatedAtEpoch = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: Long)
}
