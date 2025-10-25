package com.example.testkotlinmultiplatform

interface CameraService {
    suspend fun takePhoto(): ByteArray?
    fun hasCameraPermission(): Boolean
    suspend fun requestCameraPermission(): Boolean
}

expect fun getCameraService(): CameraService
