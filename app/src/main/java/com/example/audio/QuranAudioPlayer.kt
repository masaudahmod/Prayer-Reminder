package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.quran.AyahItem
import com.example.data.quran.SurahSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AudioPlaybackState(
    val isVisible: Boolean = false,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val surahNumber: Int = 0,
    val surahNameBn: String = "",
    val ayahNumber: Int = 0,
    val totalAyahs: Int = 0,
    val isFullSurahMode: Boolean = false,
    val errorMessage: String? = null,
)

class QuranAudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var currentQueue: List<AyahItem> = emptyList()
    private var currentIndex: Int = -1
    private var currentSurah: SurahSummary? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playSingleAyah(surah: SurahSummary, ayah: AyahItem) {
        currentSurah = surah
        currentQueue = listOf(ayah)
        currentIndex = 0
        startCurrentTrack(isFullSurah = false)
    }

    fun playFullSurah(surah: SurahSummary, ayahs: List<AyahItem>, startFromAyahNumber: Int = 1) {
        if (ayahs.isEmpty()) return
        currentSurah = surah
        currentQueue = ayahs
        currentIndex = ayahs.indexOfFirst { it.numberInSurah == startFromAyahNumber }.coerceAtLeast(0)
        startCurrentTrack(isFullSurah = true)
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        val current = _state.value
        if (current.isBuffering) return

        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
            }
        }
    }

    fun playNext() {
        if (currentIndex + 1 < currentQueue.size) {
            currentIndex++
            startCurrentTrack(isFullSurah = _state.value.isFullSurahMode)
        }
    }

    fun stopAndClose() {
        releasePlayer()
        currentQueue = emptyList()
        currentIndex = -1
        currentSurah = null
        _state.value = AudioPlaybackState()
    }

    fun release() {
        releasePlayer()
    }

    private fun startCurrentTrack(isFullSurah: Boolean) {
        val surah = currentSurah ?: return
        val ayah = currentQueue.getOrNull(currentIndex) ?: return

        releasePlayer()
        _state.value = AudioPlaybackState(
            isVisible = true,
            isBuffering = true,
            isPlaying = false,
            surahNumber = surah.number,
            surahNameBn = surah.banglaName,
            ayahNumber = ayah.numberInSurah,
            totalAyahs = surah.numberOfAyahs,
            isFullSurahMode = isFullSurah,
            errorMessage = null,
        )

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            setOnPreparedListener { mp ->
                mp.start()
                _state.update { it.copy(isBuffering = false, isPlaying = true, errorMessage = null) }
            }
            setOnCompletionListener {
                if (isFullSurah && currentIndex + 1 < currentQueue.size) {
                    currentIndex++
                    startCurrentTrack(isFullSurah = true)
                } else {
                    _state.update { it.copy(isPlaying = false, isBuffering = false) }
                }
            }
            setOnErrorListener { _, _, _ ->
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "অডিও লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                    )
                }
                true
            }
        }

        mediaPlayer = player
        runCatching {
            player.setDataSource(ayah.audioUrl)
            player.prepareAsync()
        }.onFailure {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "অডিও প্লেয়ার চালু করা যায়নি।",
                )
            }
        }
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.reset()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
