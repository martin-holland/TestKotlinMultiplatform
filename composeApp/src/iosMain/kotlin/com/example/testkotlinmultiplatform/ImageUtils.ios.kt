package com.example.testkotlinmultiplatform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.create
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
actual fun decodeByteArrayToImageBitmap(bytes: ByteArray): ImageBitmap {
    val nsData =
            bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
            }

    val skiaImage =
            Image.makeFromEncoded(
                    nsData.bytes()?.let { ptr ->
                        ByteArray(nsData.length.toInt()).apply {
                            usePinned { pinned -> memcpy(pinned.addressOf(0), ptr, nsData.length) }
                        }
                    }
                            ?: ByteArray(0)
            )

    return skiaImage.toComposeImageBitmap()
}
