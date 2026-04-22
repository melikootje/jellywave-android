# JellyWave App - Quick Debug Setup

## Current Status
✅ APK built successfully
⚠️ No Android device currently connected to adb

## Quick Start (3 Steps)

### 1. Connect Device
**Physical Device:**
- Go to: Settings → System → Developer Options → USB Debugging (toggle ON)
- Connect USB cable to computer
- Tap "Allow" on the device prompt
- Verify: `/home/meliko/Android/Sdk/platform-tools/adb devices -l`

**Android Emulator:**
- Launch Android Studio → Virtual Device Manager → Start Emulator
- Wait for full boot
- Verify: `/home/meliko/Android/Sdk/platform-tools/adb devices -l`

### 2. Install App
```bash
/home/meliko/Android/Sdk/platform-tools/adb install -r \
  /home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk
```

### 3. View Logs
```bash
# Option A: Automatic (recommended)
bash /home/meliko/jellyfinfrontendseerr/capture_logs.sh

# Option B: Manual real-time logs
/home/meliko/Android/Sdk/platform-tools/adb logcat -s com.jellywave:V

# Option C: Quick diagnostics
bash /home/meliko/jellyfinfrontendseerr/diagnose.sh
```

## Available Scripts

| Script | Purpose |
|--------|---------|
| `capture_logs.sh` | Continuous log capture with device auto-detection |
| `diagnose.sh` | Quick health check (device, app installed, crashes) |

## Manual ADB Commands

```bash
# List all connected devices
/home/meliko/Android/Sdk/platform-tools/adb devices -l

# Install APK
/home/meliko/Android/Sdk/platform-tools/adb install -r <APK_PATH>

# Launch app
/home/meliko/Android/Sdk/platform-tools/adb shell am start -n com.jellywave/.presentation.MainActivity

# View logs
/home/meliko/Android/Sdk/platform-tools/adb logcat -s com.jellywave

# Clear logs
/home/meliko/Android/Sdk/platform-tools/adb logcat -c

# Get last 50 lines
/home/meliko/Android/Sdk/platform-tools/adb logcat -d | tail -50

# Check if app is installed
/home/meliko/Android/Sdk/platform-tools/adb shell pm list packages | grep jellywave

# Check if app is running
/home/meliko/Android/Sdk/platform-tools/adb shell ps | grep jellywave

# Uninstall app
/home/meliko/Android/Sdk/platform-tools/adb uninstall com.jellywave
```

## What to Look For in Logs

**Good signs:**
```
D/com.jellywave: JellyWave app initialized
D/com.jellywave: MainActivity onCreate
D/com.jellywave: ExoPlayer instance created
```

**Bad signs:**
```
E/com.jellywave: FATAL EXCEPTION
E/com.jellywave: NullPointerException
E/com.jellywave: cannot find symbol
E/AndroidRuntime: CRASH
```

## Known Limitations (Stubbed Features)

These won't work because Jellyfin SDK is unavailable:
- ❌ Jellyfin server connection
- ❌ Music library loading
- ❌ Authentication with real servers
- ❌ Recommendations from MusicSeerr/SoulSync
- ❌ Lyrics fetching

These WILL work:
- ✅ App navigation (all screens)
- ✅ UI/theme rendering
- ✅ Settings storage
- ✅ Offline mode UI
- ✅ Player controls

## Common Issues & Fixes

**"App crashes immediately after launch"**
- Check logs: `bash diagnose.sh`
- Look for Hilt DI errors
- Verify Android API level 30+

**"App installs but won't start"**
- Check: `adb shell am start -n com.jellywave/.presentation.MainActivity` (wait for output)
- Check logs for permission errors

**"Logs show but nothing appears"**
- App might be stuck on splash screen
- Check: `adb shell ps | grep jellywave`
- Try: `adb shell am force-stop com.jellywave` then reinstall

**"ADB command not found"**
- Use full path: `/home/meliko/Android/Sdk/platform-tools/adb`

## File Locations

```
APKs:          /home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/
Source code:   /home/meliko/jellyfinfrontendseerr/app/src/
Scripts:       /home/meliko/jellyfinfrontendseerr/
Docs:          DEBUGGING.md (this directory)
```

## Next Steps

1. Connect your device
2. Run: `bash /home/meliko/jellyfinfrontendseerr/diagnose.sh`
3. Share any error messages
4. Use `capture_logs.sh` to debug further

Happy debugging! 🎵
