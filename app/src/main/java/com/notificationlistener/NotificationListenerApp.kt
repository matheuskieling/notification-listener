package com.notificationlistener

import android.app.Application
import androidx.room.Room
import com.notificationlistener.data.local.AppDatabase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NotificationListenerApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "notifications.db"
        ).build()
    }
}
