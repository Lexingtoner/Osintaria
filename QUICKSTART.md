# OSINTARIA Quick Start Guide

## Environment Setup

### 1. System Requirements
- **OS**: Windows, macOS, or Linux
- **Android Studio**: 2024.1.0 or later
- **Java**: JDK 11 or 17
- **Android SDK**:
  - compileSdk: 35
  - minSdk: 26 (ARCore requirement)
  - targetSdk: 35
- **Gradle**: 8.0+
- **Kotlin**: 2.0.21

### 2. Clone & Initialize
```bash
# Clone the repository
git clone <repo-url> osintaria
cd osintaria

# Open in Android Studio
open -a "Android Studio" .
```

### 3. Build Project
```bash
# Sync Gradle (will download all dependencies)
./gradlew sync

# Build debug APK
./gradlew assembleDebug

# Build and install on device
./gradlew installDebug
```

## Model Setup

### Download ML Models

#### MobileFaceNet Embedding Model
1. Download from: https://github.com/sirius-ai/MobileFaceNet_TF/releases
   - File: `mobile_face_net.tflite` (~4MB)
2. Create directory: `app/src/main/assets/models/`
3. Place file there:
   ```
   app/src/main/assets/models/mobile_face_net.tflite
   ```

#### Gemma 2B-IT LLM
- **Automatic Download**: On first app launch, the LLM (~1.5GB) downloads automatically
- **Location**: `${context.filesDir}/mediapipe/gemma-2b-it-cpu-int4.bin`
- **Note**: Requires Wi-Fi connection during initial download
- **Development Tip**: Pre-download on emulator to save build time:
  ```bash
  # Run app, wait for download to complete
  adb shell pm grant com.osintaria.app android.permission.INTERNET
  ```

## Device Setup

### Permissions
The app requests the following permissions:
- `CAMERA` — Essential for face detection
- `ACCESS_FINE_LOCATION` — Optional (if user enables location tagging)
- `USE_BIOMETRIC` — For database encryption key unlock

### Hardware Requirements
- **RAM**: 4GB minimum (6GB+ recommended)
- **Storage**: 3GB+ free (for LLM model cache)
- **Processor**: ARM64 or x86_64
- **Camera**: Rear-facing preferred for AR

### Supported Devices
- Tested: Pixel 6+, OnePlus 9, Samsung Galaxy S21+
- Works on: Android 8.0+ (API 26+)

## Running the App

### Via Android Studio
1. Connect device via USB (enable Developer Mode)
2. Select device in "Connected Devices" dropdown
3. Click "Run" (Green play button)
4. Wait for APK to install and launch

### Via Command Line
```bash
# List connected devices
adb devices

# Install debug build
./gradlew installDebug

# Launch app
adb shell am start -n com.osintaria.app/.MainActivity

# View logs
adb logcat | grep osintaria
```

## Development Workflow

### Hot Reload
- Jetpack Compose enables fast preview updates
- File → Settings → Preview: Enable "Preview all Composables"
- Changes to `.kt` files reload automatically in Preview

### Database Inspection
```bash
# Access local database (if unencrypted for debug)
adb shell
run-as com.osintaria.app
cd databases/
sqlite3 osintaria.db
```

### Debug Face Recognition
- System Status shows real-time latency (top-left HUD)
- Enable verbose logging in System Settings

### Custom Match Threshold
1. Open System → Settings (gear icon)
2. Adjust "Match Threshold" slider (default 0.72)
3. Lower = more permissive, Higher = stricter

## Troubleshooting

### Build Fails: "Unknown dependency: libs.plugins.ksp"
**Solution**: 
```bash
./gradlew --refresh-dependencies
./gradlew build
```

### App Crashes on Launch
**Check Logcat**:
```bash
adb logcat -s osintaria
```
Common issues:
- Missing `mobile_face_net.tflite` → Add to `app/src/main/assets/models/`
- No GPU support → Falls back to CPU automatically
- Insufficient RAM → Close background apps

### Camera Permission Denied
```bash
adb shell pm grant com.osintaria.app android.permission.CAMERA
```

### LLM Download Hangs
- Ensure **stable Wi-Fi connection**
- Check `/data/data/com.osintaria.app/files/mediapipe/` directory exists
- Clear app cache: Settings → Apps → OSINTARIA → Storage → Clear Cache

### Face Not Detected
- Ensure **good lighting** (>50 lux)
- Keep face **within frame** (>12% of screen width)
- Face **centered** in screen

### Slow Inference
- Check device thermal status (Logcat shows throttling)
- Reduce "Scan Speed" in settings to lower processor load
- Close background apps to free RAM

## Testing

### Unit Tests
```bash
# Run all unit tests
./gradlew test

# Run specific test class
./gradlew test --tests=com.osintaria.ml.EmbeddingMatcherTest
```

### Instrumented Tests (on device)
```bash
# Run all instrumented tests
./gradlew connectedAndroidTest

# Connect device first
adb devices
./gradlew connectedAndroidTest
```

### Manual Testing Checklist
- [ ] App launches without crash
- [ ] Camera permission requested and granted
- [ ] Face detection works in good lighting
- [ ] Test subject enrollment (5 angles)
- [ ] Recognition accuracy > 90% for trained subjects
- [ ] AR panel appears and animates smoothly
- [ ] Bio text streams with typing effect
- [ ] Settings persist after app restart
- [ ] Database encrypts/decrypts properly

## Code Structure Best Practices

### Adding a New Feature

1. **Domain Layer** (`domain/`): Define use case logic
   ```kotlin
   class MyFeatureUseCase @Inject constructor(
       private val repo: MyRepository
   ) {
       suspend operator fun invoke(): Result = ...
   }
   ```

2. **Data Layer** (`data/`): Implement repository
   ```kotlin
   class MyRepository @Inject constructor(
       private val dao: MyDao
   ) { ... }
   ```

3. **UI ViewModel** (`ui/*/ViewModel.kt`): State management
   ```kotlin
   @HiltViewModel
   class MyViewModel @Inject constructor(
       private val useCase: MyFeatureUseCase
   ) : ViewModel() { ... }
   ```

4. **UI Composable** (`ui/*/Screen.kt`)
   ```kotlin
   @Composable
   fun MyScreen(viewModel: MyViewModel = hiltViewModel()) { ... }
   ```

5. **Update AndroidManifest.xml** if new permissions needed

6. **Run Tests**:
   ```bash
   ./gradlew test connectedAndroidTest
   ```

## Performance Profiling

### CPU Profiler
1. Android Studio → Profiler (View → Tool Windows → Profiler)
2. Run app, select device
3. Focus on `onCameraFrame()` and `recognizeFace()` latency
4. Target: <100ms per frame at 30 fps

### GPU Profiler
- Android Studio → GPU Profiler
- Monitor canvas rendering latency
- Target: <33ms per frame (30 fps)

### Memory Leaks
```bash
# Check for leaks: Android Studio → Profiler
# Memory tab → Capture heap dump
# Analyze for LeakCanary warnings
```

## Release Build

```bash
# Sign and build release APK
./gradlew assembleRelease

# APK location
app/build/outputs/apk/release/app-release.apk

# Install on device
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Support & Resources

- **Documentation**: See `README.md` in project root
- **Issue Tracker**: GitHub Issues
- **ML Kit Docs**: https://developers.google.com/ml-kit
- **ARCore Docs**: https://developers.google.com/ar
- **Jetpack Compose**: https://developer.android.com/jetpack/compose

---

**Happy coding! 🚀**

