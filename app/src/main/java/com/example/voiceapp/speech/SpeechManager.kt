package com.example.voiceapp.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject

class SpeechManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // ── state the session observes ────────────────────────────────────────────

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()
    // 0f → silent, 1f → loudest — drives waveform bars

    private val _transcript = MutableStateFlow<SpeechResult>(SpeechResult.Idle)
    val transcript: StateFlow<SpeechResult> = _transcript.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    // ── public API ────────────────────────────────────────────────────────────

    fun startListening() {
        // destroy any previous instance first — only one can exist at a time
        speechRecognizer?.destroy()

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(listener)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _amplitude.value = 0f
    }

    fun release() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        _amplitude.value = 0f
        _transcript.value = SpeechResult.Idle
    }

    // ── listener ──────────────────────────────────────────────────────────────

    private val listener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            Log.d("SpeechManager", "Mic open")
            _transcript.value = SpeechResult.Listening
        }

        override fun onBeginningOfSpeech() {
            // user started speaking
        }

        override fun onRmsChanged(rmsdB: Float) {
            // rmsdB range is roughly -2 to 10
            // normalize to 0f–1f for the waveform
            _amplitude.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
        }

        override fun onPartialResults(partial: Bundle?) {
            val text = partial
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull() ?: return
            _transcript.value = SpeechResult.Partial(text)
        }

        override fun onResults(results: Bundle?) {
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull() ?: return
            Log.d("SpeechManager", "Final: $text")
            _amplitude.value = 0f
            _transcript.value = SpeechResult.Final(text)
        }

        override fun onError(error: Int) {
            Log.e("SpeechManager", "STT error code: $error")
            _amplitude.value = 0f
            _transcript.value = SpeechResult.Error(error)
        }

        override fun onEndOfSpeech() {
            _amplitude.value = 0f
        }

        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEvent(type: Int, params: Bundle?) {}
    }
}

sealed class SpeechResult {
    data object Idle      : SpeechResult()
    data object Listening : SpeechResult()
    data class  Partial(val text: String) : SpeechResult()
    data class  Final  (val text: String) : SpeechResult()
    data class  Error  (val code: Int)    : SpeechResult()
}