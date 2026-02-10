package com.notificationlistener.service

import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.os.Bundle
import android.service.notification.StatusBarNotification
import com.google.gson.Gson
import com.notificationlistener.data.model.NotificationAction
import com.notificationlistener.data.model.NotificationEntity
import java.io.ByteArrayOutputStream
import java.util.concurrent.ConcurrentHashMap

class NotificationExtractor(private val context: Context) {

    private val gson = Gson()
    private val appLabelCache = ConcurrentHashMap<String, String>()
    private val appIconCache = ConcurrentHashMap<String, ByteArray?>()

    fun extract(sbn: StatusBarNotification): NotificationEntity {
        val notification = sbn.notification
        val extras = notification.extras

        return NotificationEntity(
            sbnKey = sbn.key,
            packageName = sbn.packageName,
            appLabel = getAppLabel(sbn.packageName),
            title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
            text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
            bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString(),
            subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString(),
            summaryText = extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)?.toString(),
            timestamp = sbn.postTime,
            category = notification.category,
            notificationId = sbn.id,
            tag = sbn.tag,
            isOngoing = notification.flags and Notification.FLAG_ONGOING_EVENT != 0,
            isClearable = sbn.isClearable,
            isGroupSummary = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0,
            groupKey = sbn.groupKey,
            channelId = notification.channelId,
            actionsJson = extractActions(notification),
            extrasJson = extractExtras(extras),
            appIcon = getAppIcon(sbn.packageName),
            largeIcon = extractLargeIcon(notification),
            picture = extractPicture(extras),
            template = extras.getString(Notification.EXTRA_TEMPLATE)
        )
    }

    private fun getAppLabel(packageName: String): String {
        return appLabelCache.getOrPut(packageName) {
            try {
                val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
                context.packageManager.getApplicationLabel(appInfo).toString()
            } catch (_: PackageManager.NameNotFoundException) {
                packageName
            }
        }
    }

    private fun getAppIcon(packageName: String): ByteArray? {
        return appIconCache.getOrPut(packageName) {
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                drawableToBytes(drawable, 64)
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    private fun extractLargeIcon(notification: Notification): ByteArray? {
        return try {
            val icon: Icon? = notification.getLargeIcon()
            if (icon != null) {
                val drawable = icon.loadDrawable(context) ?: return null
                drawableToBytes(drawable, 128)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun extractPicture(extras: Bundle): ByteArray? {
        return try {
            @Suppress("DEPRECATION")
            val bitmap = extras.getParcelable<Bitmap>(Notification.EXTRA_PICTURE) ?: return null
            bitmapToBytes(bitmap, 256)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractActions(notification: Notification): String? {
        val actions = notification.actions ?: return null
        if (actions.isEmpty()) return null
        val list = actions.map { action ->
            NotificationAction(
                title = action.title?.toString() ?: "",
                isReply = action.remoteInputs?.isNotEmpty() == true
            )
        }
        return gson.toJson(list)
    }

    private fun extractExtras(extras: Bundle): String? {
        val map = mutableMapOf<String, String>()
        for (key in extras.keySet()) {
            // Skip binary/complex keys
            if (key.contains("icon", ignoreCase = true) ||
                key.contains("bitmap", ignoreCase = true) ||
                key.contains("picture", ignoreCase = true) ||
                key == "android.appInfo"
            ) continue

            val value = extras.get(key)
            when (value) {
                is String, is Number, is Boolean -> map[key] = value.toString()
                is CharSequence -> map[key] = value.toString()
                is Array<*> -> {
                    val strings = value.filterIsInstance<CharSequence>()
                    if (strings.isNotEmpty()) {
                        map[key] = strings.joinToString(", ")
                    }
                }
                null -> {} // skip
                else -> {} // skip complex types
            }
        }
        if (map.isEmpty()) return null
        return gson.toJson(map)
    }

    private fun drawableToBytes(drawable: Drawable, maxSize: Int): ByteArray? {
        val bitmap = drawableToBitmap(drawable, maxSize) ?: return null
        return bitmapToBytes(bitmap, maxSize)
    }

    private fun drawableToBitmap(drawable: Drawable, maxSize: Int): Bitmap? {
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                scaleBitmap(drawable.bitmap, maxSize)
            } else {
                val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else maxSize
                val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else maxSize
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                scaleBitmap(bitmap, maxSize)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun bitmapToBytes(bitmap: Bitmap, maxSize: Int): ByteArray? {
        return try {
            val scaled = scaleBitmap(bitmap, maxSize)
            val stream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.PNG, 100, stream)
            val bytes = stream.toByteArray()
            stream.close()
            if (scaled !== bitmap) scaled.recycle()
            bytes
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        if (bitmap.width <= maxSize && bitmap.height <= maxSize) return bitmap
        val ratio = minOf(maxSize.toFloat() / bitmap.width, maxSize.toFloat() / bitmap.height)
        val width = (bitmap.width * ratio).toInt()
        val height = (bitmap.height * ratio).toInt()
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }
}
