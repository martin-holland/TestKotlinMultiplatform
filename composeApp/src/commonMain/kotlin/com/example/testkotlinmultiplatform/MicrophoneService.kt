package com.example.testkotlinmultiplatform

interface MicrophoneService {
    suspend fun startRecording(): Boolean
    suspend fun stopRecording(): ByteArray?
    suspend fun speechToText(audioData: ByteArray): String
    suspend fun playAudio(audioData: ByteArray): Boolean
    fun hasMicrophonePermission(): Boolean
    suspend fun requestMicrophonePermission(): Boolean
    fun isRecording(): Boolean
    fun isPlaying(): Boolean
}

expect fun getMicrophoneService(): MicrophoneService
