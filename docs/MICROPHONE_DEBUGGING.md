# 🎤 Microphone Debugging Guide

I've added comprehensive logging to help diagnose why the microphone recording isn't working. Here's how to test and debug:

---

## 🔍 Testing Steps

### 1. Install the Updated APK

```bash
./gradlew assembleDebug -x lint
adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### 2. Open Logcat to See Debug Output

In Android Studio:

- **View → Tool Windows → Logcat**
- Or in terminal:

```bash
adb logcat | grep -E "🎤|⏹️|▶️|✅|❌|⚠️|UI:"
```

### 3. Test Recording Flow

1. Launch the app
2. Go to **Microphone** tab
3. Tap **"Start Recording"**
4. **Speak into your Mac microphone** for 3-5 seconds
5. Tap **"Stop Recording"**
6. Check the UI - does it show "Audio recorded! (X bytes)"?
7. Tap **"Play"**

---

## 📊 What to Look for in Logcat

### **Expected Output (Success):**

```
UI: Starting recording...
🎤 Starting recording to: /data/user/0/.../cache/recording_1234567890.3gp
✅ Recording started successfully
UI: Recording started

[... wait a few seconds ...]

UI: Stopping recording...
⏹️ Stopping recording...
📁 Audio file exists: /data/user/0/.../cache/recording_1234567890.3gp
📊 File size: 5234 bytes
✅ Audio data loaded: 5234 bytes
UI: Recording stopped. Data size: 5234 bytes

UI: Playing audio (5234 bytes)...
▶️ Playing audio: 5234 bytes
📁 Playback file created: /data/user/0/.../cache/playback_1234567891.3gp (5234 bytes)
🔊 Playback started (duration: 3000ms)
UI: Playback started
✅ Playback completed
```

### **Problem Indicators:**

#### **Issue 1: Permission Denied**

```
❌ Error starting recording: Permission denied
```

**Solution**: Check microphone permission

```bash
# Grant permission manually
adb shell pm grant com.example.testkotlinmultiplatform android.permission.RECORD_AUDIO
```

#### **Issue 2: File Size is 0 or Very Small**

```
📊 File size: 0 bytes
❌ Audio file does not exist!
```

**Possible Causes**:

- Recording stopped too quickly (record for at least 1-2 seconds)
- Microphone permission not granted
- Emulator microphone not configured

#### **Issue 3: Recording Fails to Start**

```
❌ Error starting recording: [error message]
UI: Failed to start recording
```

**Check**:

- Microphone permission granted?
- Another app using microphone?
- Emulator audio settings correct?

#### **Issue 4: Playback Fails**

```
❌ Playback error: what=-38, extra=0
```

**Possible Causes**:

- Corrupted audio file
- Wrong audio format
- File not written correctly

---

## 🔧 Quick Fixes

### Fix 1: Check Permissions

```bash
# Check current permissions
adb shell dumpsys package com.example.testkotlinmultiplatform | grep permission

# Grant microphone permission
adb shell pm grant com.example.testkotlinmultiplatform android.permission.RECORD_AUDIO

# Verify it worked
adb shell pm list permissions -g | grep -A 10 MICROPHONE
```

### Fix 2: Check Emulator Audio Settings

1. Click **"..."** in emulator toolbar
2. Go to **Settings → Microphone**
3. Ensure: **"Virtual microphone uses host audio input"** is ENABLED
4. Try different input device if available

### Fix 3: Test Mac Microphone

```bash
# Test if Mac mic is working
# Record a test file
adb shell am start -n com.example.testkotlinmultiplatform/.MainActivity

# Or test with system recorder
# In emulator: Open "Sound Recorder" app and test
```

### Fix 4: Clear Cache and Restart

```bash
# Clear app cache
adb shell pm clear com.example.testkotlinmultiplatform

# Reinstall app
adb uninstall com.example.testkotlinmultiplatform
./gradlew assembleDebug -x lint
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### Fix 5: Cold Boot Emulator

1. Android Studio → **Tools → Device Manager**
2. Click dropdown arrow next to your emulator
3. Select **"Cold Boot Now"**
4. Wait for emulator to fully restart
5. Try recording again

---

## 🐛 Common Issues & Solutions

### Issue: "Audio recorded! (X bytes)" shows, but no playback

**Diagnosis**: Audio is being recorded but playback fails

**Check Logcat for**:

```
▶️ Playing audio: [size] bytes
❌ Playback error: ...
```

**Solution**:

- Audio format might be corrupted
- Try recording for longer (5+ seconds)
- Check if file size is reasonable (should be > 1000 bytes for 1 second)

### Issue: Recording state doesn't change

**Diagnosis**: UI not updating properly

**Check Logcat for**:

```
UI: Starting recording...
[No response from service]
```

**Solution**:

- Check if startRecording() is being called
- Look for exceptions in logcat
- Verify service is initialized

### Issue: Buttons are disabled/greyed out

**Possible Causes**:

- `audioData` is null (no recording made yet)
- `isRecording` state is stuck
- Permission not granted

**Solution**:

- Check UI state in logcat: "Audio recorded! (X bytes)"
- Verify recording completed successfully
- Check permission status

---

## 📝 Manual Testing Checklist

- [ ] App launches without crashes
- [ ] Permission dialog appears on first launch
- [ ] "Microphone Permission: Granted" shows at bottom
- [ ] "Start Recording" button is enabled
- [ ] Button changes to "Stop Recording" when tapped
- [ ] Recording status shows "Recording..." with red icon
- [ ] Stop button works after 3-5 seconds
- [ ] Status changes to "Audio recorded! (X bytes)" with green checkmark
- [ ] Byte count is > 1000 (indicates real recording)
- [ ] "Transcribe" button becomes enabled
- [ ] "Play" button becomes enabled
- [ ] Tapping "Play" plays back the audio
- [ ] Can hear your voice in playback

---

## 🎯 Quick Debug Command

Run this to see real-time logging:

```bash
# Clear logcat and watch only our app
adb logcat -c && adb logcat | grep -E "(🎤|⏹️|▶️|✅|❌|⚠️|UI:|TestKotlinMultiplatform)"
```

Then use the app and watch the output!

---

## 💡 What the Logs Tell You

| Log Message                           | Meaning                                            |
| ------------------------------------- | -------------------------------------------------- |
| `🎤 Starting recording to:`           | Recording initialization started                   |
| `✅ Recording started successfully`   | MediaRecorder is now recording                     |
| `⏹️ Stopping recording...`            | Stopping MediaRecorder                             |
| `📁 Audio file exists:`               | File was created successfully                      |
| `📊 File size: X bytes`               | Actual file size (should be > 1000 for real audio) |
| `✅ Audio data loaded: X bytes`       | Data read into memory successfully                 |
| `▶️ Playing audio: X bytes`           | Starting playback                                  |
| `🔊 Playback started (duration: Xms)` | MediaPlayer started (duration = audio length)      |
| `✅ Playback completed`               | Audio finished playing                             |
| `❌ Error ...`                        | Something went wrong - read the error message      |

---

## 🚀 Next Steps

1. **Install the updated APK** (with logging)
2. **Open Logcat** in Android Studio
3. **Test the recording flow**
4. **Share the logcat output** if it's not working

The logs will tell us exactly what's happening and where it's failing!

---

## 📞 If Still Not Working

Share the logcat output showing:

1. Starting recording
2. Stopping recording
3. Attempting to play

Example:

```bash
adb logcat | grep -E "(🎤|⏹️|▶️|✅|❌|UI:)" > microphone_debug.log
```

Then check the `microphone_debug.log` file for the complete flow.
