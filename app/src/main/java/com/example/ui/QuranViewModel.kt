package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.quran.AyahItem
import com.example.data.quran.LastReadBookmark
import com.example.data.quran.QuranPreferencesRepository
import com.example.data.quran.QuranReaderSettings
import com.example.data.quran.QuranRepository
import com.example.data.quran.ReadingMode
import com.example.data.quran.SurahDetail
import com.example.data.quran.SurahSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuranUiState(
    val isLoadingList: Boolean = false,
    val surahs: List<SurahSummary> = emptyList(),
    val listError: String? = null,
    val searchQuery: String = "",
    val cachedSurahNumbers: Set<Int> = emptySet(),
    val selectedSurahSummary: SurahSummary? = null,
    val isLoadingSurah: Boolean = false,
    val surahDetail: SurahDetail? = null,
    val surahError: String? = null,
    val initialScrollAyah: Int? = null,
    val readerSettings: QuranReaderSettings = QuranReaderSettings(),
    val audioState: AudioPlaybackState = AudioPlaybackState(),
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuranRepository(application)
    private val preferences = QuranPreferencesRepository(application)
    private val audioPlayer = QuranAudioPlayer()

    private val _uiState = MutableStateFlow(
        QuranUiState(cachedSurahNumbers = repository.getCachedSurahNumbers()),
    )
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var hasLoadedOnce = false

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect { readerSettings ->
                _uiState.update { it.copy(readerSettings = readerSettings) }
            }
        }
        viewModelScope.launch {
            audioPlayer.state.collect { audioState ->
                _uiState.update { it.copy(audioState = audioState) }
            }
        }
    }

    fun ensureSurahListLoaded() {
        if (hasLoadedOnce && _uiState.value.surahs.isNotEmpty()) {
            _uiState.update { it.copy(cachedSurahNumbers = repository.getCachedSurahNumbers()) }
            return
        }
        loadSurahList(forceRefresh = false)
    }

    fun loadSurahList(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true, listError = null) }
            repository.fetchSurahList(forceRefresh = forceRefresh)
                .onSuccess { (list, _) ->
                    hasLoadedOnce = true
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            surahs = list,
                            listError = null,
                            cachedSurahNumbers = repository.getCachedSurahNumbers(),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            listError = err.message ?: "সূরার তালিকা লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                        )
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openSurah(summary: SurahSummary, scrollToAyah: Int? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedSurahSummary = summary,
                    isLoadingSurah = true,
                    surahDetail = null,
                    surahError = null,
                    initialScrollAyah = scrollToAyah,
                )
            }
            repository.fetchSurahDetail(summary)
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahDetail = detail,
                            surahError = null,
                            cachedSurahNumbers = repository.getCachedSurahNumbers(),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahError = err.message ?: "সূরা লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                        )
                    }
                }
        }
    }

    fun retryOpenCurrentSurah() {
        val summary = _uiState.value.selectedSurahSummary ?: return
        openSurah(summary, scrollToAyah = _uiState.value.initialScrollAyah)
    }

    fun openLastReadBookmark() {
        val bookmark = _uiState.value.readerSettings.lastRead ?: return
        val match = _uiState.value.surahs.firstOrNull { it.number == bookmark.surahNumber }
        val summary = match ?: SurahSummary(
            number = bookmark.surahNumber,
            arabicName = bookmark.surahNameAr,
            englishName = bookmark.surahNameEn,
            englishTranslation = "",
            banglaName = bookmark.surahNameBn,
            banglaMeaning = "",
            revelationType = "Meccan",
            numberOfAyahs = bookmark.totalAyahs,
        )
        openSurah(summary, scrollToAyah = bookmark.ayahNumber)
    }

    fun clearInitialScrollAyah() {
        _uiState.update { it.copy(initialScrollAyah = null) }
    }

    fun closeReader() {
        _uiState.update {
            it.copy(
                selectedSurahSummary = null,
                surahDetail = null,
                surahError = null,
                isLoadingSurah = false,
                initialScrollAyah = null,
                cachedSurahNumbers = repository.getCachedSurahNumbers(),
            )
        }
    }

    fun setReadingMode(mode: ReadingMode) {
        viewModelScope.launch { preferences.setReadingMode(mode) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { preferences.setArabicFontSize(sizeSp) }
    }

    fun setBanglaFontSize(sizeSp: Float) {
        viewModelScope.launch { preferences.setBanglaFontSize(sizeSp) }
    }

    fun bookmarkAyah(surah: SurahSummary, ayah: AyahItem) {
        viewModelScope.launch {
            preferences.saveLastRead(
                LastReadBookmark(
                    surahNumber = surah.number,
                    surahNameBn = surah.banglaName,
                    surahNameEn = surah.englishName,
                    surahNameAr = surah.arabicName,
                    ayahNumber = ayah.numberInSurah,
                    totalAyahs = surah.numberOfAyahs,
                ),
            )
            _messages.tryEmit("সর্বশেষ পঠিত হিসেবে সেভ হয়েছে: ${surah.banglaName}, আয়াত ${ayah.numberInSurah}")
        }
    }

    fun notifyCopied(message: String) {
        _messages.tryEmit(message)
    }

    fun playSingleAyah(surah: SurahSummary, ayah: AyahItem) {
        audioPlayer.playSingleAyah(surah, ayah)
    }

    fun playFullSurah(surah: SurahSummary, ayahs: List<AyahItem>) {
        audioPlayer.playFullSurah(surah, ayahs)
    }

    fun toggleAudioPlayPause() {
        audioPlayer.togglePlayPause()
    }

    fun playNextAudioAyah() {
        audioPlayer.playNext()
    }

    fun closeAudioPlayer() {
        audioPlayer.stopAndClose()
    }

    override fun onCleared() {
        audioPlayer.release()
        super.onCleared()
    }
}
