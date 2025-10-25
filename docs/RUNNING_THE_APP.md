# Running Your Kotlin Multiplatform App

This guide explains how to run your app on both Android and iOS platforms.

---

## 🤔 Important: Android Studio vs Xcode

**Android Studio** can:

- ✅ Edit all shared Kotlin code (commonMain)
- ✅ Edit Android-specific code (androidMain)
- ✅ Edit iOS-specific code (iosMain)
- ✅ Build Android APKs
- ✅ Run Android apps in emulator/device
- ✅ Build iOS frameworks
- ❌ **Cannot run iOS apps** (needs Xcode)

**Xcode** is required to:

- Run iOS apps in the simulator
- Run iOS apps on physical devices
- Debug iOS-specific issues
- Access iOS UI tools

---

## 📱 How to Run on Android

### Method 1: Using Android Studio (Recommended)

1. **Open the project in Android Studio**

   - File → Open → Select `TestKotlinMultiplatform`

2. **Select Android configuration**

   - Look at the top toolbar
   - In the configuration dropdown, select **"composeApp"** or **"app"**
   - Make sure it shows an Android target (not iOS)

3. **Choose a device**

   - Click the device dropdown next to the configuration
   - Select an Android emulator or connected device

4. **Run the app**
   - Click the green Play button (▶️) or press `Ctrl+R` (⌘R on Mac)
   - The app will install and launch

### Method 2: Using Terminal

```bash
# Build the APK
./gradlew assembleDebug -x lint

# Install on connected device/emulator (if adb is in PATH)
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk

# Or manually install the APK from:
# composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

---

## 🍎 How to Run on iOS

### Important: iOS apps MUST be run from Xcode

Android Studio can build the iOS framework but **cannot** run iOS apps. Here's the correct process:

### Method 1: Using the Helper Script (Easiest)

```bash
./run-ios.sh
```

This will:

1. Build the iOS framework
2. Open Xcode automatically
3. Show you the next steps

### Method 2: Manual Steps

1. **Build the iOS Framework** (in Terminal or Android Studio Terminal)

   ```bash
   ./gradlew linkDebugFrameworkIosSimulatorArm64
   ```

2. **Open Xcode**

   ```bash
   open iosApp/iosApp.xcodeproj
   ```

   Or double-click `iosApp/iosApp.xcodeproj` in Finder

3. **In Xcode:**

   - Select **"iosApp"** scheme (top bar, next to device selector)
   - Choose an iOS Simulator: **iPhone 15** or **iPhone 15 Pro** (recommended)
   - Click the **Play button** (▶️) or press `⌘R`

4. **Wait for build**
   - Xcode will compile the Swift wrapper
   - The iOS Simulator will launch
   - Your app will appear!

---

## 🔄 Typical Development Workflow

### For Android Development:

```
1. Open project in Android Studio
2. Edit code (commonMain or androidMain)
3. Click Run ▶️
4. App runs immediately
```

### For iOS Development:

```
1. Open project in Android Studio (for editing Kotlin code)
2. Edit code (commonMain or iosMain)
3. Terminal: ./gradlew linkDebugFrameworkIosSimulatorArm64
4. Open Xcode: open iosApp/iosApp.xcodeproj
5. Run from Xcode ▶️
```

### For Both Platforms:

```
1. Edit shared code in Android Studio (commonMain)
2. Test on Android: Run ▶️ in Android Studio
3. Test on iOS: Run ./run-ios.sh then Run ▶️ in Xcode
```

---

## ⚙️ Run Configurations in Android Studio

### Android Configuration (Works)

- **Name**: "composeApp" or "app"
- **Type**: Android App
- **Module**: composeApp
- **Status**: ✅ Can run directly from Android Studio

### iOS Configuration (Don't Use in Android Studio)

- **Name**: "iosApp"
- **Type**: iOS Application
- **Status**: ❌ Cannot run from Android Studio (use Xcode instead)

### How to Remove/Ignore iOS Run Config in Android Studio:

1. Run → Edit Configurations
2. Select the iOS configuration
3. Click the `-` button to remove it
4. Or just ignore it and use Xcode for iOS

---

## 🐛 Troubleshooting

### Problem: "iOS app doesn't launch from Android Studio"

**Solution**: This is expected! Android Studio cannot run iOS apps.

- Use Xcode to run iOS apps
- Use the `./run-ios.sh` script for convenience

### Problem: "Cannot find Xcode project"

**Solution**: Make sure you're opening the right file:

```bash
open iosApp/iosApp.xcodeproj  # Correct ✅
# NOT iosApp/iosApp.xcworkspace
```

### Problem: "iOS Simulator not found"

**Solution**:

1. Open Xcode
2. Xcode → Settings → Platforms
3. Install iOS Simulators
4. Make sure Command Line Tools are set: Xcode → Settings → Locations

### Problem: "Framework not found"

**Solution**: Build the framework first:

```bash
./gradlew linkDebugFrameworkIosSimulatorArm64
```

### Problem: "Android emulator not showing"

**Solution**:

1. Tools → Device Manager in Android Studio
2. Create a new virtual device (Pixel 5 or Pixel 6 recommended)
3. Start the emulator
4. Run your app

---

## 📊 Platform Comparison

| Feature             | Android Studio | Xcode  |
| ------------------- | -------------- | ------ |
| Edit Kotlin code    | ✅ Yes         | ❌ No  |
| Edit shared UI      | ✅ Yes         | ❌ No  |
| Run Android app     | ✅ Yes         | ❌ No  |
| Run iOS app         | ❌ No          | ✅ Yes |
| Debug Android       | ✅ Yes         | ❌ No  |
| Debug iOS           | ❌ Limited     | ✅ Yes |
| Build iOS framework | ✅ Yes         | ✅ Yes |

---

## 🎯 Quick Reference

### Android Commands:

```bash
# Run from Android Studio: Click ▶️

# Or from terminal:
./gradlew assembleDebug -x lint
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### iOS Commands:

```bash
# Easy way:
./run-ios.sh

# Manual way:
./gradlew linkDebugFrameworkIosSimulatorArm64
open iosApp/iosApp.xcodeproj
# Then click ▶️ in Xcode
```

### Both Platforms:

```bash
# Build both
./gradlew assembleDebug linkDebugFrameworkIosSimulatorArm64 --parallel
```

---

## ✅ Summary

**For Android**: Use Android Studio ▶️ button - works perfectly!

**For iOS**:

1. Build in Android Studio (or terminal)
2. Run from Xcode

This is the standard workflow for Kotlin Multiplatform projects and is working as designed. Android Studio is excellent for Kotlin development, but iOS apps need Xcode to run.

---

## 🚀 Tips

1. **Keep both IDEs open**: Android Studio for Kotlin code, Xcode for iOS testing
2. **Use the helper script**: `./run-ios.sh` automates the iOS workflow
3. **Test on Android first**: Faster iteration cycle
4. **Test on iOS regularly**: Catch platform-specific issues early
5. **Use Git**: Commit before testing on different platforms

Happy coding! 🎉
