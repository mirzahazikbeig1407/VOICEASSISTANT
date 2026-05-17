package com.example.voiceapp.service

import android.os.Bundle
import android.service.voice.VoiceInteractionService
import com.example.voiceapp.speech.SpeechManager
import com.example.voiceapp.speech.TtsManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AssistantVoiceInteractionService : VoiceInteractionService() {

    override fun onCreate() {
        super.onCreate()
    }

    override fun onReady() {
        super.onReady()
        // OS calls this when service is connected and ready
        // nothing to do here — session handles the rest
    }

    // called by PowerAccessibilityService broadcast
    // AND by OS on home long-press
    fun triggerSession() {
        showSession(null, 0)
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}