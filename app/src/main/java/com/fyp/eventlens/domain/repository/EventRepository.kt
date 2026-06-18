package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface EventRepository {
    fun observeUpcoming(limit: Int = 50): Flow<List<Event>>
    fun observeByStatus(status: EventStatus): Flow<List<Event>>
    fun observeForDate(date: LocalDate): Flow<List<Event>>
    fun observeForMonth(year: Int, month: Int): Flow<List<Event>>
    fun search(query: String): Flow<List<Event>>

    suspend fun getById(id: Long): Event?
    suspend fun upsert(event: Event): Long

    /** Inserts only if no event with the same [Event.dedupeKey] already exists. */
    suspend fun upsertIfNew(event: Event): Long?
    suspend fun updateStatus(id: Long, status: EventStatus)
    suspend fun delete(id: Long)
    suspend fun getApprovedNotSynced(): List<Event>
}
