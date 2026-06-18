package com.fyp.eventlens.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fyp.eventlens.data.local.converter.RoomConverters
import com.fyp.eventlens.data.local.dao.AccountDao
import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.local.dao.ReminderDao
import com.fyp.eventlens.data.local.dao.ScannedEmailDao
import com.fyp.eventlens.data.local.entity.AccountEntity
import com.fyp.eventlens.data.local.entity.EventEntity
import com.fyp.eventlens.data.local.entity.ReminderEntity
import com.fyp.eventlens.data.local.entity.ScannedEmailEntity

@Database(
    entities = [
        EventEntity::class,
        ReminderEntity::class,
        ScannedEmailEntity::class,
        AccountEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class EventLensDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun reminderDao(): ReminderDao
    abstract fun scannedEmailDao(): ScannedEmailDao
    abstract fun accountDao(): AccountDao

    companion object {
        const val NAME = "eventlens.db"
    }
}
