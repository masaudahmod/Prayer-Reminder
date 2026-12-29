package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AmalPreferencesRepository
import com.example.data.TasbihState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AmalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AmalPreferencesRepository(application)

    val tasbihState: StateFlow<TasbihState> = repository.tasbihFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TasbihState(),
    )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun incrementTasbih() {
        viewModelScope.launch {
            val reached = repository.increment()
            if (reached) {
                val target = tasbihState.value.targetCount
                _messages.tryEmit("মাশাআল্লাহ! $target বার পূর্ণ হয়েছে।")
            }
        }
    }

    fun selectDhikr(dhikrId: String) {
        viewModelScope.launch { repository.selectDhikr(dhikrId) }
    }

    fun setTarget(target: Int) {
        viewModelScope.launch { repository.setTarget(target) }
    }

    fun resetCurrentCount() {
        viewModelScope.launch {
            repository.resetCurrentCount()
            _messages.tryEmit("তাসবিহ গণনা শূন্য করা হয়েছে")
        }
    }

    fun notifyMessage(message: String) {
        _messages.tryEmit(message)
    }
}
