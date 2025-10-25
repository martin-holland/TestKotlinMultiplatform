# 🚀 Quick Start Guide

## TL;DR - How to Run Your App

### 📱 Run on Android (from Android Studio)

```
1. Open project in Android Studio
2. Select "composeApp" from top dropdown
3. Choose Android device/emulator
4. Click green ▶️ button
✅ Done!
```

### 🍎 Run on iOS (requires Xcode)

```
1. In Terminal: ./run-ios.sh
2. Xcode will open automatically
3. Select iPhone simulator
4. Click ▶️ button in Xcode
✅ Done!
```

---

## ❌ What Went Wrong in Your Case

You tried to run the **iOS configuration** from Android Studio, which doesn't work. Here's why:

### What You Did:

- Selected "iosApp" run configuration in Android Studio
- Clicked Run ▶️
- Got error about iOS Simulator

### Why It Failed:

- **Android Studio cannot run iOS apps** (by design)
- It can only build iOS frameworks
- iOS apps must be run from Xcode

### ✅ The Fix:

Use the **Android configuration** in Android Studio for testing, and use **Xcode** for iOS.

---

## 🎯 Correct Setup in Android Studio

### Step 1: Check Your Run Configuration

Look at the top toolbar in Android Studio:

```
[composeApp ▼] [Pixel 5 API 34 ▼] ▶️ 🐛
     ^               ^              ^
   Config        Device          Run
```

Make sure the **left dropdown** shows:

- ✅ **"composeApp"** or **"app"** (Android) - THIS WORKS!
- ❌ **"iosApp"** (iOS) - Don't use this in Android Studio

### Step 2: Select Android Device

The **middle dropdown** should show:

- Android emulator (e.g., "Pixel 5 API 34")
- Or a connected Android device

### Step 3: Run!

Click the **green play button** ▶️

---

## 📝 How to Remove iOS Configuration (Optional)

If the iOS configuration is confusing you, remove it:

1. **Run → Edit Configurations...**
2. Select **"iosApp"** in the left panel
3. Click the **minus (-)** button at the top
4. Click **OK**

Now you'll only see the Android configuration!

---

## 🔄 My Recommended Workflow

### For Quick Testing (Android Only):

```bash
# Just use Android Studio normally
1. Edit code
2. Click ▶️
3. Test in Android emulator
```

### For Both Platforms:

```bash
# 1. Test on Android (fast iteration)
   Click ▶️ in Android Studio

# 2. Test on iOS (when needed)
   ./run-ios.sh
   Click ▶️ in Xcode
```

### When Editing Shared Code:

```bash
# Your changes in commonMain affect BOTH platforms
1. Edit in Android Studio
2. Test on Android first (faster)
3. Then test on iOS (./run-ios.sh)
```

---

## 💡 Pro Tips

1. **Keep Android Studio for all Kotlin editing**

   - Best Kotlin support
   - Great code completion
   - Can edit all platform code

2. **Only use Xcode for running iOS**

   - Don't edit Kotlin in Xcode
   - Just build and run
   - Use for iOS-specific debugging

3. **Use the helper script**

   ```bash
   ./run-ios.sh
   ```

   It's the fastest way to test on iOS!

4. **Test Android first, iOS second**
   - Android is faster to test
   - Catch bugs early in shared code
   - Then verify on iOS

---

## 🆘 Emergency Troubleshooting

### Android App Won't Run?

```bash
# Clean and rebuild
./gradlew clean
./gradlew assembleDebug -x lint

# Make sure emulator is running
# Tools → Device Manager → Start emulator
```

### iOS Helper Script Not Working?

```bash
# Make it executable
chmod +x run-ios.sh

# Or run commands manually
./gradlew linkDebugFrameworkIosSimulatorArm64
open iosApp/iosApp.xcodeproj
```

### Still Confused?

Read the detailed guide: **[RUNNING_THE_APP.md](RUNNING_THE_APP.md)**

---

## ✅ Summary

**Android Studio**:

- Use for: Editing ALL Kotlin code ✅
- Use for: Running Android app ✅
- Don't use for: Running iOS app ❌

**Xcode**:

- Use for: Running iOS app ✅
- Don't use for: Editing Kotlin code ❌

**The error you saw is normal!** Android Studio simply cannot run iOS apps. That's what Xcode is for.

---

## 🎉 You're All Set!

Your project works perfectly! Just remember:

- **Android** → Android Studio ▶️
- **iOS** → `./run-ios.sh` then Xcode ▶️

Both platforms share 95% of the code, so most of your work happens in Android Studio editing the shared code in `commonMain`! 🚀
