package com.example.testkotlinmultiplatform

// Icons will be added later when we have proper icon support
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import testkotlinmultiplatform.composeapp.generated.resources.Res
import testkotlinmultiplatform.composeapp.generated.resources.compose_multiplatform

@Composable
@Preview
fun App() {
    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        var currentTab by remember { mutableStateOf(0) }

        Column(
                modifier =
                        Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                                .safeContentPadding()
                                .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            Text(
                    text = "KMP Camera & Microphone Demo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
            )

            // Tab Row
            TabRow(selectedTabIndex = currentTab) {
                Tab(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        text = { Text("📷 Camera") }
                )
                Tab(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        text = { Text("🎤 Microphone") }
                )
                Tab(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        text = { Text("🔊 TTS") }
                )
            }

            // Content based on selected tab
            when (currentTab) {
                0 -> CameraScreen()
                1 -> MicrophoneScreen()
                2 -> TextToSpeechScreen()
            }

            // Original demo content
            Button(onClick = { showContent = !showContent }, modifier = Modifier.padding(16.dp)) {
                Text("Show Original Demo")
            }

            AnimatedVisibility(showContent) {
                val greeting = remember { Greeting().greet() }
                Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(Res.drawable.compose_multiplatform), null)
                    Text("Compose: $greeting")
                }
            }
        }
    }
}

@Composable
fun CameraScreen() {
    val cameraService = getCameraService()
    var photoData by remember { mutableStateOf<ByteArray?>(null) }
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Convert byte array to ImageBitmap when photo data changes
    LaunchedEffect(photoData) {
        photoData?.let { bytes ->
            try {
                imageBitmap = decodeByteArrayToImageBitmap(bytes)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
                ?: run { imageBitmap = null }
    }

    Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
                text = "📷 Camera Demo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
        )

        Card(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors =
                        CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    imageBitmap != null -> {
                        Image(
                                bitmap = imageBitmap!!,
                                contentDescription = "Captured photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                        )
                    }
                    photoData != null -> {
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                            Text("✅", style = MaterialTheme.typography.displayMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                    "Photo captured!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                    "(${photoData!!.size} bytes)",
                                    style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    else -> {
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                            Text("📸", style = MaterialTheme.typography.displayLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No photo taken yet", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                    "Tap 'Take Photo' to start",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            photoData = cameraService.takePhoto()
                            isProcessing = false
                        }
                    },
                    enabled = !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text("📷")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Take Photo")
            }

            Button(
                    onClick = { photoData = null },
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                            )
            ) {
                Text("🗑️")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
                text =
                        "Camera Permission: ${if (cameraService.hasCameraPermission()) "Granted" else "Not Granted"}",
                style = MaterialTheme.typography.bodySmall,
                color =
                        if (cameraService.hasCameraPermission()) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun MicrophoneScreen() {
    val microphoneService = getMicrophoneService()
    var isRecording by remember { mutableStateOf(false) }
    var audioData by remember { mutableStateOf<ByteArray?>(null) }
    var transcription by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var recordingTime by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
                text = "🎤 Microphone Demo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
        )

        Card(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isRecording) {
                    Text(
                            "🎤",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.error
                    )
                    Text("Recording...", style = MaterialTheme.typography.bodyLarge)
                } else if (audioData != null) {
                    Text(
                            "✅",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                    )
                    Text("Audio recorded! (${audioData!!.size} bytes)")
                } else {
                    Text("🎤", style = MaterialTheme.typography.headlineLarge)
                    Text("No recording")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recording button - full width
        Button(
                onClick = {
                    scope.launch {
                        if (isRecording) {
                            println("UI: Stopping recording...")
                            val data = microphoneService.stopRecording()
                            audioData = data
                            isRecording = false
                            println("UI: Recording stopped. Data size: ${data?.size ?: 0} bytes")
                        } else {
                            println("UI: Starting recording...")
                            val success = microphoneService.startRecording()
                            if (success) {
                                isRecording = true
                                println("UI: Recording started")
                            } else {
                                println("UI: Failed to start recording")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor =
                                        if (isRecording) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary
                        )
        ) {
            Text(if (isRecording) "⏹️" else "🎤")
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isRecording) "Stop Recording" else "Start Recording")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Transcribe and Play buttons side by side
        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            audioData?.let { data ->
                                transcription = microphoneService.speechToText(data)
                            }
                            isProcessing = false
                        }
                    },
                    enabled = audioData != null && !isProcessing,
                    modifier = Modifier.weight(1f)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text("📝")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Transcribe")
            }

            Button(
                    onClick = {
                        scope.launch {
                            audioData?.let { data ->
                                println("UI: Playing audio (${data.size} bytes)...")
                                val success = microphoneService.playAudio(data)
                                println("UI: Playback ${if (success) "started" else "failed"}")
                            }
                                    ?: println("UI: No audio data to play")
                        }
                    },
                    enabled = audioData != null && !isRecording,
                    modifier = Modifier.weight(1f),
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary
                            )
            ) {
                Text("▶️")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Play")
            }
        }

        // Transcription display section
        Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors =
                        CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            "📝 Transcription",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                    )
                    if (transcription.isNotEmpty()) {
                        Text(
                                "${transcription.length} chars",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                if (transcription.isNotEmpty()) {
                    Text(
                            text = transcription,
                            modifier =
                                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎯", style = MaterialTheme.typography.displaySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                    "Record audio and tap 'Transcribe'",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                    "to see the transcription here",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
                text =
                        "Microphone Permission: ${if (microphoneService.hasMicrophonePermission()) "Granted" else "Not Granted"}",
                style = MaterialTheme.typography.bodySmall,
                color =
                        if (microphoneService.hasMicrophonePermission())
                                MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun TextToSpeechScreen() {
    val ttsService = getTextToSpeechService()
    var textToSpeak by remember { mutableStateOf("Hello from Kotlin Multiplatform!") }
    var isSpeaking by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
                text = "Text-to-Speech Demo",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
                value = textToSpeak,
                onValueChange = { textToSpeak = it },
                label = { Text("Text to speak") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            isSpeaking = ttsService.speak(textToSpeak)
                            isProcessing = false
                        }
                    },
                    enabled = textToSpeak.isNotEmpty() && !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text("🔊")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Speak")
            }

            Button(
                    onClick = {
                        scope.launch {
                            ttsService.stopSpeaking()
                            isSpeaking = false
                        }
                    },
                    enabled = isSpeaking,
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                            )
            ) {
                Text("🔇")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Stop")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isSpeaking) {
            Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                            CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
            ) {
                Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            "🔊",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                            "Speaking...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
