# OSINTARIA — AR Person Recognition Android App

Production-grade AR face recognition system built with Kotlin + Jetpack Compose, featuring on-device ML and LLM synthesis.

## 📁 Project Structure

```
app/
├── src/main/java/com/osintaria/
│   ├── di/                    # Dependency injection (Hilt)
│   │   ├── AppModule.kt
│   │   └── DatabaseModule.kt
│   ├── utils/                # Utility classes
│   ├── data/                  # Data layer
│   │   ├── db/               # Room database + DAOs
│   │   ├── model/            # Entity classes
│   │   └── repository/       # Repository pattern
│   ├── domain/               # Domain layer (clean arch)
│   │   ├── model/            # Domain models
│   │   └── usecase/          # Business logic
│   ├── ml/                   # Machine Learning
│   │   ├── FaceDetectorHelper.kt
│   │   ├── FaceEmbeddingHelper.kt
│   │   ├── EmbeddingMatcher.kt
│   │   └── LlmInferenceHelper.kt
│   ├── ar/                   # AR components
│   │   └── FaceAnchorTracker.kt
│   ├── ui/                   # UI layer (Compose)
│   │   ├── theme/
│   │   ├── scan/
│   │   ├── train/
│   │   ├── history/
│   │   ├── system/
│   │   └── components/
│   └── MainActivity.kt
├── build.gradle.kts          # Module dependencies
└── AndroidManifest.xml       # Permissions & metadata
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 35 (compileSdk)
- Minimum SDK 26 (ARCore requirement)
- Kotlin 2.0.21

### Setup

1. **Clone & Open Project**
   ```bash
   git clone <repo>
   cd Osintaria
   open -a "Android Studio" .
   ```

2. **Build & Dependencies**
   ```bash
   ./gradlew build
   ```

3. **Download ML Models**
   - Place `mobile_face_net.tflite` in `app/src/main/assets/models/`
   - Download from: https://github.com/sirius-ai/MobileFaceNet_TF
   - Gemma 2B-IT will download automatically on first run (~1.5GB)

4. **Run on Device**
   ```bash
   ./gradlew installDebug
   ```

## 📱 Features

### Scan Screen
- Real-time face detection via ML Kit (30 fps)
- Face embedding matching with cosine similarity
- AR info panel overlay with glassmorphic design
- LLM-synthesized bio text with typing effect
- Latency display and system status monitoring

### Train Screen
- 5-angle guided enrollment (FRONT, LEFT_45, RIGHT_45, UP_15, DOWN_15)
- Real-time face detection feedback
- Progress visualization
- Secure embedding storage in encrypted database

### Archive Screen
- Subject search and filtering (PUBLIC/PRIVATE/TRAINED)
- Scan history visualization
- Subject detail view

### System Config
- Privacy controls (anonymousScan, incognitoMode)
- ML threshold tuning (cosine similarity)
- LLM settings (verbosity, memory limit)
- Performance optimization toggles

## 🔐 Security Architecture

### Data Encryption
- **Database**: SQLCipher AES-256 encryption with biometric-protected keys
- **Embeddings**: Non-reversible 128-dim vectors (mathematically irreversible to face images)
- **Keys**: Stored in Android Keystore, protected via BiometricPrompt

### Privacy-First Design
- **No raw faces stored**: Only normalized embeddings + bounding box coordinates
- **Anonymous mode**: Strip GPS metadata and subject linkage when enabled
- **Local processing**: All ML inference and LLM run on-device (no cloud required)

## 🧠 ML Model Info

### Face Detection
- **Library**: Google ML Kit Face Detection
- **Throughput**: ~30 fps on mid-range devices
- **Output**: 68-point mesh, tracking IDs, normalization

### Face Embedding
- **Model**: MobileFaceNet (`mobile_face_net.tflite`)
- **Input**: 112×112 RGB normalized frames
- **Output**: 128-dim L2-normalized vectors
- **Acceleration**: GPU delegate with 2-thread CPU fallback

### Embedding Matching
- **Algorithm**: Cosine similarity
- **Threshold**: 0.72 (tunable via settings)
- **Lookup**: O(n) linear scan on device, LRU cache for tracking

### LLM Synthesis
- **Model**: Gemma 2B-IT (MediaPipe LLM Inference API)
- **Quantization**: INT4 (~1.5GB, downloaded once)
- **Latency**: ~2-3s per 40-word synopsis
- **Prompt**: Guided to generate factual 2-sentence bio

## 🛠️ Technology Stack

| Layer | Libraries |
|-------|-----------|
| **UI** | Jetpack Compose 2024.06, Material3 |
| **Camera** | CameraX 1.3.4 (ImageAnalysis) |
| **AR** | ARCore 1.44.0, Sceneform 2.2.x |
| **ML** | ML Kit, TensorFlow Lite 2.14, MediaPipe LLM |
| **Data** | Room 2.6, SQLCipher 4.5 |
| **DI** | Hilt 2.51 |
| **Async** | Kotlin Coroutines + Flow |
| **Security** | AndroidKeyStore, EncryptedSharedPreferences |

## 📊 Performance Targets

- **Face Detection**: 30 fps @ 640p (YUV_420_888)
- **Embedding Inference**: ~100ms per face (GPU-accelerated)
- **Embedding Lookup**: <10ms for 1000 subjects
- **LLM Synthesis**: ~100-200ms initial latency + streaming
- **Memory Footprint**: ~300-400MB peak (embeddings + models)

### Optimization Techniques
- Frame throttling (every Nth frame for recognition)
- Kalman-smoothing for bbox tracking
- GPU delegate with FP16 precision
- LRU caching of recent embeddings
- Adaptive thermal throttling

## 🔧 Configuration

### build.gradle.kts Dependencies
```kotlin
implementation("org.tensorflow:tensorflow-lite:2.14.0")
implementation("org.tensorflow:tensorflow-lite-gpu:2.14.0")
implementation("com.google.mlkit:face-detection:16.1.6")
implementation("com.google.mediapipe:tasks-genai:0.10.14")
implementation("androidx.room:room-runtime:2.6.1")
implementation("net.zetetic:android-database-sqlcipher:4.5.4")
implementation("com.google.dagger:hilt-android:2.51.1")
```

### Proguard Rules
The app includes `proguard-rules.pro` to keep ML models and Hilt-generated code.

## 🧪 Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Debug build
./gradlew installDebugTest
```

## 📝 License

All ML models used are open-source (Apache 2.0 / MIT).  
No biometric data is transmitted off-device by default.  
Embeddings are mathematically non-reversible to original face images.

## �� Contributing

For feature requests or bug reports, please open an issue.

---

**Status**: Alpha 0.1.0 | **Last Updated**: May 2026

