# JellyWave Android Music Player - Debug & Setup Guide

## 🚀 Quick Start (30 seconds)

```bash
bash /home/meliko/jellyfinfrontendseerr/setup.sh
```

Then:
1. Connect your Android device (USB debug mode or emulator)
2. Choose "7. Full setup (Check → Install → Launch → Logs)"
3. Watch the app logs in real-time

---

## 📁 Available Tools

### Interactive Setup
- **`setup.sh`** ⭐ RECOMMENDED
  - Menu-driven interface
  - Auto-detects connected devices
  - One-command install & launch
  - Real-time log viewer
  - Run: `bash setup.sh`

### Automated Tools
- **`diagnose.sh`** - Quick health check
  - Checks device connection
  - Verifies app installation
  - Shows recent logs
  - Detects crashes
  - Run: `bash diagnose.sh`

- **`capture_logs.sh`** - Continuous logging
  - Auto-waits for device connection
  - Captures all JellyWave logs
  - Saves to file
  - Run: `bash capture_logs.sh`

### Documentation
- **`DEBUGGING.md`** - Complete debugging guide
- **`DEBUG_QUICK_START.md`** - Quick reference
- **`README.md`** - This file

---

## 📋 Pre-Setup Checklist

### For Physical Android Device
- [ ] Enable Developer Options (Settings → About → tap Build 7x)
- [ ] Enable USB Debugging (Developer Options → USB Debugging)
- [ ] Connect USB cable to computer
- [ ] Allow "USB Debugging" prompt on device
- [ ] Verify: `/home/meliko/Android/Sdk/platform-tools/adb devices -l`

### For Android Emulator
- [ ] Launch Android Studio
- [ ] Open AVD Manager
- [ ] Start an emulator
- [ ] Wait for full boot
- [ ] Verify: `/home/meliko/Android/Sdk/platform-tools/adb devices -l`

---

## 🎯 Usage Scenarios

### Scenario 1: First-Time Setup
```bash
bash /home/meliko/jellyfinfrontendseerr/setup.sh
# Choose option 7 (Full setup)
```

### Scenario 2: Install & Debug
```bash
bash /home/meliko/jellyfinfrontendseerr/setup.sh
# Choose option 2 or 3 (Install)
# Choose option 6 (View logs)
```

### Scenario 3: Quick Diagnostics
```bash
bash /home/meliko/jellyfinfrontendseerr/diagnose.sh
```

### Scenario 4: Continuous Monitoring
```bash
bash /home/meliko/jellyfinfrontendseerr/capture_logs.sh
```

---

## 📱 Available APKs

**Location:** `/home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/`

| Flavor | Architecture | File | Size |
|--------|-------------|------|------|
| Libre | Universal | `app-libre-universal-debug.apk` | 69M |
| Libre | ARM64 | `app-libre-arm64-v8a-debug.apk` | 69M |
| Libre | ARMv7 | `app-libre-armeabi-v7a-debug.apk` | 69M |
| Libre | x86_64 | `app-libre-x86_64-debug.apk` | 69M |
| Proprietary | Universal | `app-proprietary-universal-debug.apk` | 69M |
| Proprietary | ARM64 | `app-proprietary-arm64-v8a-debug.apk` | 69M |
| Proprietary | ARMv7 | `app-proprietary-armeabi-v7a-debug.apk` | 69M |
| Proprietary | x86_64 | `app-proprietary-x86_64-debug.apk` | 69M |

**Recommendation:** Use `app-*-universal-debug.apk` for compatibility with any device.

---

## 🔧 Manual Commands

### Device Management
```bash
# List connected devices
/home/meliko/Android/Sdk/platform-tools/adb devices -l

# Restart adb
/home/meliko/Android/Sdk/platform-tools/adb kill-server
/home/meliko/Android/Sdk/platform-tools/adb start-server
```

### App Installation
```bash
# Install APK
/home/meliko/Android/Sdk/platform-tools/adb install -r \
  /home/meliko/jellyfinfrontendseerr/app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk

# Uninstall app
/home/meliko/Android/Sdk/platform-tools/adb uninstall com.jellywave

# Check if installed
/home/meliko/Android/Sdk/platform-tools/adb shell pm list packages | grep jellywave
```

