package com.example.data.quran

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.quranDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_settings")

class QuranPreferencesRepository(private val context: Context) {

    private object Keys {
        val READING_MODE = stringPreferencesKey("reading_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val BANGLA_FONT_SIZE = floatPreferencesKey("bangla_font_size")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_SURAH_BN = stringPreferencesKey("last_read_surah_bn")
        val LAST_READ_SURAH_EN = stringPreferencesKey("last_read_surah_en")
        val LAST_READ_SURAH_AR = stringPreferencesKey("last_read_surah_ar")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_TOTAL = intPreferencesKey("last_read_total")
    }

    val settingsFlow: Flow<QuranReaderSettings> = context.quranDataStore.data.map { prefs ->
        val surahNum = prefs[Keys.LAST_READ_SURAH]
        val ayahNum = prefs[Keys.LAST_READ_AYAH]
        val lastRead = if (surahNum != null && ayahNum != null && surahNum in 1..114) {
            LastReadBookmark(
                surahNumber = surahNum,
                surahNameBn = prefs[Keys.LAST_READ_SURAH_BN] ?: "",
                surahNameEn = prefs[Keys.LAST_READ_SURAH_EN] ?: "",
                surahNameAr = prefs[Keys.LAST_READ_SURAH_AR] ?: "",
                ayahNumber = ayahNum,
                totalAyahs = prefs[Keys.LAST_READ_TOTAL] ?: 0,
            )
        } else {
            null
        }
        QuranReaderSettings(
            readingMode = ReadingMode.fromName(prefs[Keys.READING_MODE]),
            arabicFontSizeSp = (prefs[Keys.ARABIC_FONT_SIZE] ?: 26f).coerceIn(18f, 40f),
            banglaFontSizeSp = (prefs[Keys.BANGLA_FONT_SIZE] ?: 16f).coerceIn(12f, 26f),
            lastRead = lastRead,
        )
    }

    suspend fun setReadingMode(mode: ReadingMode) {
        context.quranDataStore.edit { it[Keys.READING_MODE] = mode.name }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.quranDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
    }

    suspend fun setBanglaFontSize(sizeSp: Float) {
        context.quranDataStore.edit { it[Keys.BANGLA_FONT_SIZE] = sizeSp.coerceIn(12f, 26f) }
    }

    suspend fun saveLastRead(bookmark: LastReadBookmark) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH] = bookmark.surahNumber
            prefs[Keys.LAST_READ_SURAH_BN] = bookmark.surahNameBn
            prefs[Keys.LAST_READ_SURAH_EN] = bookmark.surahNameEn
            prefs[Keys.LAST_READ_SURAH_AR] = bookmark.surahNameAr
            prefs[Keys.LAST_READ_AYAH] = bookmark.ayahNumber
            prefs[Keys.LAST_READ_TOTAL] = bookmark.totalAyahs
        }
    }
}
