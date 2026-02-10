package com.notificationlistener.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.pm.ServiceInfo
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.notificationlistener.NotificationListenerApp
import com.notificationlistener.R
import com.notificationlistener.data.local.NotificationDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NotificationCaptureService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var dao: NotificationDao
    private lateinit var extractor: NotificationExtractor

    companion object {
        private const val TAG = "NotifCapture"
        private const val CHANNEL_ID = "notification_capture_service"
        private const val FOREGROUND_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        val app = application as NotificationListenerApp
        dao = app.database.notificationDao()
        extractor = NotificationExtractor(applicationContext)
        startForegroundService()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onListenerConnected() {
        Log.d(TAG, "Listener connected")
    }

    override fun onListenerDisconnected() {
        Log.d(TAG, "Listener disconnected, requesting rebind")
        requestRebind(ComponentName(this, NotificationCaptureService::class.java))
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        // Don't capture own notifications
        if (sbn.packageName == packageName) return

        scope.launch {
            try {
                val entity = extractor.extract(sbn)
                dao.insert(entity)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save notification", e)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName == packageName) return

        scope.launch {
            try {
                dao.markAsRemoved(sbn.key, System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e(TAG, "Failed to mark notification as removed", e)
            }
        }
    }

    private fun startForegroundService() {
        val nm = getSystemService(NotificationManager::class.java)

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.service_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.service_channel_description)
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(getString(R.string.service_notification_text))
            .setSmallIcon(R.drawable.ic_notification_service)
            .setOngoing(true)
            .build()

        startForeground(
            FOREGROUND_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }
}
