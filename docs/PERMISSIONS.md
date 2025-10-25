# 🔐 Permission Handling Guide

## ✅ What's Configured

Your app is now set up to **automatically request microphone and camera permissions** when it launches.

---

## 📱 How It Works on Android

### 1. **Manifest Permissions** (Already Configured)

Located in: `composeApp/src/androidMain/AndroidManifest.xml`

```xml
<!-- Required permissions -->
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.INTERNET" />

<!-- Hardware features (optional) -->
<uses-feature android:name="android.hardware.camera" android:required="false" />
<uses-feature android:name="android.hardware.microphone" android:required="false" />
```

These tell Android what permissions your app needs.

### 2. **Runtime Permission Request** (Now Configured!)

Located in: `MainActivity.kt`

When the app launches, it automatically:

1. ✅ Checks if permissions are already granted
2. ✅ Requests missing permissions from the user
3. ✅ Shows a system dialog for each permission
4. ✅ Logs the results to console

---

## 🎯 What Happens When User Runs the App

### First Launch:

```
1. App opens
2. System shows permission dialog: "Allow Camera?"
   - User taps "Allow" or "Deny"
3. System shows permission dialog: "Allow Microphone?"
   - User taps "Allow" or "Deny"
4. App continues with granted permissions
```

### Subsequent Launches:

```
1. App opens
2. Permissions already granted - no dialogs shown
3. App works immediately ✅
```

---

## 🔍 How the Permission System Works

### In MainActivity.kt:

```kotlin
// Step 1: Register permission launcher (before onCreate)
private val permissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
) { permissions ->
    // Step 4: Handle results
    permissions.entries.forEach { entry ->
        if (entry.value) {
            println("✅ Permission granted: ${entry.key}")
        } else {
            println("❌ Permission denied: ${entry.key}")
        }
    }
}

// Step 2: Request permissions on startup
override fun onCreate(savedInstanceState: Bundle?) {
    // ... other setup ...
    requestNecessaryPermissions()
    // ... rest of app ...
}

// Step 3: Check and request needed permissions
private fun requestNecessaryPermissions() {
    val permissionsToRequest = mutableListOf<String>()

    // Check if we need Camera permission
    if (!hasPermission(CAMERA)) {
        permissionsToRequest.add(CAMERA)
    }

    // Check if we need Microphone permission
    if (!hasPermission(RECORD_AUDIO)) {
        permissionsToRequest.add(RECORD_AUDIO)
    }

    // Request all at once
    if (permissionsToRequest.isNotEmpty()) {
        permissionLauncher.launch(permissionsToRequest.toTypedArray())
    }
}
```

---

## 📋 Permission States

### ✅ Granted

- User tapped "Allow"
- App can use camera/microphone
- No further action needed

### ❌ Denied

- User tapped "Deny"
- App cannot use that feature
- User can grant later in Settings

### 🔒 Don't Ask Again (Permanently Denied)

- User denied and checked "Don't ask again"
- App must direct user to Settings
- Cannot show permission dialog again

---

## 🍎 How It Works on iOS

iOS permissions are handled differently:

### Info.plist Configuration (Already Set)

Located in: `iosApp/iosApp/Info.plist`

```xml
<key>NSCameraUsageDescription</key>
<string>This app needs camera access to take photos</string>

<key>NSMicrophoneUsageDescription</key>
<string>This app needs microphone access for speech recognition</string>
```

### iOS Runtime Behavior:

1. First time camera/microphone is used → iOS shows permission dialog
2. User grants or denies
3. iOS remembers the choice
4. No code needed - iOS handles it automatically!

---

## 🧪 Testing Permissions

### Test on Android:

1. **Install the app**

   ```bash
   ./gradlew assembleDebug -x lint
   adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
   ```

2. **Launch the app**

   - You should see permission dialogs immediately
   - Grant both permissions

3. **Verify permissions**

   - Check Logcat for: `✅ Permission granted: android.permission.CAMERA`
   - Check Logcat for: `✅ Permission granted: android.permission.RECORD_AUDIO`

4. **Test denying permissions**
   - Uninstall app: `adb uninstall com.example.testkotlinmultiplatform`
   - Reinstall and deny permissions
   - App should still launch (features won't work)

### Test on iOS:

1. **Run from Xcode**

   ```bash
   ./run-ios.sh
   ```

2. **Tap Camera tab**

   - iOS will show camera permission dialog
   - Grant it

3. **Tap Microphone tab**
   - iOS will show microphone permission dialog
   - Grant it

---

## 🔧 Advanced: Check Permission Status

If you want to check permissions programmatically:

### In Android Code:

```kotlin
val hasCameraPermission = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.CAMERA
) == PackageManager.PERMISSION_GRANTED

val hasMicPermission = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.RECORD_AUDIO
) == PackageManager.PERMISSION_GRANTED
```

### In Common Code (Already Implemented):

```kotlin
// Camera Service
val hasPermission = cameraService.hasCameraPermission()

// Microphone Service
val hasPermission = microphoneService.hasMicrophonePermission()
```

---

## 🚨 Troubleshooting

### Problem: "Permission denied" but I granted it

**Solution**:

```bash
# Uninstall and reinstall
adb uninstall com.example.testkotlinmultiplatform
./gradlew assembleDebug -x lint
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### Problem: "Permission dialog doesn't show"

**Solution**:

1. Check Android version (must be Android 6.0+)
2. Check Logcat for "Already granted" message
3. Try revoking in Settings → Apps → TestKotlinMultiplatform → Permissions

### Problem: "App crashes when using camera/microphone"

**Solution**:

1. Make sure permissions are granted
2. Check Logcat for error messages
3. Verify device has camera/microphone hardware

### Problem: "iOS doesn't ask for permission"

**Solution**:

1. Check Info.plist has usage descriptions
2. Make sure you're actually using the feature
3. Check iOS Settings → TestKotlinMultiplatform → Permissions

---

## 📊 Permission Flow Diagram

```
App Launches
     ↓
MainActivity.onCreate()
     ↓
requestNecessaryPermissions()
     ↓
Check each permission
     ↓
   ┌─────┴─────┐
   ↓           ↓
Granted?    Not Granted?
   ↓           ↓
Continue    Show Dialog
   ↓           ↓
   └─────┬─────┘
         ↓
    User Responds
         ↓
   ┌─────┴─────┐
   ↓           ↓
Allow      Deny
   ↓           ↓
Use         Feature
Feature    Disabled
```

---

## ✅ Summary

### Android (Automatic on Launch):

- ✅ Permissions requested when app opens
- ✅ User sees system dialogs
- ✅ Results logged to console
- ✅ No code changes needed in your app logic

### iOS (On First Use):

- ✅ Permissions requested when feature is first used
- ✅ iOS handles automatically
- ✅ Usage descriptions already configured

### Both Platforms:

- ✅ Manifest/Info.plist configured
- ✅ Permission checking implemented
- ✅ Ready for production use

**The microphone (and camera) will be available by default after the user grants permission on first launch!** 🎉

---

## 🎯 Quick Reference

| Permission     | Android                               | iOS                                   |
| -------------- | ------------------------------------- | ------------------------------------- |
| Camera         | ✅ Auto-requested on launch           | ✅ Requested on first use             |
| Microphone     | ✅ Auto-requested on launch           | ✅ Requested on first use             |
| Status Check   | `cameraService.hasCameraPermission()` | `cameraService.hasCameraPermission()` |
| Manual Request | Automatic                             | Automatic                             |

**You're all set!** Just run the app and grant the permissions when prompted. 🚀
