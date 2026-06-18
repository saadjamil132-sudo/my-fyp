package com.fyp.eventlens.data.repository

import com.fyp.eventlens.data.local.converter.DateTimeConverters
import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.mapper.toDomain
import com.fyp.eventlens.data.mapper.toEntity
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val dao: EventDao,
) : EventRepository {

    override fun observeUpcoming(limit: Int): Flow<List<Event>> =
        dao.observeUpcoming(DateTimeConverters.toEpoch(LocalDateTime.now()), limit)
            .map { list -> list.map { it.toDomain() } }

    override fun observeByStatus(status: EventStatus): Flow<List<Event>> =
        dao.observeByStatus(status.name).map { list -> list.map { it.toDomain() } }

    override fun observeForDate(date: LocalDate): Flow<List<Event>> {
        val start = DateTimeConverters.toEpoch(date.atStartOfDay())
        val end = DateTimeConverters.toEpoch(date.atTime(LocalTime.MAX))
        return dao.observeBetween(start, end).map { list -> list.map { it.toDomain() } }
    }

    override fun observeForMonth(year: Int, month: Int): Flow<List<Event>> {
        val first = LocalDate.of(year, month, 1)
        val start = DateTimeConverters.toEpoch(first.atStartOfDay())
        val end = DateTimeConverters.toEpoch(first.plusMonths(1).atStartOfDay())
        return dao.observeBetween(start, end).map { list -> list.map { it.toDomain() } }
    }

    override fun search(query: String): Flow<List<Event>> =
        dao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Event? = dao.getById(id)?.toDomain()

    override suspend fun upsert(event: Event): Long =
        dao.insert(event.copy(updatedAt = LocalDateTime.now()).toEntity())

    override suspend fun upsertIfNew(event: Event): Long? {
        val existing = dao.getByDedupeKey(event.dedupeKey)
        if (existing != null) return null
        return dao.insert(event.toEntity())
    }

    override suspend fun updateStatus(id: Long, status: EventStatus) =
        dao.updateStatus(id, status.name, DateTimeConverters.toEpoch(LocalDateTime.now()))

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun getApprovedNotSynced(): List<Event> =
        dao.getApprovedNotSynced().map { it.toDomain() }
}
