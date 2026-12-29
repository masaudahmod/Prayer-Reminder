package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BangladeshLocations
import com.example.data.CalculationMethodOption
import com.example.data.DailyPrayerState
import com.example.data.DigitFormat
import com.example.data.DistrictLocation
import com.example.data.MadhabOption
import com.example.data.PrayerEngine
import com.example.data.PrayerType
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.example.data.UserSettings
import com.example.location.LocationHelper
import com.example.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrayerUiState(
    val settings: UserSettings = UserSettings(),
    val prayerState: DailyPrayerState = PrayerEngine.calculate(UserSettings()),
    val isLocating: Boolean = false,
    val showLocationSheet: Boolean = false,
    val isLoaded: Boolean = false,
)

class PrayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application)
    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())

    private val _uiState = MutableStateFlow(PrayerUiState())
    val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            while (true) {
                nowMillisFlow.value = System.currentTimeMillis()
                delay(1_000L)
            }
        }

        viewModelScope.launch {
            combine(repository.settingsFlow, nowMillisFlow) { settings, now ->
                settings to now
            }.collect { (settings, now) ->
                val computed = PrayerEngine.calculate(settings, now)
                _uiState.update { current ->
                    current.copy(
                        settings = settings,
                        prayerState = computed,
                        isLoaded = true,
                    )
                }
            }
        }
    }

    fun openLocationSheet() {
        _uiState.update { it.copy(showLocationSheet = true) }
    }

    fun closeLocationSheet() {
        _uiState.update { it.copy(showLocationSheet = false) }
    }

    fun selectDistrict(district: DistrictLocation) {
        viewModelScope.launch {
            repository.setLocation(
                nameBn = district.nameBn,
                nameEn = district.nameEn,
                divisionBn = district.divisionBn,
                latitude = district.latitude,
                longitude = district.longitude,
                isGps = false,
            )
            _uiState.update { it.copy(showLocationSheet = false) }
            syncAlarmsLater()
            _messages.tryEmit("অবস্থান পরিবর্তন হয়েছে: ${district.nameBn}")
        }
    }

    fun detectGpsLocation() {
        if (_uiState.value.isLocating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true) }
            val fix = LocationHelper.fetchCurrentLocation(getApplication())
            if (fix != null) {
                val nearest = BangladeshLocations.findNearest(fix.latitude, fix.longitude)
                val nameBn = nearest?.nameBn ?: "বর্তমান অবস্থান"
                val nameEn = nearest?.nameEn ?: "Current GPS Location"
                val divBn = nearest?.divisionBn ?: String.format(
                    java.util.Locale.US,
                    "%.3f°N, %.3f°E",
                    fix.latitude,
                    fix.longitude,
                )
                repository.setLocation(
                    nameBn = nameBn,
                    nameEn = nameEn,
                    divisionBn = divBn,
                    latitude = fix.latitude,
                    longitude = fix.longitude,
                    isGps = true,
                )
                _uiState.update { it.copy(isLocating = false, showLocationSheet = false) }
                syncAlarmsLater()
                _messages.tryEmit("GPS অবস্থান সেট হয়েছে: $nameBn")
            } else {
                _uiState.update { it.copy(isLocating = false) }
                _messages.tryEmit("GPS অবস্থান পাওয়া যায়নি। অনুগ্রহ করে জেলা নির্বাচন করুন।")
            }
        }
    }

    fun setMadhab(madhab: MadhabOption) {
        viewModelScope.launch {
            repository.setMadhab(madhab)
            syncAlarmsLater()
        }
    }

    fun setMethod(method: CalculationMethodOption) {
        viewModelScope.launch {
            repository.setMethod(method)
            syncAlarmsLater()
        }
    }

    fun setDigitFormat(format: DigitFormat) {
        viewModelScope.launch {
            repository.setDigitFormat(format)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun adjustPrayerMinutes(prayer: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = _uiState.value.settings.adjustments[prayer] ?: 0
            val updated = (current + delta).coerceIn(-15, 15)
            repository.setAdjustment(prayer, updated)
            syncAlarmsLater()
        }
    }

    fun toggleNotification(prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotification(prayer, enabled)
            val updatedSettings = _uiState.value.settings.copy(
                notifications = _uiState.value.settings.notifications.toMutableMap().apply {
                    put(prayer, enabled)
                },
            )
            PrayerNotificationScheduler.syncAlarms(getApplication(), updatedSettings)
            val statusText = if (enabled) "চালু করা হয়েছে" else "বন্ধ করা হয়েছে"
            _messages.tryEmit("${prayer.nameBn} ওয়াক্তের অ্যালার্ট $statusText")
        }
    }

    fun resetAllDefaults() {
        viewModelScope.launch {
            repository.resetDefaults()
            PrayerNotificationScheduler.syncAlarms(getApplication(), UserSettings())
            _messages.tryEmit("সকল সেটিংস ডিফল্ট অবস্থায় ফিরিয়ে আনা হয়েছে")
        }
    }

    private fun syncAlarmsLater() {
        viewModelScope.launch {
            delay(150L)
            PrayerNotificationScheduler.syncAlarms(getApplication(), _uiState.value.settings)
        }
    }
}
