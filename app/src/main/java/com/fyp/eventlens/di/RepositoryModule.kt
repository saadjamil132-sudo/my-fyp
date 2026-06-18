package com.fyp.eventlens.di

import com.fyp.eventlens.data.remote.ai.GeminiEventDetector
import com.fyp.eventlens.data.repository.AuthRepositoryImpl
import com.fyp.eventlens.data.repository.CalendarRepositoryImpl
import com.fyp.eventlens.data.repository.EmailRepositoryImpl
import com.fyp.eventlens.data.repository.EventRepositoryImpl
import com.fyp.eventlens.data.repository.ReminderRepositoryImpl
import com.fyp.eventlens.data.repository.SettingsRepositoryImpl
import com.fyp.eventlens.domain.repository.AuthRepository
import com.fyp.eventlens.domain.repository.CalendarRepository
import com.fyp.eventlens.domain.repository.EmailRepository
import com.fyp.eventlens.domain.repository.EventDetector
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds @Singleton
    abstract fun bindEmailRepository(impl: EmailRepositoryImpl): EmailRepository

    @Binds @Singleton
    abstract fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds @Singleton
    abstract fun bindEventDetector(impl: GeminiEventDetector): EventDetector
}
