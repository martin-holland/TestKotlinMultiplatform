package com.example.testkotlinmultiplatform

import androidx.compose.ui.graphics.ImageBitmap

// Helper function to decode byte array to ImageBitmap (expect/actual pattern)
expect fun decodeByteArrayToImageBitmap(bytes: ByteArray): ImageBitmap
