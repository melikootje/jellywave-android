#!/bin/bash
# JellyWave Android App Log Capture Script

ADB="/home/meliko/Android/Sdk/platform-tools/adb"
PACKAGE="com.jellywave"
LOG_FILE="/tmp/jellywave_logcat.log"

echo "JellyWave Log Capture Script"
echo "============================"
echo ""
echo "Waiting for device connection..."

# Wait for device to connect
while true; do
    DEVICE=$($ADB devices | grep -E "^\s*[a-zA-Z0-9]+" | head -1 | awk '{print $1}')
    if [ ! -z "$DEVICE" ]; then
        echo "Device found: $DEVICE"
        break
    fi
    sleep 1
done

echo ""
echo "Getting device info..."
$ADB -s "$DEVICE" shell getprop ro.build.version.release
$ADB -s "$DEVICE" shell getprop ro.product.model

echo ""
echo "Checking if app is installed..."
$ADB -s "$DEVICE" shell pm list packages | grep $PACKAGE

echo ""
echo "Clearing previous logs..."
$ADB -s "$DEVICE" logcat -c

echo ""
echo "Capturing real-time logs (Press Ctrl+C to stop)..."
echo "Saving to: $LOG_FILE"
echo ""

# Capture logs to file and display
$ADB -s "$DEVICE" logcat *:S $PACKAGE:V | tee "$LOG_FILE" &
LOGCAT_PID=$!

# Also watch for app crash
sleep 2
echo ""
echo "Checking for recent app errors in system log..."
$ADB -s "$DEVICE" logcat -d | grep -i "jellywave\|crash\|fatal\|exception" | tail -20

# Keep logcat running
wait $LOGCAT_PID
