package com.notificationlistener.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.notificationlistener.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity): Long

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAll(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE package_name = :packageName ORDER BY timestamp DESC")
    fun getByPackage(packageName: String): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT * FROM notifications
        WHERE title LIKE '%' || :query || '%'
           OR text LIKE '%' || :query || '%'
           OR big_text LIKE '%' || :query || '%'
           OR app_label LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
        """
    )
    fun search(query: String): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT * FROM notifications
        WHERE package_name = :packageName
          AND (title LIKE '%' || :query || '%'
               OR text LIKE '%' || :query || '%'
               OR big_text LIKE '%' || :query || '%'
               OR app_label LIKE '%' || :query || '%')
        ORDER BY timestamp DESC
        """
    )
    fun searchByPackage(query: String, packageName: String): Flow<List<NotificationEntity>>

    @Query("SELECT DISTINCT package_name, app_label FROM notifications ORDER BY app_label ASC")
    fun getDistinctApps(): Flow<List<AppInfo>>

    @Query("SELECT * FROM notifications WHERE id = :id")
    fun getById(id: Long): Flow<NotificationEntity?>

    @Query("SELECT COUNT(*) FROM notifications")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT package_name) FROM notifications")
    fun getUniqueAppCount(): Flow<Int>

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()

    @Query("DELETE FROM notifications WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query(
        """
        UPDATE notifications
        SET was_removed = 1, removed_timestamp = :removedAt
        WHERE sbn_key = :sbnKey AND was_removed = 0
        """
    )
    suspend fun markAsRemoved(sbnKey: String, removedAt: Long)

    @Query(
        """
        SELECT package_name, app_label, COUNT(*) as count
        FROM notifications
        GROUP BY package_name
        ORDER BY count DESC
        """
    )
    fun getNotificationCountsByApp(): Flow<List<AppNotificationCount>>

    data class AppInfo(
        val package_name: String,
        val app_label: String
    )

    data class AppNotificationCount(
        val package_name: String,
        val app_label: String,
        val count: Int
    )
}
