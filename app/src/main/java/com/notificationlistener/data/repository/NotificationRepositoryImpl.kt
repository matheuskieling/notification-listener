package com.notificationlistener.data.repository

import com.notificationlistener.data.local.NotificationDao
import com.notificationlistener.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val dao: NotificationDao
) : NotificationRepository {

    override fun getAll(): Flow<List<NotificationEntity>> = dao.getAll()

    override fun getByPackage(packageName: String): Flow<List<NotificationEntity>> =
        dao.getByPackage(packageName)

    override fun search(query: String): Flow<List<NotificationEntity>> = dao.search(query)

    override fun searchByPackage(query: String, packageName: String): Flow<List<NotificationEntity>> =
        dao.searchByPackage(query, packageName)

    override fun getDistinctApps(): Flow<List<NotificationDao.AppInfo>> = dao.getDistinctApps()

    override fun getById(id: Long): Flow<NotificationEntity?> = dao.getById(id)

    override fun getTotalCount(): Flow<Int> = dao.getTotalCount()

    override fun getUniqueAppCount(): Flow<Int> = dao.getUniqueAppCount()

    override fun getNotificationCountsByApp(): Flow<List<NotificationDao.AppNotificationCount>> =
        dao.getNotificationCountsByApp()

    override suspend fun insert(notification: NotificationEntity): Long = dao.insert(notification)

    override suspend fun deleteById(id: Long) = dao.deleteById(id)

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun deleteOlderThan(before: Long) = dao.deleteOlderThan(before)

    override suspend fun markAsRemoved(sbnKey: String, removedAt: Long) =
        dao.markAsRemoved(sbnKey, removedAt)
}
