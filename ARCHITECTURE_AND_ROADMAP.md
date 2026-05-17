# 📐 OSINTARIA Architecture Deep Dive & Implementation Roadmap

---

## Part 1: Current Architecture Review

### Layer 1: Presentation (UI Layer)
```
┌─────────────────────────────────────────────────────┐
│           Jetpack Compose UI Layer                   │
├──────────────────┬──────────────────┬──────────────┤
│  ScanScreen      │ TrainScreen      │ HistoryScreen│
│  (Placeholder)   │ (Placeholder)    │ (Placeholder)│
├──────────────────┼──────────────────┼──────────────┤
│ SystemScreen                                        │
│ (Placeholder)                                       │
└─────────────────────────────────────────────────────┘
                      ↓
           Navigation Controller
                      ↓
```

**Status:** ✅ Framework complete, screens pending

---

### Layer 2: ViewModel Layer
```
┌─────────────────────────────────────────────────────┐
│                 ViewModels (TBD)                     │
├──────────────────┬──────────────────┬──────────────┤
│  ScanViewModel   │ TrainViewModel   │ HistoryVM    │
│  (To create)     │ (To create)      │ (To create)  │
└─────────────────────────────────────────────────────┘
         ↓ StateFlow/SharedFlow ↓
```

**Status:** ⚠️ Planned but not implemented

---

### Layer 3: Domain Layer (Use Cases)
```
┌─────────────────────────────────────────────────────┐
│              Use Cases / Interactors                 │
├──────────────────┬──────────────────┬──────────────┤
│ RecognitionUC    │ EnrollSubjectUC  │ SearchArchUI │
│ SynthesisUC      │                  │              │
└─────────────────────────────────────────────────────┘
         ↓ Coroutines ↓
```

**Status:** ⚠️ Interfaces defined, implementations pending

---

### Layer 4: Data Layer (Repositories & ML)
```
┌──────────────────────────────────────────────────────────┐
│                   Repository Layer                        │
├──────────────────────┬──────────────────┬────────────────┤
│  FaceEmbeddingRepo   │ SubjectRepo      │ LlmRepo        │
│  CameraRepo          │ ArAnchorRepo     │                │
└──────────────────────┴──────────────────┴────────────────┘
         ↓                    ↓                    ↓
    ┌─────────────────┬──────────────────┬─────────────────┐
    │  ML Kit         │  TensorFlow      │  MediaPipe LLM  │
    │  Face Detection │  MobileFaceNet   │  Gemma 2B-IT    │
    │  (Real-time)    │  Embedding (GPU) │  (On-device)    │
    └─────────────────┴──────────────────┴─────────────────┘
                           ↓
    ┌──────────────────────────────────────────────────────┐
    │  Room Database (SQLCipher encrypted)                │
    │  ├─ SubjectTable (name, role, department, notes)    │
    │  ├─ EmbeddingTable (subjectId, 128-dim vector)      │
    │  └─ ScanEventTable (timestamp, matched face, etc.)  │
    └──────────────────────────────────────────────────────┘
```

**Status:** ✅ ML components complete, DB schema defined, repos pending

---

### Layer 5: Dependency Injection
```
┌──────────────────────────────────────────────────────┐
│            Hilt Dependency Injection                  │
├──────────────────────────────────────────────────────┤
│  AppModule (provides ML helpers)                     │
│  DatabaseModule (provides AppDatabase)              │
│  RepositoryModule (provides repositories)           │
│  MlModule (provides ML inference pipelines)         │
└──────────────────────────────────────────────────────┘
```

**Status:** ✅ AppModule complete, others pending

---

## Part 2: Data Flow Diagrams

