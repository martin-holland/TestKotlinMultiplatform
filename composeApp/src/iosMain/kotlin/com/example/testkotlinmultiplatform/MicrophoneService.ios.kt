package com.example.testkotlinmultiplatform

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.AVFAudio.*
import platform.AVFoundation.*
import platform.Foundation.*
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
class IOSMicrophoneService : MicrophoneService {
    @kotlin.concurrent.Volatile private var isRecording = false
    @kotlin.concurrent.Volatile private var isPlaying = false
    private var audioRecorder: AVAudioRecorder? = null
    private var audioPlayer: AVAudioPlayer? = null
    private var recordingFileURL: NSURL? = null

    override suspend fun startRecording(): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    if (isRecording) {
                        println("⚠️ iOS: Already recording!")
                        return@withContext false
                    }

                    println("🎤 iOS: Starting audio recording...")

                    // Check permission first
                    val audioSession = AVAudioSession.sharedInstance()
                    val permission = audioSession.recordPermission()

                    println("🔍 iOS: Current permission status: $permission")

                    when (permission) {
                        AVAudioSessionRecordPermissionUndetermined -> {
                            println("⏳ iOS: Permission undetermined, requesting...")
                            // Request permission and wait for response
                            var granted = false
                            audioSession.requestRecordPermission { permissionGranted ->
                                granted = permissionGranted
                                println("📝 iOS: Permission response: $permissionGranted")
                            }
                            // Give iOS time to show the dialog
                            kotlinx.coroutines.delay(500)

                            if (!granted &&
                                            audioSession.recordPermission() !=
                                                    AVAudioSessionRecordPermissionGranted
                            ) {
                                println("❌ iOS: Microphone permission denied by user")
                                return@withContext false
                            }
                            println("✅ iOS: Microphone permission granted!")
                        }
                        AVAudioSessionRecordPermissionDenied -> {
                            println("❌ iOS: Microphone permission previously denied")
                            println(
                                    "   Please enable in Settings → TestKotlinMultiplatform → Microphone"
                            )
                            return@withContext false
                        }
                        AVAudioSessionRecordPermissionGranted -> {
                            println("✅ iOS: Microphone permission already granted")
                        }
                    }

                    // Set category with error handling
                    memScoped {
                        val error = alloc<ObjCObjectVar<NSError?>>()
                        val categorySuccess =
                                audioSession.setCategory(AVAudioSessionCategoryRecord, error.ptr)
                        if (!categorySuccess) {
                            println(
                                    "❌ iOS: Failed to set audio session category: ${error.value?.localizedDescription}"
                            )
                            return@withContext false
                        }
                    }

                    // Activate audio session with error handling
                    memScoped {
                        val error = alloc<ObjCObjectVar<NSError?>>()
                        val activateSuccess = audioSession.setActive(true, error.ptr)
                        if (!activateSuccess) {
                            println(
                                    "❌ iOS: Failed to activate audio session: ${error.value?.localizedDescription}"
                            )
                            return@withContext false
                        }
                    }

                    // Create file URL for recording
                    val documentsPath =
                            NSFileManager.defaultManager
                                    .URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
                                    .firstOrNull() as?
                                    NSURL
                    val timestamp = NSDate().timeIntervalSince1970.toLong()
                    recordingFileURL =
                            documentsPath?.URLByAppendingPathComponent("recording_$timestamp.m4a")

                    if (recordingFileURL == null) {
                        println("❌ iOS: recordingFileURL is null!")
                        return@withContext false
                    }

                    println("📁 Recording to: ${recordingFileURL?.path}")

                    // Configure recording settings
                    // kAudioFormatMPEG4AAC = 'aac ' = 0x61616320
                    println("🔧 iOS: Configuring recording settings...")

                    val settings: Map<Any?, Any?> =
                            try {
                                mapOf(
                                        AVFormatIDKey to 0x6D346166u, // kAudioFormatMPEG4AAC
                                        AVSampleRateKey to 44100.0,
                                        AVNumberOfChannelsKey to 1,
                                        AVEncoderAudioQualityKey to AVAudioQualityHigh
                                )
                            } catch (e: Exception) {
                                println("❌ iOS: Error creating settings map: ${e.message}")
                                e.printStackTrace()
                                return@withContext false
                            }

