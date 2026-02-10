package com.notificationlistener.di

import android.content.Context
import com.notificationlistener.NotificationListenerApp
import com.notificationlistener.data.local.AppDatabase
import com.notificationlistener.data.local.NotificationDao
import com.notificationlistener.data.repository.NotificationRepository
import com.notificationlistener.data.repository.NotificationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindRepository(impl: NotificationRepositoryImpl): NotificationRepository

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
            return (context.applicationContext as NotificationListenerApp).database
        }

        @Provides
        @Singleton
        fun provideNotificationDao(database: AppDatabase): NotificationDao {
            return database.notificationDao()
        }
    }
}
