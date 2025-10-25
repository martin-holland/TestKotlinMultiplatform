#!/bin/bash

echo "🔨 Building Android APK..."
./gradlew assembleDebug -x lint || { echo "Build failed"; exit 1; }

echo ""
echo "📱 Installing APK on device..."
adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk || { echo "Install failed"; exit 1; }

echo ""
echo "📋 Clearing logcat..."
adb logcat -c

echo ""
echo "✅ Ready to test! Open the app and go to Microphone tab."
echo ""
echo "🔍 Watching logs (press Ctrl+C to stop):"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
adb logcat | grep -E "(🎤|⏹️|▶️|✅|❌|🔍|UI:)"