                    println("✅ iOS: Settings configured")

                    // Create and start recorder
                    println("🔧 iOS: Creating AVAudioRecorder...")

                    // Use local val to avoid concurrent modification issues
                    val fileURL =
                            recordingFileURL
                                    ?: run {
                                        println("❌ iOS: recordingFileURL became null!")
                                        return@withContext false
                                    }

                    // Create recorder - try without error ptr first for simplicity
                    audioRecorder =
                            try {
                                AVAudioRecorder(fileURL, settings, null)
                            } catch (e: Exception) {
                                println("❌ iOS: Exception creating AVAudioRecorder: ${e.message}")
                                e.printStackTrace()
                                null
                            }

                    val recorderCreated =
                            if (audioRecorder == null) {
                                println("❌ iOS: audioRecorder is null - creation failed!")
                                println(
                                        "   This may indicate unsupported format, invalid path, or missing permission"
                                )
                                false
                            } else {
                                println("✅ iOS: AVAudioRecorder created successfully")
                                true
                            }

                    if (!recorderCreated) {
                        return@withContext false
                    }

                    println("🔍 iOS: audioRecorder after memScoped: $audioRecorder")

                    audioRecorder?.let { recorder ->
                        println("🔧 iOS: Preparing recorder...")
                        if (!recorder.prepareToRecord()) {
                            println("❌ iOS: Failed to prepare recorder")
                            return@withContext false
                        }
                        println("✅ iOS: Recorder prepared")

                        println("🎙️ iOS: Starting recording...")
                        if (recorder.record()) {
                            isRecording = true
                            println(
                                    "✅ iOS: Recording started successfully (isRecording = $isRecording)"
                            )
                            true
                        } else {
                            println("❌ iOS: Failed to start recording (record() returned false)")
                            false
                        }
                    }
                            ?: run {
                                println("❌ iOS: audioRecorder became null after memScoped!")
                                println("   This might indicate a permission or audio format issue")
                                false
                            }
                } catch (e: Exception) {
                    println("❌ iOS: Error starting recording: ${e.message}")
                    e.printStackTrace()
                    false
                }
            }

    override suspend fun stopRecording(): ByteArray? =
            withContext(Dispatchers.Main) {
                try {
                    println("🔍 iOS: stopRecording() called. isRecording = $isRecording")
                    if (!isRecording) {
                        println("⚠️ iOS: Not recording, cannot stop (isRecording = false)")
                        println("   audioRecorder = $audioRecorder")
                        println("   recordingFileURL = $recordingFileURL")
                        return@withContext null
                    }

                    println("⏹️ iOS: Stopping recording (isRecording = true)...")
                    audioRecorder?.stop()
                    isRecording = false

                    // Deactivate audio session
                    AVAudioSession.sharedInstance().setActive(false, null)

                    // Read the recorded file
                    recordingFileURL?.let { url ->
                        val fileData = NSData.dataWithContentsOfURL(url)
                        fileData?.let { data ->
                            val fileSize = data.length
                            println("📁 Audio file exists: ${url.path}")
                            println("📊 File size: $fileSize bytes")

                            val audioBytes = ByteArray(fileSize.toInt())
                            audioBytes.usePinned { pinned ->
                                memcpy(pinned.addressOf(0), data.bytes, fileSize)
                            }
                            println("✅ iOS: Audio data loaded: ${audioBytes.size} bytes")
                            audioBytes
                        }
                                ?: run {
                                    println("❌ iOS: Failed to read audio file data")
                                    null
                                }
                    }
                            ?: run {
                                println("❌ iOS: No recording file URL")
                                null
                            }
                } catch (e: Exception) {
                    println("❌ iOS: Error stopping recording: ${e.message}")
                    e.printStackTrace()
                    isRecording = false
                    null
                }
            }

    override suspend fun speechToText(audioData: ByteArray): String =
            withContext(Dispatchers.Main) {
                // For demo purposes, return a mock transcription
                // In a real app, you'd use SFSpeechRecognizer
                "Demo iOS transcription: Audio recorded successfully (${audioData.size} bytes)"
            }

    override suspend fun playAudio(audioData: ByteArray): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    println("▶️ iOS: Playing audio (${audioData.size} bytes)...")

                    // Stop any existing playback
                    audioPlayer?.stop()
                    audioPlayer = null

                    // Write audio data to temporary file
                    val documentsPath =
                            NSFileManager.defaultManager
                                    .URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
                                    .firstOrNull() as?
                                    NSURL
                    val timestamp = NSDate().timeIntervalSince1970.toLong()
                    val playbackFileURL =
                            documentsPath?.URLByAppendingPathComponent("playback_$timestamp.m4a")

                    playbackFileURL?.let { url ->
                        // Convert ByteArray to NSData
                        val nsData =
                                audioData.usePinned { pinned ->
                                    NSData.create(
                                            bytes = pinned.addressOf(0),
                                            length = audioData.size.toULong()
                                    )
                                }

                        // Write to file
                        nsData.writeToURL(url, true)
                        println("📁 Playback file created: ${url.path} (${audioData.size} bytes)")

                        // Configure audio session for playback
                        val audioSession = AVAudioSession.sharedInstance()

                        // Set playback category with error handling
                        memScoped {
                            val error = alloc<ObjCObjectVar<NSError?>>()
                            val categorySuccess =
                                    audioSession.setCategory(
                                            AVAudioSessionCategoryPlayback,
                                            error.ptr
                                    )
                            if (!categorySuccess) {
                                println(
                                        "❌ Failed to set playback category: ${error.value?.localizedDescription}"
                                )
                                return@withContext false
                            }
                        }

                        // Activate audio session
                        memScoped {
                            val error = alloc<ObjCObjectVar<NSError?>>()
                            val activateSuccess = audioSession.setActive(true, error.ptr)
                            if (!activateSuccess) {
                                println(
                                        "❌ Failed to activate audio session: ${error.value?.localizedDescription}"
                                )
                                return@withContext false
                            }
                        }

                        // Create and start player with error handling
                        memScoped {
                            val error = alloc<ObjCObjectVar<NSError?>>()
                            audioPlayer = AVAudioPlayer(url, error.ptr)

                            if (error.value != null) {
                                println(
                                        "❌ Failed to create AVAudioPlayer: ${error.value?.localizedDescription}"
                                )
                                return@withContext false
                            }
                        }
                        audioPlayer?.let { player ->
                            isPlaying = true
                            if (player.play()) {
                                println("🔊 Playback started (duration: ${player.duration}s)")

                                // Wait for playback to complete
                                kotlinx.coroutines.delay((player.duration * 1000).toLong())

                                isPlaying = false
                                println("✅ Playback completed")
                                true
                            } else {
                                println("❌ Failed to start playback")
                                isPlaying = false
                                false
                            }
                        }
                                ?: run {
                                    println("❌ Failed to create AVAudioPlayer")
                                    isPlaying = false
                                    false
                                }
                    }
                            ?: run {
                                println("❌ Failed to create playback URL")
                                isPlaying = false
                                false
                            }
                } catch (e: Exception) {
                    println("❌ iOS: Error playing audio: ${e.message}")
                    e.printStackTrace()
                    isPlaying = false
                    false
                }
            }

    override fun hasMicrophonePermission(): Boolean {
        val status = AVAudioSession.sharedInstance().recordPermission()
        return status == AVAudioSessionRecordPermissionGranted
    }

    override suspend fun requestMicrophonePermission(): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    var granted = false
                    AVAudioSession.sharedInstance().requestRecordPermission { permissionGranted ->
                        granted = permissionGranted
                    }
                    // Give time for the permission dialog
                    kotlinx.coroutines.delay(100)
                    granted
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    override fun isRecording(): Boolean = isRecording

    override fun isPlaying(): Boolean = isPlaying

    companion object {
        private val instance = IOSMicrophoneService()
        fun getInstance(): IOSMicrophoneService = instance
    }
}

actual fun getMicrophoneService(): MicrophoneService = IOSMicrophoneService.getInstance()