### User Scans a Face (Happy Path)
```
┌─────────────────────────────────────────────────────────────────┐
│ User opens ScanScreen                                            │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ CameraX starts frame stream (30 fps)                            │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ Each frame → FaceDetectorHelper.detectFaces()                   │
│ Output: List<Pair<trackingId, bounding_box>>                   │
└─────────────────────────────────────────────────────────────────┘
                             ↓ if faces detected
┌─────────────────────────────────────────────────────────────────┐
│ For each detected face:                                          │
│ 1. Crop face from frame → 112x112 RGB                           │
│ 2. FaceEmbeddingHelper.getEmbedding(bitmap)                     │
│    Output: FloatArray[128]                                       │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ EmbeddingMatcher.findMatch(embedding)                           │
│ - Query database for all stored embeddings                      │
│ - Calculate cosine similarity with each                         │
│ - Find best match (threshold: 0.72)                             │
│ Output: RecognitionResult(subjectId, confidence, timestamp)     │
└─────────────────────────────────────────────────────────────────┘
                             ↓ if match found
┌─────────────────────────────────────────────────────────────────┐
│ SubjectRepo.getSubject(subjectId)                               │
│ Load full subject data from database                             │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ LlmInferenceHelper.synthesizeBio(subject)                        │
│ - Generate prompt from subject metadata                         │
│ - Run Gemma 2B-IT inference                                     │
│ - Stream output character-by-character                          │
│ Output: Flow<String> "John Smith is a senior engineer..."       │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ UI renders glassmorphic panel in AR:                             │
│ ┌─────────────────────────────────────────────────────────┐    │
│ │ [OSINTARIA Logo] ─────────────────────────────────────  │    │
│ │ John Smith                                              │    │
│ │ Senior Engineer | Engineering Dept                      │    │
│ │ ───────────────────────────────────────────────────────  │    │
│ │ "John Smith is a senior engineer with 8 years of       │    │
│ │ experience in AR/ML systems. Currently leading the     │    │
│ │ computer vision team."                                  │    │
│ │                                                         │    │
│ │ [CONFIDENCE: 94%] [LOCATION: ...] [EXPORT]             │    │
│ └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ ScanEventDao.insert(ScanEventEntity)                            │
│ Log: timestamp, subjectId, confidence, lat/long (if enabled)   │
└─────────────────────────────────────────────────────────────────┘
```

---

