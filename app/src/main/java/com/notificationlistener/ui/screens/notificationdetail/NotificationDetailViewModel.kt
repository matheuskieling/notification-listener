package com.notificationlistener.ui.screens.notificationdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlistener.data.model.NotificationEntity
import com.notificationlistener.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NotificationRepository
) : ViewModel() {

    private val notificationId: Long = savedStateHandle["notificationId"] ?: -1L

    val notification: StateFlow<NotificationEntity?> = repository.getById(notificationId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteById(notificationId)
            onDeleted()
        }
    }
}
