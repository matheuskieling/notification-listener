package com.notificationlistener.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlistener.data.repository.NotificationRepository
import com.notificationlistener.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: NotificationRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val totalCount: StateFlow<Int> = repository.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val uniqueAppCount: StateFlow<Int> = repository.getUniqueAppCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val autoDeleteDays: StateFlow<Int> = preferencesManager.autoDeleteDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun setAutoDeleteDays(days: Int) {
        viewModelScope.launch {
            preferencesManager.setAutoDeleteDays(days)
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
