package com.notificationlistener.data.repository

import com.notificationlistener.data.local.NotificationDao
import com.notificationlistener.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getAll(): Flow<List<NotificationEntity>>
    fun getByPackage(packageName: String): Flow<List<NotificationEntity>>
    fun search(query: String): Flow<List<NotificationEntity>>
    fun searchByPackage(query: String, packageName: String): Flow<List<NotificationEntity>>
    fun getDistinctApps(): Flow<List<NotificationDao.AppInfo>>
    fun getById(id: Long): Flow<NotificationEntity?>
    fun getTotalCount(): Flow<Int>
    fun getUniqueAppCount(): Flow<Int>
    fun getNotificationCountsByApp(): Flow<List<NotificationDao.AppNotificationCount>>
    suspend fun insert(notification: NotificationEntity): Long
    suspend fun deleteById(id: Long)
    suspend fun deleteAll()
    suspend fun deleteOlderThan(before: Long)
    suspend fun markAsRemoved(sbnKey: String, removedAt: Long)
}