### User Enrolls a New Subject (Training Flow)
```
┌─────────────────────────────────────────────────────────────────┐
│ User opens TrainScreen                                           │
│ Enters: Name, Role, Department, Tags, Notes                     │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ "Capture 3+ angles" guidance overlay                             │
│ User rotates head: front, left, right                           │
│ Each angle → 5-10 frames captured                               │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ For each captured frame:                                         │
│ 1. FaceDetectorHelper detects face                              │
│ 2. FaceEmbeddingHelper generates embedding (128-dim)            │
│ 3. Store embedding temporally (in memory)                       │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ Average embeddings from all angles                               │
│ Result: Single canonical embedding per subject                 │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ SubjectRepo.insertSubject(subject)                              │
│ → SubjectEntity inserted in Room DB (encrypted)                 │
│ Return: subjectId                                                │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ EmbeddingDao.insert(FaceEmbeddingEntity)                         │
│ - subjectId (foreign key)                                       │
│ - vector (serialized FloatArray[128])                           │
│ - createdAt timestamp                                            │
└─────────────────────────────────────────────────────────────────┘
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│ Success! Show confirmation                                       │
│ "Subject enrolled: John Smith"                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Part 3: Implementation Roadmap (Next 4 Weeks)

### Week 1: Screen Infrastructure & ViewModels

#### Slice 1.1: Create ViewModel Base Classes
**Time:** 1.5 hours
```
File: ui/common/BaseViewModel.kt
- Create abstract ViewModel with common error handling
- Add LoadingState, ErrorState management
- Integrate Logger
```

#### Slice 1.2: ScanViewModel
**Time:** 2 hours
```
File: ui/scan/ScanViewModel.kt
- Manage face detection frame stream
- Track current subject recognition state
- Handle camera permissions
- Emit UI state via StateFlow
```

#### Slice 1.3: TrainViewModel
**Time:** 2 hours
```
File: ui/train/TrainViewModel.kt
- Manage enrollment subject data
- Track capture progress (angle 1/2/3)
- Embedding averaging logic
- Insert to repository
```

#### Slice 1.4: HistoryViewModel & SystemViewModel
**Time:** 2 hours each
```
File: ui/history/HistoryViewModel.kt
File: ui/system/SystemViewModel.kt
```

**Checkpoint:** All ViewModels created, compile successfully

---

### Week 2: Screen UIs (Jetpack Compose)

#### Slice 2.1: ScanScreen
**Time:** 4 hours
```
Components:
- CameraX preview (full screen)
- Face detection bounding box overlays
- Glassmorphic recognition panel (animated)
- Top status bar (recognition state, confidence)
- Bottom action bar (record, export, settings)
```

#### Slice 2.2: TrainScreen
**Time:** 3 hours
```
Components:
- Subject metadata form (name, role, dept, tags)
- Angle capture progress indicator
- Camera preview with angle guidance
- Embedding count indicator
- Confirm/Cancel buttons
```

#### Slice 2.3: HistoryScreen
**Time:** 2 hours
```
Components:
- Search bar (subject name/role)
- Lazy column of scan events
- Each event: subject photo, timestamp, confidence
- Filter by date range
```

#### Slice 2.4: SystemScreen
**Time:** 2 hours
```
Components:
- Database encryption status
- Biometric unlock toggle
- Model info (FaceNet version, LLM version)
- Privacy settings
- Clear history button
```

**Checkpoint:** All screens render, navigation works, placeholder data displays

---

### Week 3: Integration & Data Flow

#### Slice 3.1: Connect ScanScreen → Recognition Pipeline
**Time:** 3 hours
```
- CameraX frame callback → FaceDetectorHelper
- Detected faces → FaceEmbeddingHelper
- Embeddings → EmbeddingMatcher
- Match → LlmInferenceHelper synthesis
- Result → UI state update
- Log → ScanEventDao
```

#### Slice 3.2: Connect TrainScreen → Enrollment
**Time:** 2 hours
```
- Capture frames → embedding generation
- Average embeddings
- Insert subject + embeddings to DB
- Update UI with success
```

#### Slice 3.3: Connect HistoryScreen → Database Queries
**Time:** 2 hours
```
- Search bar → filter subjects
- Fetch scan events from DB
- Lazy load with pagination
- Filter by date
```

#### Slice 3.4: Connect SystemScreen → Settings
**Time:** 2 hours
```
- Encryption status check
- Biometric setup flow
- Model version display
- Privacy setting persistence
```

**Checkpoint:** Full end-to-end flow works (scan a subject, see match, view history)

---

### Week 4: Testing & Optimization

#### Slice 4.1: Unit Tests
**Time:** 2 hours
```
Test files:
- ml/FaceDetectorHelperTest.kt
- ml/FaceEmbeddingHelperTest.kt
- ml/EmbeddingMatcherTest.kt
- util/LoggerTest.kt
- domain/model/RecognitionResultTest.kt
```

#### Slice 4.2: Instrumented Tests
**Time:** 3 hours
```
Test files:
- data/db/AppDatabaseTest.kt
- data/db/SubjectDaoTest.kt
- data/db/EmbeddingDaoTest.kt
- data/repository/SubjectRepositoryTest.kt
```

#### Slice 4.3: Performance Profiling
**Time:** 2 hours
```
Profile:
- Face detection latency (target < 50ms)
- Embedding generation latency (target < 150ms)
- Matching speed (target < 10ms)
- Database query speed (target < 15ms)
- LLM synthesis time (target < 1.5s)
```

#### Slice 4.4: Polish & Bug Fixes
**Time:** 2 hours
```
- Fix any UI jank
- Optimize animations
- Improve error messages
- Add accessibility labels
- Test on low-end device (if available)
```

**Final Checkpoint:** App is production-ready, all tests pass, performance meets targets

---

## Part 4: Critical Dependencies to Add

These need to be added to `build.gradle.kts` for screen implementation:

```kotlin
dependencies {
    // Already present ✓
    // implementation("androidx.camera:camera-camera2:1.3.4")
    // implementation("androidx.camera:camera-lifecycle:1.3.4")
    
    // NEW: Testing utilities
    testImplementation("org.mockito:mockito-kotlin:5.1.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    
    // NEW: Database testing
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    
    // NEW: UI testing
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.6.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.6.0")
}
```

---

## Part 5: Database Schema (Ready for Implementation)

### SubjectEntity
```kotlin
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val department: String,
    val tags: String,  // Comma-separated
    val notes: String,
    val lastLocation: String,
    val createdAt: Long,
    val updatedAt: Long
)
```

### FaceEmbeddingEntity
```kotlin
@Entity(
    tableName = "embeddings",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FaceEmbeddingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val vector: String,  // JSON serialized FloatArray[128]
    val captureAngle: String,  // "FRONT", "LEFT", "RIGHT"
    val createdAt: Long
)
```

### ScanEventEntity
```kotlin
@Entity(
    tableName = "scan_events",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ScanEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val confidence: Float,
    val latitude: Double?,
    val longitude: Double?,
    val scanTimestamp: Long
)
```

---

## Part 6: File Structure After Implementation

```
Osintaria/
├── app/
│   ├── src/main/java/com/osintaria/
│   │   ├── ui/
│   │   │   ├── scan/
│   │   │   │   ├── ScanScreen.kt ← NEW
│   │   │   │   ├── ScanViewModel.kt ← NEW
│   │   │   │   └── components/
│   │   │   ├── train/
│   │   │   │   ├── TrainScreen.kt ← NEW
│   │   │   │   ├── TrainViewModel.kt ← NEW
│   │   │   │   └── components/
│   │   │   ├── history/
│   │   │   │   ├── HistoryScreen.kt ← NEW
│   │   │   │   ├── HistoryViewModel.kt ← NEW
│   │   │   │   └── components/
│   │   │   ├── system/
│   │   │   │   ├── SystemScreen.kt ← NEW
│   │   │   │   ├── SystemViewModel.kt ← NEW
│   │   │   │   └── components/
│   │   │   ├── common/
│   │   │   │   └── BaseViewModel.kt ← NEW
│   │   │   └── theme/ ✓ EXISTS
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── RecognitionResult.kt
│   │   │   │   └── Subject.kt
│   │   │   └── usecase/
│   │   │       ├── RecognitionUseCase.kt ← NEW
│   │   │       ├── EnrollSubjectUseCase.kt ← NEW
│   │   │       └── SearchArchiveUseCase.kt ← NEW
│   │   ├── data/
│   │   │   ├── repository/
│   │   │   │   ├── SubjectRepository.kt ← NEW
│   │   │   │   ├── FaceEmbeddingRepository.kt ← NEW
│   │   │   │   ├── ScanEventRepository.kt ← NEW
│   │   │   │   └── LlmRepository.kt ← NEW
│   │   │   └── model/ ✓ EXISTS
│   │   ├── di/ ✓ EXISTS (needs expansion)
│   │   │   ├── AppModule.kt ✓
│   │   │   ├── DatabaseModule.kt ← NEW
│   │   │   ├── RepositoryModule.kt ← NEW
│   │   │   └── MlModule.kt ← NEW
│   │   └── ml/ ✓ EXISTS (complete)
│   ├── src/test/java/com/osintaria/ ← NEW
│   │   ├── ml/
│   │   ├── util/
│   │   └── domain/
│   └── src/androidTest/java/com/osintaria/ ← EXPAND
│       ├── data/
│       └── ui/
├── CODE_REVIEW_REPORT.md ✓ EXISTS
├── TECHNICAL_ENHANCEMENTS.md ✓ EXISTS
└── IMMEDIATE_ACTION.md ✓ EXISTS
```

---

## Part 7: Testing Strategy

### Unit Test Coverage Target: 80%
- ML components: 100% (critical path)
- Repositories: 85%
- ViewModels: 70%
- Use cases: 85%

### Instrumented Test Coverage Target: 60%
- Database DAOs: 90%
- Integration tests: 50%
- UI navigation: 70%

### Performance Benchmarks
```
Face Detection: 30-50ms (target < 60ms)
Embedding Gen: 100-150ms (target < 200ms)
Matching: 5-10ms (target < 15ms)
LLM Synthesis: 800-1200ms (target < 1.5s)
DB Query: 8-15ms (target < 30ms)
```

---

## Summary

| Phase | Duration | Slices | Deliverable |
|-------|----------|--------|-------------|
| Week 1 | 9.5h | 1.1-1.4 | All ViewModels created |
| Week 2 | 11h | 2.1-2.4 | All screens rendered |
| Week 3 | 9h | 3.1-3.4 | Full feature integration |
| Week 4 | 9h | 4.1-4.4 | Tests + optimization |
| **Total** | **38.5h** | **16 slices** | **Production-ready app** |

Follow SKILL.md incremental-implementation pattern for each slice.

---

**Status: Ready for development**  
**Next: Start Week 1, Slice 1.1**

