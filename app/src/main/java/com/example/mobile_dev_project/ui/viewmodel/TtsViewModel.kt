package com.example.mobile_dev_project.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.tts.TtsHighlight
import com.example.mobile_dev_project.data.tts.TtsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class TtsViewModel @Inject constructor(
    private val ttsRepository: TtsRepository
) : ViewModel() {

    val ttsState: StateFlow<TtsState> = ttsRepository.ttsState
    val speechRate: StateFlow<Float> = ttsRepository.speechRate
    val pitch: StateFlow<Float> = ttsRepository.pitch
    val highlight: StateFlow<TtsHighlight?> = ttsRepository.highlight

    fun prepare(chapterId: Int, initialOffset: Int = 0) {
        ttsRepository.prepareChapter(chapterId, initialOffset)
    }

    fun play() = ttsRepository.play()
    fun pause() = ttsRepository.pause()
    fun stop() = ttsRepository.stop()
    fun seek(offset: Int) = ttsRepository.seekTo(offset)

    fun setRate(rate: Float) = ttsRepository.setSpeechRate(rate)
    fun setPitch(pitch: Float) = ttsRepository.setPitch(pitch)
}




