package com.example.jesusquoteapp1.presentation.screens.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import com.example.jesusquoteapp1.utils.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: VerseRepository
) : ViewModel() {

    val streak: StateFlow<Int> = repository.getStreak()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val isDarkMode: StateFlow<Boolean> = repository.isDarkMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val language: StateFlow<String> = repository.getLanguage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val notificationsEnabled: StateFlow<Boolean> = repository.getNotificationsEnabled()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationHour: StateFlow<Int> = repository.getNotificationHour()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 8)

    val notificationMinute: StateFlow<Int> = repository.getNotificationMinute()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { repository.setLanguage(code) }
    }

    fun setNotifications(enabled: Boolean, context: Context) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            if (enabled) {
                val h = notificationHour.value
                val m = notificationMinute.value
                NotificationHelper.scheduleDailyReminder(context, h, m)
            } else {
                NotificationHelper.cancelReminder(context)
            }
        }
    }

    /** Called when the user picks a new time from the TimePickerDialog. */
    fun setNotificationTime(hour: Int, minute: Int, context: Context) {
        viewModelScope.launch {
            repository.setNotificationHour(hour)
            repository.setNotificationMinute(minute)
            // Re-schedule immediately if notifications are on
            if (notificationsEnabled.value) {
                NotificationHelper.scheduleDailyReminder(context, hour, minute)
            }
        }
    }
}