package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.tts.TtsHighlight
import com.example.mobile_dev_project.data.tts.TtsState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TtsRepository @Inject constructor(
    private val context: Context,
    private val chapterRepository: ChapterRepository,
    private val defaultRate: Float = 1.0f,
    private val defaultPitch: Float = 1.0f
) {
    private val externalScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // StateFlows
    private val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState: StateFlow<TtsState> = _ttsState.asStateFlow()

    private val _speechRate = MutableStateFlow(defaultRate)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _pitch = MutableStateFlow(defaultPitch)
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _highlight = MutableStateFlow<TtsHighlight?>(null)
    val highlight: StateFlow<TtsHighlight?> = _highlight.asStateFlow()

    // Internal state
    private var textToSpeech: TextToSpeech? = null
    private var isEngineReady = false
    private var currentChapterId: Int? = null
    private var currentText: String = ""
    private var currentOffset: Int = 0
    private val chunkSize = 1200

    companion object {
        private const val TAG = "TtsRepository"
    }

    private suspend fun initEngineIfNeeded() {
        if (textToSpeech != null && isEngineReady) {
            Log.d(TAG, "TTS engine already initialized")
            return
        }

        Log.d(TAG, "Initializing TTS engine")
        _ttsState.value = TtsState.Preparing

        // TextToSpeech must be initialized on main thread
        withContext(Dispatchers.Main) {
            textToSpeech = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    Log.d(TAG, "TTS engine initialized successfully")
                    textToSpeech?.language = Locale.getDefault()
                    textToSpeech?.setSpeechRate(_speechRate.value)
                    textToSpeech?.setPitch(_pitch.value)
                    
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            Log.d(TAG, "TTS utterance started: $utteranceId")
                        }

                        // API 26+: gives us character ranges as the engine progresses.
                        // Use it to keep currentOffset in sync so pause can resume mid-chunk.
                        override fun onRangeStart(
                            utteranceId: String?,
                            start: Int,
                            end: Int,
                            frame: Int
                        ) {
                            currentOffset = start.coerceIn(0, currentText.length)
                            _ttsState.value = TtsState.Playing(
                                chapterId = currentChapterId ?: return,
                                offset = currentOffset
                            )
                        }

                        override fun onDone(utteranceId: String?) {
                            Log.d(TAG, "TTS utterance done: $utteranceId")
                            handleChunkFinished()
                        }

                        override fun onError(utteranceId: String?) {
                            Log.e(TAG, "TTS utterance error: $utteranceId")
                            externalScope.launch {
                                _ttsState.value = TtsState.Error(context.getString(R.string.tts_error_during_playback))
                            }
                        }
                    })

                    isEngineReady = true
                    if (_ttsState.value is TtsState.Preparing) {
                        _ttsState.value = TtsState.Idle
                    }
                } else {
                    Log.e(TAG, "TTS engine initialization failed with status: $status")
                    isEngineReady = false
                    _ttsState.value = TtsState.Error(context.getString(R.string.tts_init_failed, status))
                }
            }
        }
    }

    private suspend fun loadChapterText(chapterId: Int): String {
        return withContext(Dispatchers.IO) {
            val chapter = chapterRepository.getChapterById(chapterId).first()
            if (chapter == null || chapter.htmlFilePath.isNullOrBlank()) {
                return@withContext ""
            }

            val file = File(chapter.htmlFilePath)
            if (!file.exists() || !file.canRead()) {
                return@withContext ""
            }

            val html = file.readText(charset = Charsets.UTF_8)
            val doc = Jsoup.parse(html)
            doc.text()
        }
    }

    fun prepareChapter(chapterId: Int, initialOffset: Int = 0) {
        externalScope.launch {
            // Don't re-prepare if this chapter is already prepared and we're paused/playing/stopped
            val currentState = _ttsState.value
            if (currentChapterId == chapterId && 
                (currentState is TtsState.Paused || currentState is TtsState.Playing || currentState is TtsState.Stopped) &&
                currentText.isNotEmpty()) {
                Log.d(TAG, "Chapter $chapterId already prepared, skipping re-preparation")
                return@launch
            }
            
            Log.d(TAG, "Preparing chapter $chapterId for TTS")
            initEngineIfNeeded()
            // Wait for engine to initialize (callback is async)
            // Try up to 3 seconds with checks every 200ms
            var attempts = 0
            while (!isEngineReady && attempts < 15) {
                kotlinx.coroutines.delay(200)
                attempts++
            }
            
            if (!isEngineReady) {
                Log.e(TAG, "TTS engine not ready during chapter preparation")
                _ttsState.value = TtsState.Error(context.getString(R.string.tts_engine_init_failed))
                return@launch
            }

            currentChapterId = chapterId
            currentText = loadChapterText(chapterId)
            
            if (currentText.isEmpty()) {
                Log.e(TAG, "Could not load chapter text for chapter $chapterId")
                _ttsState.value = TtsState.Error(context.getString(R.string.tts_could_not_load_chapter))
                return@launch
            }

            Log.d(TAG, "Loaded chapter text: ${currentText.length} characters")
            currentOffset = initialOffset.coerceIn(0, currentText.length)

            _highlight.value = TtsHighlight(
                chapterId = chapterId,
                startIndex = currentOffset,
                endIndex = (currentOffset + chunkSize).coerceAtMost(currentText.length)
            )

            _ttsState.value = TtsState.Preparing
            _ttsState.value = TtsState.Paused(
                chapterId = chapterId,
                offset = currentOffset
            )
            Log.d(TAG, "Chapter $chapterId prepared successfully at offset $currentOffset")
        }
    }

    private fun speakCurrentChunk() {
        val tts = textToSpeech ?: return
        val chapterId = currentChapterId ?: return
        if (!isEngineReady || currentText.isEmpty()) return

        val end = (currentOffset + chunkSize).coerceAtMost(currentText.length)
        val chunkText = currentText.substring(currentOffset, end)

        val utteranceId = "chapter_${chapterId}_offset_$currentOffset"

        tts.setSpeechRate(_speechRate.value)
        tts.setPitch(_pitch.value)

        tts.speak(
            chunkText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            utteranceId
        )

        _ttsState.value = TtsState.Playing(chapterId = chapterId, offset = currentOffset)
    }

    private fun handleChunkFinished() {
        externalScope.launch {
            val chapterId = currentChapterId ?: return@launch

            // CRITICAL FIX: Check state BEFORE advancing offset
            // If we're not playing (e.g., paused), don't advance the offset
            // This prevents race condition where onDone fires after pause()
            if (_ttsState.value !is TtsState.Playing) {
                Log.d(TAG, "Chunk finished but not playing (state: ${_ttsState.value}), ignoring offset advance")
                return@launch
            }

            // Only advance offset if we're still playing
            currentOffset = (currentOffset + chunkSize).coerceAtMost(currentText.length)

            if (currentOffset >= currentText.length) {
                _ttsState.value = TtsState.Stopped
                _highlight.value = null
                return@launch
            }

            _highlight.value = TtsHighlight(
                chapterId = chapterId,
                startIndex = currentOffset,
                endIndex = (currentOffset + chunkSize).coerceAtMost(currentText.length)
            )

            // Double-check we're still playing before continuing
            if (_ttsState.value is TtsState.Playing) {
                speakCurrentChunk()
            }
        }
    }

    fun play() {
        externalScope.launch {
            initEngineIfNeeded()
            // Wait for engine to initialize (callback is async)
            // Try up to 3 seconds with checks every 200ms
            var attempts = 0
            while (!isEngineReady && attempts < 15) {
                kotlinx.coroutines.delay(200)
                attempts++
            }
            
            if (!isEngineReady) {
                Log.e(TAG, "TTS engine not ready after initialization")
                _ttsState.value = TtsState.Error(context.getString(R.string.tts_engine_not_ready))
                return@launch
            }

            if (currentText.isEmpty() || currentChapterId == null) {
                Log.e(TAG, "No chapter prepared. Current chapter: $currentChapterId, text length: ${currentText.length}")
                _ttsState.value = TtsState.Error(context.getString(R.string.tts_no_chapter_prepared))
                return@launch
            }

            // If resuming from Paused state, use the offset from the paused state
            // This is critical - we MUST use the offset from the Paused state, not currentOffset
            // because currentOffset might have been modified by handleChunkFinished() after pause
            val state = _ttsState.value
            val resumeOffset = when (state) {
                is TtsState.Paused -> {
                    // Use the exact offset from when we paused
                    val offset = state.offset.coerceIn(0, currentText.length)
                    Log.d(TAG, "Resuming TTS playback from paused position: offset $offset (currentOffset was $currentOffset)")
                    offset
                }
                else -> {
                    // Starting fresh or from stopped state
                    Log.d(TAG, "Starting TTS playback for chapter $currentChapterId at offset $currentOffset")
                    currentOffset
                }
            }
            
            // CRITICAL: Set currentOffset to the resume position
            currentOffset = resumeOffset

            // Update highlight to show current position
            _highlight.value = TtsHighlight(
                chapterId = currentChapterId!!,
                startIndex = currentOffset,
                endIndex = (currentOffset + chunkSize).coerceAtMost(currentText.length)
            )

            // Start speaking from currentOffset (same logic whether starting fresh or resuming)
            speakCurrentChunk()
        }
    }

    fun pause() {
        val tts = textToSpeech ?: return
        val chapterId = currentChapterId ?: return

        // Stop the current utterance immediately to prevent handleChunkFinished from running
        tts.stop()
        
        // CRITICAL: Get the offset from the Playing state if available, otherwise use currentOffset
        // The Playing state has the most accurate offset (where we started the current chunk)
        val state = _ttsState.value
        val pausedOffset = when (state) {
            is TtsState.Playing -> {
                // Use the offset from Playing state - this is where the current chunk started
                state.offset
            }
            else -> {
                // Fallback to currentOffset if not playing
                currentOffset
            }
        }
        
        // Preserve currentChapterId, currentText, and update currentOffset to match paused position
        currentOffset = pausedOffset.coerceIn(0, currentText.length)
        _ttsState.value = TtsState.Paused(chapterId, currentOffset)
        
        Log.d(TAG, "TTS paused at offset: $currentOffset (chapter: $chapterId, text length: ${currentText.length}, was playing at: ${if (state is TtsState.Playing) state.offset else "N/A"})")
    }

    fun stop() {
        val tts = textToSpeech ?: return
        currentChapterId?.let { chapterId ->
            tts.stop()
            // Reset position and highlight, but keep chapter/text so play can restart without re-prepare.
            currentOffset = 0
            _highlight.value = null
            _ttsState.value = TtsState.Stopped
        }
    }

    fun seekTo(offset: Int) {
        val chapterId = currentChapterId ?: return
        currentOffset = offset.coerceIn(0, currentText.length)

        _highlight.value = TtsHighlight(
            chapterId = chapterId,
            startIndex = currentOffset,
            endIndex = (currentOffset + chunkSize).coerceAtMost(currentText.length)
        )

        val state = _ttsState.value
        if (state is TtsState.Playing) {
            speakCurrentChunk()
        } else {
            _ttsState.value = TtsState.Paused(chapterId, currentOffset)
        }
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate
        textToSpeech?.setSpeechRate(rate)
    }

    fun setPitch(pitch: Float) {
        _pitch.value = pitch
        textToSpeech?.setPitch(pitch)
    }

    fun release() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isEngineReady = false
        _ttsState.value = TtsState.Idle
    }
}

