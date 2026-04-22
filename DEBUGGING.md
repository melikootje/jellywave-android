# JellyWave Android App - Debugging Guide

## App Package Info
- **Package Name**: com.jellywave
- **Min SDK**: 30
- **Target SDK**: 35
- **Version**: Debug build

## Available APK Files
Located in: `/home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/`

**Libre Flavor (F-Droid):**
- `app-libre-universal-debug.apk` (All devices)
- `app-libre-arm64-v8a-debug.apk` (Modern devices)
- `app-libre-armeabi-v7a-debug.apk` (Rockbox/DAP)
- `app-libre-x86_64-debug.apk` (Emulator)

**Proprietary Flavor (Chromecast):**
- `app-proprietary-universal-debug.apk`
- `app-proprietary-arm64-v8a-debug.apk`
- `app-proprietary-armeabi-v7a-debug.apk`
- `app-proprietary-x86_64-debug.apk`

## Installation

### Step 1: Connect Device/Emulator
```bash
# Physical device: Enable USB debugging, connect via USB
# Emulator: Launch Android emulator before running these commands

# Verify connection
/home/meliko/Android/Sdk/platform-tools/adb devices
```

### Step 2: Install APK
```bash
# Universal APK (recommended)
/home/meliko/Android/Sdk/platform-tools/adb install -r \
  /home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk
```

### Step 3: Run Log Capture
```bash
# Automated script (recommended)
bash /home/meliko/jellyfinfrontendseerr/capture_logs.sh

# OR manually
/home/meliko/Android/Sdk/platform-tools/adb logcat -s com.jellywave
```

### Step 4: Launch App
```bash
# Via adb
/home/meliko/Android/Sdk/platform-tools/adb shell am start -n com.jellywave/.presentation.MainActivity

# OR tap app icon on device
```

## Common Issues & Solutions

### Issue: App crashes on startup
**Logs to check:**
```bash
/home/meliko/Android/Sdk/platform-tools/adb logcat *:E | grep -i "jellywave\|fatal\|crash"
```

**Common causes:**
- Missing Jellyfin server URL (app expects ServerSetupScreen)
- Hilt DI initialization failure
- Runtime permissions not granted

### Issue: "App stopped" message
**Get full crash log:**
```bash
/home/meliko/Android/Sdk/platform-tools/adb logcat -d | tail -100
```

### Issue: No logs appearing
**Verify app package:**
```bash
/home/meliko/Android/Sdk/platform-tools/adb shell pm list packages | grep jellywave
```

**Check if app is running:**
```bash
/home/meliko/Android/Sdk/platform-tools/adb shell ps | grep jellywave
```

## Known Issues (Stubbed Features)

These features are stubbed and won't connect to actual Jellyfin servers:
- Jellyfin API calls (SDK unavailable)
- Music library loading
- Server authentication
- Recommendations (MusicSeerr/SoulSync)
- Lyrics fetching

**What DOES work:**
- UI navigation and screens
- Local database (Room)
- Offline mode UI
- Settings
- Player controls (without actual media)

## Manual Log Commands

```bash
# Clear logs
/home/meliko/Android/Sdk/platform-tools/adb logcat -c

# Real-time logs (JellyWave only)
/home/meliko/Android/Sdk/platform-tools/adb logcat -s com.jellywave:V

# All logs with errors highlighted
/home/meliko/Android/Sdk/platform-tools/adb logcat | grep -E "JellyWave|Error|Exception|Crash"

# Save to file
/home/meliko/Android/Sdk/platform-tools/adb logcat > /tmp/jellywave_full.log

# Get last N lines
/home/meliko/Android/Sdk/platform-tools/adb logcat -d | tail -50

# Filter by priority
/home/meliko/Android/Sdk/platform-tools/adb logcat *:S com.jellywave:V
# (Suppress all except JellyWave verbose)
```

## Expected App Flow

1. **Launch** → MainActivity
2. **Check login status** → isLoggedIn Flow
3. **Show ServerSetupScreen** if not logged in
4. **Enter Jellyfin URL** → (stub returns success)
5. **Login** → (stub returns dummy token)
6. **Show HomeScreen** → (empty - no music data because SDK stubbed)
7. **Navigate tabs** → Library, Settings, Player

## Next Steps for Full Debugging

Once you connect a device and see the logs:
1. Share the error messages
2. Check if crashes occur at specific screens
3. Verify Timber logging is working
4. Check for missing permissions

Setup is complete. Ready to debug when device is connected!