### App Execution
```bash
# Launch app
/home/meliko/Android/Sdk/platform-tools/adb shell am start -n \
  com.jellywave/.presentation.MainActivity

# Kill app
/home/meliko/Android/Sdk/platform-tools/adb shell am force-stop com.jellywave

# Check if running
/home/meliko/Android/Sdk/platform-tools/adb shell ps | grep jellywave
```

### Logging
```bash
# Real-time logs (JellyWave only)
/home/meliko/Android/Sdk/platform-tools/adb logcat -s com.jellywave:V

# Real-time logs (all apps)
/home/meliko/Android/Sdk/platform-tools/adb logcat

# Save logs to file
/home/meliko/Android/Sdk/platform-tools/adb logcat > /tmp/jellywave.log

# Get last 100 lines
/home/meliko/Android/Sdk/platform-tools/adb logcat -d | tail -100

# Clear logs
/home/meliko/Android/Sdk/platform-tools/adb logcat -c

# Filter for errors
/home/meliko/Android/Sdk/platform-tools/adb logcat -d | grep -i "error\|crash\|fatal"
```

---

## ⚠️ Common Issues

| Issue | Solution |
|-------|----------|
| "adb: command not found" | Use full path: `/home/meliko/Android/Sdk/platform-tools/adb` |
| "No device connected" | Enable USB debug, connect device, approve prompt |
| "Installation failed" | Try: `adb uninstall com.jellywave` then reinstall |
| "App won't start" | Check logs: `bash diagnose.sh` |
| "Logs not showing" | Verify app is running: `adb shell ps \| grep jellywave` |
| "Device not found by adb" | Restart adb server: `adb kill-server && adb start-server` |

---

## 🐛 What to Look For in Logs

**Successful Launch:**
```
D/com.jellywave: JellyWave app initialized
D/com.jellywave: MainActivity onCreate
D/com.jellywave: ExoPlayer instance created
```

**Critical Issues:**
```
E/com.jellywave: FATAL EXCEPTION
E/AndroidRuntime: CRASH
E/com.jellywave: NullPointerException
E/Hilt: Dependency injection failed
```

---

## 🔗 Project Structure

```
/home/meliko/jellyfinfrontendseerr/
├── app/build/outputs/apk/          # Built APK files
├── app/src/main/                   # App source code
├── setup.sh                        # Interactive setup (START HERE)
├── diagnose.sh                     # Quick diagnostics
├── capture_logs.sh                 # Log capture
├── DEBUGGING.md                    # Full debugging guide
├── DEBUG_QUICK_START.md            # Quick reference
└── README.md                       # This file
```

---

## ✅ Verification Checklist

After setup:
- [ ] Device shows in `adb devices -l`
- [ ] APK installs without errors
- [ ] App launches successfully
- [ ] Logs show no fatal errors
- [ ] Can navigate between screens
- [ ] Settings screen is accessible

---

## 📞 Support

If you encounter issues:

1. Run diagnostics: `bash diagnose.sh`
2. Capture logs: `bash capture_logs.sh`
3. Share the error messages from logs
4. Check DEBUGGING.md for detailed troubleshooting

---

## 🎵 App Features

**Working:**
- ✅ All UI screens
- ✅ Navigation
- ✅ Settings storage
- ✅ Theme system (Material You 3.5)
- ✅ Player UI (no media playback yet)
- ✅ Offline mode UI

**Stubbed (Jellyfin SDK unavailable):**
- ❌ Jellyfin server connection
- ❌ Music library loading
- ❌ Authentication
- ❌ Recommendations
- ❌ Lyrics fetching

---

## 🚀 Next Steps

1. **Connect device** → USB debug or emulator
2. **Run setup** → `bash setup.sh`
3. **Install & launch** → Choose option 7
4. **Check logs** → Look for errors
5. **Report issues** → Share log messages

Happy debugging! 🎵
