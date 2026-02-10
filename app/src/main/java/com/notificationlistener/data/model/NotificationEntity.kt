package com.notificationlistener.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    indices = [
        Index("package_name"),
        Index("timestamp"),
        Index("package_name", "timestamp"),
        Index("title")
    ]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "sbn_key")
    val sbnKey: String,

    @ColumnInfo(name = "package_name")
    val packageName: String,

    @ColumnInfo(name = "app_label")
    val appLabel: String,

    val title: String? = null,

    val text: String? = null,

    @ColumnInfo(name = "big_text")
    val bigText: String? = null,

    @ColumnInfo(name = "sub_text")
    val subText: String? = null,

    @ColumnInfo(name = "summary_text")
    val summaryText: String? = null,

    val timestamp: Long,

    val category: String? = null,

    @ColumnInfo(name = "notification_id")
    val notificationId: Int,

    val tag: String? = null,

    @ColumnInfo(name = "is_ongoing")
    val isOngoing: Boolean = false,

    @ColumnInfo(name = "is_clearable")
    val isClearable: Boolean = true,

    @ColumnInfo(name = "is_group_summary")
    val isGroupSummary: Boolean = false,

    @ColumnInfo(name = "group_key")
    val groupKey: String? = null,

    @ColumnInfo(name = "channel_id")
    val channelId: String? = null,

    @ColumnInfo(name = "actions_json")
    val actionsJson: String? = null,

    @ColumnInfo(name = "extras_json")
    val extrasJson: String? = null,

    @ColumnInfo(name = "app_icon", typeAffinity = ColumnInfo.BLOB)
    val appIcon: ByteArray? = null,

    @ColumnInfo(name = "large_icon", typeAffinity = ColumnInfo.BLOB)
    val largeIcon: ByteArray? = null,

    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    val picture: ByteArray? = null,

    val template: String? = null,

    @ColumnInfo(name = "was_removed")
    val wasRemoved: Boolean = false,

    @ColumnInfo(name = "removed_timestamp")
    val removedTimestamp: Long? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NotificationEntity) return false
        return id == other.id && sbnKey == other.sbnKey
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + sbnKey.hashCode()
        return result
    }
}
