# Building JellyWave

Complete guide to building JellyWave from source.

## Prerequisites

### Required
- **Android SDK** - API 30 (Android 11) minimum, API 35 (Android 15) recommended
- **Java Development Kit** - JDK 17 or higher
- **Gradle** - 8.7+ (wrapper included)
- **Kotlin** - 2.0 (configured in build.gradle.kts)

### Optional
- **Android Studio** - Recommended IDE
- **Git** - For cloning repository
- **adb (Android Debug Bridge)** - For installing on devices

## Setup

### 1. Install Android SDK

**Linux:**
```bash
# Using Android Studio
# Go to Settings → Appearance & Behavior → System Settings → Android SDK
# Install SDK Platform 30+

# Or manually (sdkmanager)
~/Android/Sdk/tools/bin/sdkmanager "platforms;android-35" "build-tools;35.0.0"
```

**macOS:**
```bash
brew install android-sdk
# Configure environment
export ANDROID_SDK_ROOT=~/Library/Android/sdk
```

**Windows:**
Download from [Android Studio](https://developer.android.com/studio)

### 2. Set Environment Variables

Add to `~/.bashrc` or `~/.zshrc`:
```bash
export ANDROID_SDK_ROOT=/path/to/Android/Sdk
export GRADLE_HOME=/path/to/gradle
export PATH=$PATH:$ANDROID_SDK_ROOT/tools:$ANDROID_SDK_ROOT/platform-tools
```

Verify:
```bash
adb version
gradle --version
java -version
```

### 3. Clone Repository

```bash
git clone https://github.com/username/jellywave.git
cd jellywave
```

## Building

### Command Line Build

**Debug Build (Libre Flavor):**
```bash
./gradlew assembleDebugLibre
# Output: app/build/outputs/apk/libre/debug/app-libre-*.apk
```

**Debug Build (All Architectures):**
```bash
./gradlew assembleDebug
# Outputs:
# - arm64-v8a: modern phones
# - armeabi-v7a: older phones, Rockbox
# - x86_64: emulators
# - universal: all architectures
```

**Release Build:**
```bash
# Requires keystore configuration (see Signing section)
./gradlew assembleRelease
```

**Build Options:**
```bash
# Verbose output
./gradlew assembleDebug --info

# Skip tests
./gradlew assembleDebug --exclude-task test

# Parallel compilation
./gradlew assembleDebug --parallel

# Offline mode (no network)
./gradlew assembleDebug --offline

# Fresh build
./gradlew clean assembleDebug

# Specific configuration
./gradlew assembleDebug -Pandroid.enableBuildConfigFields=false
```

### Android Studio

1. **Open Project:**
   - File → Open
   - Select jellywave directory
   - Wait for Gradle sync

2. **Select Build Variant:**
   - Bottom left → Build Variants
   - Choose: `libreDebug` or `proprietaryDebug`
   - Choose: `arm64-v8a`, `armeabi-v7a`, or `universal`

3. **Build:**
   - Build → Build Bundle(s)/APK(s) → Build APK(s)
   - Or: Run → Build

4. **Run on Device:**
   - Run → Run 'app'
   - Select connected device or emulator

## Flavors

### Libre (F-Droid)
- Optimized for F-Droid distribution
- No proprietary dependencies
- Uses only open-source libraries

```bash
./gradlew bundleLibreRelease
# Output: app/build/outputs/bundle/libre/release/app-libre-release.aab
```

### Proprietary
- Includes Google Play Services
- Chromecast support enabled
- Additional monetization APIs

```bash
./gradlew bundleProprietaryRelease
```

## ABI Splits

Android splits APKs by CPU architecture for smaller downloads:

| ABI | Devices | Use Case |
|-----|---------|----------|
| `arm64-v8a` | 99% modern phones | Primary |
| `armeabi-v7a` | Older devices, Rockbox, DAPs | Legacy/Specialized |
| `x86_64` | Tablets, emulators | Development |
| `universal` | All (larger) | Testing |

**Install specific ABI:**
```bash
# Find APK
adb install -r app/build/outputs/apk/libre/debug/app-libre-arm64-v8a-debug.apk

# Or universal
adb install -r app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk
```

## Signing

### Create Keystore

```bash
keytool -genkey -v -keystore jellywave.keystore \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -alias jellywave

# You'll be prompted for:
# - Password (remember this!)
# - Name, Organization, Location, etc.
```

### Configure in gradle.properties

Create/edit `gradle.properties`:
```properties
RELEASE_STORE_FILE=jellywave.keystore
RELEASE_STORE_PASSWORD=your_password
RELEASE_KEY_ALIAS=jellywave
RELEASE_KEY_PASSWORD=your_password
```

**WARNING:** Don't commit gradle.properties with passwords!

### Build Signed Release

```bash
./gradlew assembleLibreRelease

# APK will be signed and ready for release
# app/build/outputs/apk/libre/release/app-libre-release.apk
```

### Verify Signature

```bash
jarsigner -verify -verbose -certs app/build/outputs/apk/libre/release/app-libre-release.apk
```

## Troubleshooting

### Build Fails: "SDK not found"

```bash
# Set ANDROID_SDK_ROOT
export ANDROID_SDK_ROOT=~/Android/Sdk

# Or create local.properties
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
```

### Build Fails: "Unsupported Java version"

```bash
# Check Java version
java -version

# Requires JDK 17+
# Install from java.oracle.com or package manager

# Or set in gradle.properties
org.gradle.java.home=/path/to/jdk17
```

### Build Fails: "Failed to resolve Jellyfin SDK"

Expected - Jellyfin SDK 0.9.0 not available in public repos.
- Implementation is stubbed
- See README.md for details
- SDK integration ready when available

### Build Fails: Memory

```bash
# Increase heap size in gradle.properties
org.gradle.jvmargs=-Xmx4g

# Or command line
./gradlew assembleDebug -Dorg.gradle.jvmargs="-Xmx4g"
```

### Build Fails: Network timeout

```bash
# Increase timeout
./gradlew assembleDebug --info --gradle-user-home=/tmp/gradle_cache

# Or use offline mode if dependencies cached
./gradlew assembleDebug --offline
```

### Slow Build

**Speed up builds:**
```bash
# In gradle.properties
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.vfs.watch=true
org.gradle.workers.max=8

# Use faster SDK
# Reduce number of build variants tested
```

## Advanced

### Custom Build Properties

Edit `app/build.gradle.kts`:

```kotlin
// Change target/min SDK
android {
    compileSdk = 35
    defaultConfig {
        minSdk = 30
        targetSdk = 35
    }
}

// Add custom build type
buildTypes {
    create("staging") {
        isDebuggable = true
        applicationIdSuffix = ".staging"
    }
}
```

### Dependency Updates

Check for updates:
```bash
./gradlew dependencyUpdates
```

Update specific dependency in `libs.versions.toml`:
```toml
[versions]
room = "2.7"  # was 2.6
```

Then:
```bash
./gradlew clean build
```

### ProGuard Configuration

Edit `app/proguard-rules.pro`:
```
-keep class com.jellywave.** { *; }
-keepclassmembers class com.jellywave.** { *; }

# Keep Jellyfin SDK
-keep class org.jellyfin.** { *; }

# Keep Retrofit
-keep interface com.jellywave.data.remote.** { *; }
-keepclassmembers interface com.jellywave.data.remote.** { *; }
```

### Lint Configuration

Create `lint.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<lint>
    <issue id="NewApi" severity="error" />
    <issue id="MissingPermission" severity="error" />
    <issue id="ObsoleteSdkInt" severity="warning" />
</lint>
```

Run lint:
```bash
./gradlew lint
```

## CI/CD

### GitHub Actions

Create `.github/workflows/build.yml`:
```yaml
name: Build

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    - uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - run: chmod +x gradlew
    - run: ./gradlew build
    - run: ./gradlew lint
    
    - uses: actions/upload-artifact@v3
      with:
        name: apk
        path: app/build/outputs/apk/
```

### Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Coverage
./gradlew jacocoTestReport
```

## Distribution

### Google Play

1. Sign app with release keystore
2. Prepare store listing
3. Create app on Play Console
4. Upload signed AAB (Android App Bundle)
5. Configure rollout

### F-Droid

```bash
# F-Droid uses Libre flavor
./gradlew bundleLibreRelease

# Submit to F-Droid:
# 1. Fork fdroiddata repo
# 2. Add metadata/com.jellywave.libre/build.yml
# 3. Submit merge request
```

### GitHub Releases

```bash
# Create release
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0

# On GitHub: Create release from tag
# Upload APK/AAB files
```

## Performance Optimization

### Build Time

```bash
# Gradle properties (gradle.properties)
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.vfs.watch=true
org.gradle.workers.max=8

# Result: ~30% faster builds
```

### App Size

```bash
# Enable shrinking
android {
    buildTypes {
        release {
            minifyEnabled = true
            shrinkResources = true
        }
    }
}

# Result: ~40% smaller APK
```

### Runtime Performance

- Use ProGuard/R8 optimization
- Enable hardware acceleration
- Profile with Android Profiler
- Test on real devices

## Support

- [Android Build System](https://developer.android.com/build)
- [Gradle Documentation](https://docs.gradle.org/)
- [Kotlin Compiler Options](https://kotlinlang.org/docs/compiler-options.html)
- [Android SDK Documentation](https://developer.android.com/reference)

---

Happy building! 🚀
