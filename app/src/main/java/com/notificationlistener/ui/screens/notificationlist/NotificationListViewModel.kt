package com.notificationlistener.ui.screens.notificationlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notificationlistener.data.local.NotificationDao
import com.notificationlistener.data.model.NotificationEntity
import com.notificationlistener.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationListViewModel @Inject constructor(
    private val repository: NotificationRepository
) : ViewModel() {

    val searchQuery = MutableStateFlow("")
    val selectedPackage = MutableStateFlow<String?>(null)

    val apps: StateFlow<List<NotificationDao.AppInfo>> = repository.getDistinctApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<NotificationEntity>> =
        combine(
            searchQuery.debounce(300),
            selectedPackage
        ) { query, pkg -> Pair(query, pkg) }
            .flatMapLatest { (query, pkg) ->
                when {
                    query.isNotBlank() && pkg != null -> repository.searchByPackage(query, pkg)
                    query.isNotBlank() -> repository.search(query)
                    pkg != null -> repository.getByPackage(pkg)
                    else -> repository.getAll()
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onPackageSelected(packageName: String?) {
        selectedPackage.value = packageName
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}
