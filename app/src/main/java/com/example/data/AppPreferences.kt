package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Madhab
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "prayer_settings")

enum class PrayerType(
    val key: String,
    val nameBn: String,
    val nameEn: String,
) {
    FAJR("fajr", "ফজর", "Fajr"),
    DHUHR("dhuhr", "যোহর", "Dhuhr"),
    ASR("asr", "আসর", "Asr"),
    MAGHRIB("maghrib", "মাগরিব", "Maghrib"),
    ISHA("isha", "এশা", "Isha");

    companion object {
        fun fromKey(key: String): PrayerType = entries.firstOrNull { it.key == key } ?: FAJR
    }
}

enum class MadhabOption(
    val labelBn: String,
    val descriptionBn: String,
    val adhanMadhab: Madhab,
) {
    HANAFI("হানাফি", "বাংলাদেশের প্রচলিত নিয়ম (আসর দেরিতে)", Madhab.HANAFI),
    SHAFI("শাফেয়ী", "হাম্বলি ও মালেকি সহ (আসর আগে)", Madhab.SHAFI);

    companion object {
        fun fromName(name: String?): MadhabOption =
            entries.firstOrNull { it.name == name } ?: HANAFI
    }
}

enum class CalculationMethodOption(
    val labelBn: String,
    val subtitleBn: String,
    val adhanMethod: CalculationMethod,
) {
    KARACHI(
        "করাচি (ইসলামিক ফাউন্ডেশন স্টাইল)",
        "ফজর ১৮° · এশা ১৮° (বাংলাদেশের জন্য মানসম্মত)",
        CalculationMethod.KARACHI,
    ),
    MUSLIM_WORLD_LEAGUE(
        "মুসলিম ওয়ার্ল্ড লিগ",
        "ফজর ১৮° · এশা ১৭°",
        CalculationMethod.MUSLIM_WORLD_LEAGUE,
    ),
    EGYPTIAN(
        "মিশরীয় জরিপ কর্তৃপক্ষ",
        "ফজর ১৯.৫° · এশা ১৭.৫°",
        CalculationMethod.EGYPTIAN,
    ),
    UMM_AL_QURA(
        "উম্মুল কুরা (মক্কা)",
        "ফজর ১৮.৫° · এশা ৯০ মি. পরে",
        CalculationMethod.UMM_AL_QURA,
    ),
    NORTH_AMERICA(
        "আইএসএনএ (উত্তর আমেরিকা)",
        "ফজর ১৫° · এশা ১৫°",
        CalculationMethod.NORTH_AMERICA,
    );

    companion object {
        fun fromName(name: String?): CalculationMethodOption =
            entries.firstOrNull { it.name == name } ?: KARACHI
    }
}

enum class DigitFormat(val labelBn: String, val sample: String) {
    BANGLA("বাংলা সংখ্যা", "১২:৩০"),
    ENGLISH("ইংরেজি সংখ্যা", "12:30");

    companion object {
        fun fromName(name: String?): DigitFormat =
            entries.firstOrNull { it.name == name } ?: BANGLA
    }
}

enum class ThemeMode(val labelBn: String) {
    LIGHT("লাইট"),
    DARK("ডার্ক"),
    SYSTEM("সিস্টেম");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: LIGHT
    }
}

data class UserSettings(
    val locationNameBn: String = BangladeshLocations.DEFAULT.nameBn,
    val locationNameEn: String = BangladeshLocations.DEFAULT.nameEn,
    val divisionBn: String = BangladeshLocations.DEFAULT.divisionBn,
    val latitude: Double = BangladeshLocations.DEFAULT.latitude,
    val longitude: Double = BangladeshLocations.DEFAULT.longitude,
    val isGpsLocation: Boolean = false,
    val madhab: MadhabOption = MadhabOption.HANAFI,
    val method: CalculationMethodOption = CalculationMethodOption.KARACHI,
    val digitFormat: DigitFormat = DigitFormat.BANGLA,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val adjustments: Map<PrayerType, Int> = PrayerType.entries.associateWith { 0 },
    val notifications: Map<PrayerType, Boolean> = PrayerType.entries.associateWith { false },
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LOCATION_NAME_BN = stringPreferencesKey("location_name_bn")
        val LOCATION_NAME_EN = stringPreferencesKey("location_name_en")
        val DIVISION_BN = stringPreferencesKey("division_bn")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val IS_GPS = booleanPreferencesKey("is_gps")
        val MADHAB = stringPreferencesKey("madhab")
        val METHOD = stringPreferencesKey("method")
        val DIGIT_FORMAT = stringPreferencesKey("digit_format")
        val THEME_MODE = stringPreferencesKey("theme_mode")

        fun adjustmentKey(prayer: PrayerType) = intPreferencesKey("adj_${prayer.key}")
        fun notificationKey(prayer: PrayerType) = booleanPreferencesKey("notif_${prayer.key}")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val default = UserSettings()
        UserSettings(
            locationNameBn = prefs[Keys.LOCATION_NAME_BN] ?: default.locationNameBn,
            locationNameEn = prefs[Keys.LOCATION_NAME_EN] ?: default.locationNameEn,
            divisionBn = prefs[Keys.DIVISION_BN] ?: default.divisionBn,
            latitude = prefs[Keys.LATITUDE] ?: default.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: default.longitude,
            isGpsLocation = prefs[Keys.IS_GPS] ?: default.isGpsLocation,
            madhab = MadhabOption.fromName(prefs[Keys.MADHAB]),
            method = CalculationMethodOption.fromName(prefs[Keys.METHOD]),
            digitFormat = DigitFormat.fromName(prefs[Keys.DIGIT_FORMAT]),
            themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
            adjustments = PrayerType.entries.associateWith { prayer ->
                (prefs[Keys.adjustmentKey(prayer)] ?: 0).coerceIn(-15, 15)
            },
            notifications = PrayerType.entries.associateWith { prayer ->
                prefs[Keys.notificationKey(prayer)] ?: false
            },
        )
    }

    suspend fun setLocation(
        nameBn: String,
        nameEn: String,
        divisionBn: String,
        latitude: Double,
        longitude: Double,
        isGps: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCATION_NAME_BN] = nameBn
            prefs[Keys.LOCATION_NAME_EN] = nameEn
            prefs[Keys.DIVISION_BN] = divisionBn
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.IS_GPS] = isGps
        }
    }

    suspend fun setMadhab(madhab: MadhabOption) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.name }
    }

    suspend fun setMethod(method: CalculationMethodOption) {
        context.dataStore.edit { it[Keys.METHOD] = method.name }
    }

    suspend fun setDigitFormat(format: DigitFormat) {
        context.dataStore.edit { it[Keys.DIGIT_FORMAT] = format.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAdjustment(prayer: PrayerType, minutes: Int) {
        context.dataStore.edit { it[Keys.adjustmentKey(prayer)] = minutes.coerceIn(-15, 15) }
    }

    suspend fun setNotification(prayer: PrayerType, enabled: Boolean) {
        context.dataStore.edit { it[Keys.notificationKey(prayer)] = enabled }
    }

    suspend fun resetDefaults() {
        context.dataStore.edit { it.clear() }
    }
}
