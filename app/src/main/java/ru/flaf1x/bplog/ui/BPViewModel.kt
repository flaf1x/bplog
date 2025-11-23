package ru.flaf1x.bplog.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.flaf1x.bplog.data.BPDao
import ru.flaf1x.bplog.data.BPEntry
import ru.flaf1x.bplog.data.SettingsRepository
import ru.flaf1x.bplog.util.NotificationHelper
import java.time.LocalDateTime

data class BPAverages(
    val avgSystolic: Int = 0,
    val avgDiastolic: Int = 0,
    val avgPulse: Int = 0
)

class BPViewModel(
    private val bpDao: BPDao,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {
    val allEntries: StateFlow<List<BPEntry>> = bpDao.getAllEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val confirmDelete: StateFlow<Boolean> = settingsRepository.confirmDelete
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val notificationsEnabled: StateFlow<Boolean> = settingsRepository.notificationsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val notificationTime: StateFlow<Pair<Int, Int>> = settingsRepository.notificationTime
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 9 to 0
        )

    val morningReminder: StateFlow<Triple<Boolean, Int, Int>> = settingsRepository.morningReminder
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Triple(false, 9, 0)
        )

    val dayReminder: StateFlow<Triple<Boolean, Int, Int>> = settingsRepository.dayReminder
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Triple(false, 14, 0)
        )

    val eveningReminder: StateFlow<Triple<Boolean, Int, Int>> = settingsRepository.eveningReminder
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Triple(false, 20, 0)
        )

    val useSimpleLabels: StateFlow<Boolean> = settingsRepository.useSimpleLabels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val recentAverages: StateFlow<BPAverages> = allEntries.map { entries ->
        if (entries.isEmpty()) return@map BPAverages()
        
        // Filter for last 7 days
        val now = LocalDateTime.now()
        val recentEntries = entries.filter { 
            try {
                val date = LocalDateTime.parse(it.timestamp)
                date.isAfter(now.minusDays(7))
            } catch (e: Exception) {
                false
            }
        }

        if (recentEntries.isEmpty()) return@map BPAverages()

        BPAverages(
            avgSystolic = recentEntries.map { it.systolic }.average().toInt(),
            avgDiastolic = recentEntries.map { it.diastolic }.average().toInt(),
            avgPulse = recentEntries.map { it.pulse }.average().toInt()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BPAverages()
    )

    fun addEntry(systolic: Int, diastolic: Int, pulse: Int, note: String, timestamp: String, period: String) {
        viewModelScope.launch {
            bpDao.insertEntry(
                BPEntry(
                    systolic = systolic,
                    diastolic = diastolic,
                    pulse = pulse,
                    note = note,
                    timestamp = timestamp,
                    period = period
                )
            )
        }
    }

    fun updateEntry(id: Int, systolic: Int, diastolic: Int, pulse: Int, note: String, timestamp: String, period: String) {
        viewModelScope.launch {
            bpDao.updateEntry(
                BPEntry(
                    id = id,
                    systolic = systolic,
                    diastolic = diastolic,
                    pulse = pulse,
                    note = note,
                    timestamp = timestamp,
                    period = period
                )
            )
        }
    }

    fun deleteEntry(entry: BPEntry) {
        viewModelScope.launch {
            bpDao.deleteEntry(entry)
        }
    }

    fun setConfirmDelete(confirm: Boolean) {
        viewModelScope.launch {
            settingsRepository.setConfirmDelete(confirm)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
            if (enabled) {
                val (hour, minute) = notificationTime.value
                notificationHelper.scheduleDailyReminder(1001, hour, minute)
            } else {
                notificationHelper.cancelReminder(1001)
            }
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setNotificationTime(hour, minute)
            if (notificationsEnabled.value) {
                notificationHelper.scheduleDailyReminder(1001, hour, minute) // Legacy ID
            }
        }
    }

    fun setMorningReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setMorningReminder(enabled, hour, minute)
            if (enabled) {
                notificationHelper.scheduleDailyReminder(1, hour, minute)
            } else {
                notificationHelper.cancelReminder(1)
            }
        }
    }

    fun setDayReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDayReminder(enabled, hour, minute)
            if (enabled) {
                notificationHelper.scheduleDailyReminder(2, hour, minute)
            } else {
                notificationHelper.cancelReminder(2)
            }
        }
    }

    fun setEveningReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setEveningReminder(enabled, hour, minute)
            if (enabled) {
                notificationHelper.scheduleDailyReminder(3, hour, minute)
            } else {
                notificationHelper.cancelReminder(3)
            }
        }
    }

    fun setUseSimpleLabels(useSimple: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseSimpleLabels(useSimple)
        }
    }
    
    fun getEntryById(id: Int): BPEntry? {
        return allEntries.value.find { it.id == id }
    }
}
