# OSINTARIA — Полный аудит проекта

**Дата аудита:** 2026-05-13  
**Статус:** НАЧАТО ИНКРЕМЕНТАЛЬНОЕ ИСПРАВЛЕНИЕ  
**Методология:** Incremental Implementation (тонкие вертикальные срезы)

---

## 📊 Итоговый статус

| Компонент | Статус | Примечание |
|-----------|--------|-----------|
| **Gradle & Dependencies** | ✅ OK | Все необходимые зависимости присутствуют |
| **DI Layer (AppModule)** | ✅ OK | Hilt конфигурация корректна |
| **DI Layer (DatabaseModule)** | ⚠️ PARTIAL | Missing: MlModule, RepositoryModule |
| **Database Schema** | ✅ OK | SQLCipher + Room настроены правильно |
| **Data Models** | ✅ OK | Entities соответствуют спецификации |
| **ML Layer** | ✅ OK | FaceDetector, Embedding, Matcher реализованы |
| **LLM Integration** | 🔴 STUB | Mock-реализация, нужна MediaPipe LLM |
| **Domain Layer** | ✅ OK | Models и Use Cases на месте |
| **Repository Layer** | ✅ OK | Subject & Embedding repositories работают |
| **UI Components** | ❌ MISSING | Compose компоненты не реализованы |
| **Screens** | ❌ MISSING | ScanScreen, TrainScreen, HistoryScreen отсутствуют |
| **Navigation** | ❌ MISSING | Нет навигационной структуры |
| **AR Layer** | ✅ PARTIAL | FaceAnchorTracker есть, ArOverlayRenderer нет |
| **MainActivity** | 🔴 STUB | Только placeholder текст |
| **Theme** | ⚠️ PARTIAL | Цвета и типография есть, нужны компоненты |

---

## 🔴 Критические проблемы

### 1. **LLM Integration - Mock реализация**
- **Файл:** `ml/LlmInferenceHelper.kt`
- **Проблема:** Используется mock-генерация вместо реальной MediaPipe LLM Inference API
- **Влияние:** ВЫСОКОЕ - критично для AR info panels
- **Решение:** Интегрировать `com.google.mediapipe:tasks-genai:0.10.14`

### 2. **Отсутствуют UI Компоненты**
- **Файлы:** Все в `ui/components/` `ui/scan/` `ui/train/` `ui/history/` `ui/system/`
- **Проблема:** Не реализованы glassmorphic компоненты (ArInfoPanel, GlassCard, NeonButton и т.д.)
- **Влияние:** КРИТИЧЕСКОЕ - нет UI приложения
- **Решение:** Инкрементально реализовать компоненты

### 3. **Нет Navigation**
- **Файл:** `MainActivity.kt`
- **Проблема:** Нет NavHost, нет экранов
- **Влияние:** КРИТИЧЕСКОЕ - нет навигации между экранами
- **Решение:** Добавить Navigation Compose

### 4. **DI Module неполный**
- **Файл:** `di/AppModule.kt`
- **Проблема:** Отсутствуют:
  - `MlModule.kt` (для EmbeddingMatcher)
  - `RepositoryModule.kt`
  - Провайдеры для FaceAnchorTracker
- **Влияние:** СРЕДНЕЕ - приложение скомпилируется, но не все injection-ы будут работать
- **Решение:** Создать недостающие modules

### 5. **Синхронизация конвертации данных**
- **Проблема:** В разных местах разные способы парсинга embeddings (string JSON vs FloatArray)
- **Файлы:** `FaceEmbeddingRepository.kt`, `EmbeddingMatcher.kt`
- **Влияние:** СРЕДНЕЕ - ошибки при парсинге embeddings
- **Решение:** Унифицировать парсинг

---

## 📋 План инкрементальной реализации

### **Increment 0: Исправление фундамента**
- [ ] Создать `MlModule.kt` и `RepositoryModule.kt`
- [ ] Унифицировать парсинг embeddings через расширения
- [ ] Проверить компиляцию
- **Время:** 15 минут

### **Increment 1: LLM Integration**
- [ ] Реализовать правильную MediaPipe LLM инициализацию
- [ ] Добавить streaming text generation
- [ ] Протестировать synthesis
- **Время:** 30 минут

### **Increment 2: Theme & Base Components**
- [ ] Создать OsintariaTheme (Theme.kt)
- [ ] Реализовать базовые компоненты (GlassCard, NeonButton, ScanReticle)
- [ ] Настроить шрифты и палитру
- **Время:** 20 минут

### **Increment 3: AR Components**
- [ ] Реализовать ArOverlayRenderer
- [ ] Реализовать ArInfoPanel (glassmorphic info panel)
- [ ] Добавить animation utilities
- **Время:** 25 минут

### **Increment 4: ScanScreen Integration**
- [ ] Создать ScanViewModel (с CameraX интеграцией)
- [ ] Реализовать ScanScreen с AR canvas overlay
- [ ] Настроить face detection pipeline и recognition flow
- **Время:** 35 минут

### **Increment 5: Navigation Architecture**
- [ ] Создать NavGraph структуру
- [ ] Реализовать Navigation Compose
- [ ] Переделать MainActivity с NavHost
- **Время:** 20 минут

### **Increment 6: Additional Screens**
- [ ] Реализовать TrainScreen (enrollment flow)
- [ ] Реализовать HistoryScreen (archive/search)
- [ ] Реализовать SystemScreen (settings/config)
- **Время:** 45 минут

### **Increment 7: Integration & Testing**
- [ ] Убедиться что все компонируется
- [ ] Ручное тестирование потока
- [ ] Исправление ошибок времени выполнения
- **Время:** 30 минут

---

## ✅ Что уже реализовано правильно

- ✅ SQLCipher database encryption
- ✅ Room schema & DAOs
- ✅ ML Kit face detection
- ✅ TFLite embedding model (MobileFaceNet)
- ✅ Cosine similarity matching
- ✅ Hilt dependency injection
- ✅ Coroutines & Flow async model
- ✅ Keystore для database passphrase
- ✅ Gradle build configuration
- ✅ AndroidManifest permissions

---

## ⚠️ Средние проблемы

1. **Отсутствует `ImageUtils.kt`**
   - Нужны утилиты для cropping face images
   - Используются в ImageProxy.cropFace() - этого метода нет

2. **Нет CameraPreview composable**
   - Используется в ScanScreen.kt
   - Нужна интеграция CameraX с Compose

3. **Нет ConfigDataStore**
   - Используется для системных настроек
   - Нужен для хранения SystemConfig

4. **Отсутствуют DAO методы**
   - `EmbeddingDao.getAll()` вызывается в `EmbeddingMatcher`
   - Эти методы не определены в DAOs

---

## 📌 Выводы

**Текущее состояние:** ~60% готовности
- ✅ Backend/Data layer: ~90%
- ✅ ML pipeline: ~85%
- ❌ UI/Presentation: ~10%
- ⚠️ Navigation: 0%

**Путь вперед:**
1. Фундамент хороший, но UI нужно построить с нуля
2. LLM нужно переделать на реальную MediaPipe
3. Инкрементальный подход позволит избежать больших багов
4. Каждый increment должен заканчиваться compilation check


