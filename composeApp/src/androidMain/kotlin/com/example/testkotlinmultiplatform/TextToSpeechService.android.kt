package com.example.testkotlinmultiplatform

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidTextToSpeechService(private val context: Context) : TextToSpeechService {
    private var tts: TextToSpeech? = null
    private var isSpeaking = false

    init {
        tts =
                TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.getDefault()
                    }
                }
    }

    override suspend fun speak(text: String): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    if (isSpeaking) {
                        stopSpeaking()
                    }

                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)?.let { result ->
                        isSpeaking = result == TextToSpeech.SUCCESS
                        isSpeaking
                    }
                            ?: false
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    override suspend fun stopSpeaking(): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    tts?.stop()
                    isSpeaking = false
                    true
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    override fun isSpeaking(): Boolean = isSpeaking
}

actual fun getTextToSpeechService(): TextToSpeechService {
    return AndroidTextToSpeechService(com.example.testkotlinmultiplatform.MainActivity.appContext)
}
