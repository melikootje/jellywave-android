#!/bin/bash
# JellyWave App Diagnostics - Run this to check for common issues

ADB="/home/meliko/Android/Sdk/platform-tools/adb"

echo "JellyWave App Diagnostics"
echo "========================="
echo ""

# Check if adb is available
if ! command -v $ADB &> /dev/null; then
    echo "❌ ADB not found at: $ADB"
    exit 1
fi

# Check device connection
DEVICE=$($ADB devices -l 2>/dev/null | grep -v "List of devices" | grep -v "^$" | awk '{print $1}' | head -1)
if [ -z "$DEVICE" ] || [ "$DEVICE" = "List" ]; then
    echo "⚠️  No device connected"
    echo ""
    echo "To connect a device:"
    echo "  - Physical device:"
    echo "    1. Enable USB debugging (Settings → Developer Options)"
    echo "    2. Connect via USB cable"
    echo "    3. Approve 'Allow USB debugging' prompt on device"
    echo "  - Android Emulator:"
    echo "    1. Launch Android Studio"
    echo "    2. Open AVD Manager and start an emulator"
    echo "    3. Wait for it to fully boot"
    echo ""
    echo "Check connection with: $ADB devices -l"
    echo ""
    echo "Then run this script again."
    exit 0
fi

echo "✓ Device found: $DEVICE"
echo ""

# Check if app is installed
if ! $ADB -s "$DEVICE" shell pm list packages | grep -q "com.jellywave"; then
    echo "❌ App not installed on device"
    echo "Install with:"
    echo "  $ADB install /home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk"
    exit 0
fi

echo "✓ App installed (com.jellywave)"
echo ""

# Check if app is running
if $ADB -s "$DEVICE" shell ps | grep -q "com.jellywave"; then
    echo "✓ App is running"
else
    echo "⚠️  App is not running. Starting..."
    $ADB -s "$DEVICE" shell am start -n com.jellywave/.presentation.MainActivity
    sleep 2
fi

echo ""
echo "Recent App Logs (last 30 lines):"
echo "================================"
$ADB -s "$DEVICE" logcat -d -s com.jellywave | tail -30

echo ""
echo "Checking for Crashes/Errors:"
echo "============================="
CRASH_LOG=$($ADB -s "$DEVICE" logcat -d | grep -i "jellywave\|fatal\|crash\|exception" | tail -10)

if [ -z "$CRASH_LOG" ]; then
    echo "✓ No crashes detected"
else
    echo "❌ Issues found:"
    echo "$CRASH_LOG"
fi

echo ""
echo "System Info:"
echo "============"
echo "Android Version: $($ADB -s "$DEVICE" shell getprop ro.build.version.release)"
echo "Device Model: $($ADB -s "$DEVICE" shell getprop ro.product.model)"
echo "API Level: $($ADB -s "$DEVICE" shell getprop ro.build.version.sdk)"

echo ""
echo "To capture real-time logs:"
echo "  bash /home/meliko/jellyfinfrontendseerr/capture_logs.sh"
