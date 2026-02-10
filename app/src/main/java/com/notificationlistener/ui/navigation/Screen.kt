package com.notificationlistener.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object NotificationList

@Serializable
data class NotificationDetail(val notificationId: Long)

@Serializable
object Charts

@Serializable
object Settings
