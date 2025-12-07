package com.example.mobile_dev_project.data.tts

sealed class TtsState {
    object Idle : TtsState()
    object Preparing : TtsState()
    data class Playing(
        val chapterId: Int,
        val offset: Int
    ) : TtsState()
    data class Paused(
        val chapterId: Int,
        val offset: Int
    ) : TtsState()
    object Stopped : TtsState()
    data class Error(val message: String) : TtsState()
}

data class TtsHighlight(
    val chapterId: Int,
    val startIndex: Int,
    val endIndex: Int
)




