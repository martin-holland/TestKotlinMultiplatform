#!/bin/bash

echo "📱 iOS Device Testing Helper"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Check if device is connected
if ! system_profiler SPUSBDataType 2>/dev/null | grep -q "iPhone\|iPad"; then
    echo "⚠️  No iOS device detected!"
    echo ""
    echo "Please:"
    echo "  1. Connect your iPhone/iPad via USB"
    echo "  2. Unlock the device"
    echo "  3. Tap 'Trust This Computer' if prompted"
    echo ""
    exit 1
fi

echo "✅ iOS device detected!"
echo ""

# Build the framework
echo "🔨 Building iOS framework..."
./gradlew linkDebugFrameworkIosSimulatorArm64 || {
    echo "❌ Build failed!"
    exit 1
}

echo ""
echo "✅ Framework built successfully!"
echo ""

# Open Xcode
echo "📱 Opening Xcode..."
echo ""
echo "Next steps in Xcode:"
echo "  1. Select your physical device from the device dropdown"
echo "     (should show your iPhone/iPad name, NOT 'Simulator')"
echo "  2. Click the Play button (▶️) or press ⌘R"
echo "  3. Wait for the app to install and launch"
echo "  4. Test the microphone in the app!"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

open iosApp/iosApp.xcodeproj

