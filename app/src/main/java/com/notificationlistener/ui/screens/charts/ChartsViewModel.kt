package com.notificationlistener.ui.screens.charts

import androidx.lifecycle.ViewModel
import com.notificationlistener.data.local.NotificationDao.AppNotificationCount
import com.notificationlistener.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ChartsViewModel @Inject constructor(
    repository: NotificationRepository
) : ViewModel() {

    val appCounts: Flow<List<AppNotificationCount>> = repository.getNotificationCountsByApp()
}
