package com.example.testkotlinmultiplatform

import kotlin.coroutines.resume
import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.AVFoundation.*
import platform.CoreGraphics.*
import platform.Foundation.*
import platform.UIKit.*
import platform.darwin.NSObject
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
class IOSCameraService : CameraService {

    private var capturedImageData: NSData? = null
    private var imagePicker: UIImagePickerController? = null
    private var pickerDelegate: ImagePickerDelegate? = null // Retain delegate!

    // Delegate to handle image picker callbacks
    private class ImagePickerDelegate(private val onImageCaptured: (NSData?) -> Unit) :
            NSObject(),
            UIImagePickerControllerDelegateProtocol,
            UINavigationControllerDelegateProtocol {

        override fun imagePickerController(
                picker: UIImagePickerController,
                didFinishPickingMediaWithInfo: Map<Any?, *>
        ) {
            println("📷 iOS: Image picker finished")

            val image =
                    didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage

            if (image != null) {
                // Convert UIImage to JPEG data
                val imageData = UIImageJPEGRepresentation(image, 0.9)
                println("✅ iOS: Image captured, size: ${imageData?.length ?: 0} bytes")
                onImageCaptured(imageData)
            } else {
                println("❌ iOS: No image in picker result")
                onImageCaptured(null)
            }

            picker.dismissViewControllerAnimated(true, null)
        }

        override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
            println("⚠️ iOS: Image picker cancelled")
            onImageCaptured(null)
            picker.dismissViewControllerAnimated(true, null)
        }
    }

    override suspend fun takePhoto(): ByteArray? =
            withContext(Dispatchers.Main) {
                try {
                    println("📷 iOS: Taking photo...")

                    // Check if camera is available
                    if (!UIImagePickerController.isSourceTypeAvailable(
                                    UIImagePickerControllerSourceType
                                            .UIImagePickerControllerSourceTypeCamera
                            )
                    ) {
                        println("❌ iOS: Camera not available on this device")
                        // For simulator, create a mock image
                        return@withContext createMockImage()
                    }

                    // Get the root view controller
                    val rootViewController =
                            UIApplication.sharedApplication.keyWindow?.rootViewController
                    if (rootViewController == null) {
                        println("❌ iOS: No root view controller available")
                        return@withContext null
                    }

                    // Capture image using suspendCancellableCoroutine
                    val imageData =
                            suspendCancellableCoroutine<NSData?> { continuation ->
                                // Create and RETAIN delegate
                                pickerDelegate = ImagePickerDelegate { data ->
                                    capturedImageData = data
                                    println(
                                            "📸 iOS: Delegate callback received, data size: ${data?.length ?: 0}"
                                    )
                                    continuation.resume(data)
                                    // Clean up after callback
                                    pickerDelegate = null
                                    imagePicker = null
                                }

                                imagePicker =
                                        UIImagePickerController().apply {
                                            this.delegate = pickerDelegate // Use retained delegate!
                                            this.sourceType =
                                                    UIImagePickerControllerSourceType
                                                            .UIImagePickerControllerSourceTypeCamera
                                            this.cameraCaptureMode =
                                                    UIImagePickerControllerCameraCaptureMode
                                                            .UIImagePickerControllerCameraCaptureModePhoto
                                        }

                                rootViewController.presentViewController(imagePicker!!, true, null)
                                println("📱 iOS: Camera UI presented")
                            }

                    // Convert NSData to ByteArray
                    imageData?.let { data ->
                        ByteArray(data.length.toInt()).apply {
                            usePinned { pinned ->
                                memcpy(pinned.addressOf(0), data.bytes, data.length)
                            }
                        }
                    }
                } catch (e: Exception) {
                    println("❌ iOS: Error taking photo: ${e.message}")
                    e.printStackTrace()
                    null
                }
            }

    private fun createMockImage(): ByteArray {
        // Create a simple colored image for simulator/testing
        val width = 400.0
        val height = 300.0
        val size = CGSizeMake(width, height)

        UIGraphicsBeginImageContext(size)
        val context = UIGraphicsGetCurrentContext()

        if (context != null) {
            // Fill with green color
            CGContextSetRGBFillColor(context, 0.2, 0.8, 0.2, 1.0)
            CGContextFillRect(context, CGRectMake(0.0, 0.0, width, height))

            // Get the image
            val image = UIGraphicsGetImageFromCurrentImageContext()
            UIGraphicsEndImageContext()

            // Convert to JPEG data
            image?.let {
                val imageData = UIImageJPEGRepresentation(it, 0.9)
                imageData?.let { data ->
                    return ByteArray(data.length.toInt()).apply {
                        usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
                    }
                }
            }
        }

        return ByteArray(0)
    }

    override fun hasCameraPermission(): Boolean {
        val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
        return status == AVAuthorizationStatusAuthorized
    }

    override suspend fun requestCameraPermission(): Boolean =
            withContext(Dispatchers.Main) {
                try {
                    var granted = false
                    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { permissionGranted
                        ->
                        granted = permissionGranted
                        println("📝 iOS: Camera permission response: $permissionGranted")
                    }
                    // Give time for the permission dialog
                    kotlinx.coroutines.delay(100)
                    granted
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }

    companion object {
        private val instance = IOSCameraService()
        fun getInstance(): IOSCameraService = instance
    }
}

actual fun getCameraService(): CameraService = IOSCameraService.getInstance()
