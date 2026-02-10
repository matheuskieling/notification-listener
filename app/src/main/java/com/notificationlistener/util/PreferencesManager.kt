package com.notificationlistener.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val AUTO_DELETE_DAYS = intPreferencesKey("auto_delete_days")
    }

    val autoDeleteDays: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[AUTO_DELETE_DAYS] ?: 0
    }

    suspend fun setAutoDeleteDays(days: Int) {
        context.dataStore.edit { prefs ->
            prefs[AUTO_DELETE_DAYS] = days
        }
    }
}
