package com.example.testkotlinmultiplatform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class IOSTextToSpeechService : TextToSpeechService {
    private var isSpeaking = false

    override suspend fun speak(text: String): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    if (isSpeaking) {
                        stopSpeaking()
                    }

                    // For demo purposes, simulate speaking
                    // In a real app, you'd use AVSpeechSynthesizer
                    isSpeaking = true
                    true
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    override suspend fun stopSpeaking(): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    // For demo purposes, simulate stopping
                    // In a real app, you'd stop the actual speech synthesizer
                    isSpeaking = false
                    true
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    override fun isSpeaking(): Boolean = isSpeaking
}

actual fun getTextToSpeechService(): TextToSpeechService = IOSTextToSpeechService()
