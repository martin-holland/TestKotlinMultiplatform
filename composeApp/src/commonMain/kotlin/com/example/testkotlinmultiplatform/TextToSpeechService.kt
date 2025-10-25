package com.example.testkotlinmultiplatform

interface TextToSpeechService {
    suspend fun speak(text: String): Boolean
    suspend fun stopSpeaking(): Boolean
    fun isSpeaking(): Boolean
}

expect fun getTextToSpeechService(): TextToSpeechService
