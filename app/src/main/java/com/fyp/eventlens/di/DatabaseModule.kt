package com.fyp.eventlens.di

import android.content.Context
import androidx.room.Room
import com.fyp.eventlens.data.local.EventLensDatabase
import com.fyp.eventlens.data.local.dao.AccountDao
import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.local.dao.ReminderDao
import com.fyp.eventlens.data.local.dao.ScannedEmailDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EventLensDatabase =
        Room.databaseBuilder(context, EventLensDatabase::class.java, EventLensDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideEventDao(db: EventLensDatabase): EventDao = db.eventDao()
    @Provides fun provideReminderDao(db: EventLensDatabase): ReminderDao = db.reminderDao()
    @Provides fun provideScannedEmailDao(db: EventLensDatabase): ScannedEmailDao = db.scannedEmailDao()
    @Provides fun provideAccountDao(db: EventLensDatabase): AccountDao = db.accountDao()
}
