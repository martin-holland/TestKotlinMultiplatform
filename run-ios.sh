#!/bin/bash

# iOS App Runner Script
# This script builds the Kotlin framework and opens Xcode for iOS development

set -e

echo "🔨 Building iOS Framework..."
./gradlew linkDebugFrameworkIosSimulatorArm64

echo ""
echo "✅ Framework built successfully!"
echo ""
echo "📱 Opening Xcode project..."
open iosApp/iosApp.xcodeproj

echo ""
echo "✨ Next steps in Xcode:"
echo "  1. Select 'iosApp' scheme"
echo "  2. Choose an iOS Simulator (iPhone 15, etc.)"
echo "  3. Click the Play button (⌘R)"
echo ""
echo "The app will launch in the iOS Simulator!"

