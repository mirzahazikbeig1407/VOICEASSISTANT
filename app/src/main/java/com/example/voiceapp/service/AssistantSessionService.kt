package com.example.voiceapp.service

import AssistantSession
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import com.example.voiceapp.speech.SpeechManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AssistantSessionService : VoiceInteractionSessionService() {
  @Inject lateinit var speechManager: SpeechManager


    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        // create and return a new session — OS holds the reference
        return AssistantSession(this,speechManager)
    }
}