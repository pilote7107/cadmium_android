# Cadmium Android DSP

Android library for ECG (electrocardiograph) signal processing with multi-lead support and comprehensive debugging capabilities.

## 🏗️ Architecture

```
Android App (Kotlin/Java)
    ↓ JNI
Native Bridge (C++)
    ↓
DSP Processor (C++)
    ↓
ECG Signal Processing Pipeline
```

## 📁 Project Structure

```
cadmium_android_dsp/
├── android-library/          # Android Library (AAR)
│   ├── src/main/
│   │   ├── java/com/cadmium/dsp/
│   │   │   └── DspProcessor.kt      # Public API
│   │   ├── cpp/
│   │   │   └── jni_bridge.cpp       # JNI layer
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts             # Android build config
│   └── CMakeLists.txt               # Native build config
├── native/                          # Pure C++ DSP library
│   ├── include/
│   │   ├── ecg_processor.h          # ECG processor interface
│   │   └── debug_flags.h            # Debug flag definitions
│   └── src/
│       └── ecg_processor.cpp        # DSP implementation
└── example-app/                     # Test application (TODO)
```

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Arctic Fox or later
- **Android NDK** r25c or later
- **CMake** 3.22.1 or later
- **Kotlin** 1.9.20 or later
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### Building the Library

1. Open the project in Android Studio
2. Sync Gradle files
3. Build the library:

```bash
./gradlew :android-library:assembleRelease
```

The AAR file will be generated in:
```
android-library/build/outputs/aar/android-library-release.aar
```

## 📖 Usage

### 1. Initialize the Processor

```kotlin
import com.cadmium.dsp.DspProcessor
import com.cadmium.dsp.DebugLevel

val processor = DspProcessor()
```

### 2. Hello World Test (JNI Validation)

```kotlin
// Test basic JNI communication
val input = "HELLO".toByteArray()
val output = processor.helloWorld(input)
val result = String(output)  // "HELLO_PROCESSED"

println("Input: ${String(input)}")
println("Output: $result")
```

### 3. Process ECG Signal

```kotlin
// Load ECG signal data (example)
val ecgData: ByteArray = loadEcgSignal()

// Process without debugging (full pipeline)
val processed = processor.process(ecgData)

// Process with debugging enabled
val debugOutput = processor.process(
    ecgData,
    DebugLevel.DEBUG_PREPROCESSING
)
val debugInfo = processor.getDebugInfo(
    ecgData,
    DebugLevel.DEBUG_PREPROCESSING
)
println(debugInfo)  // "Stage: PREPROCESSING, DataSize: X bytes"
```

### 4. Cleanup

```kotlin
// When done with the processor
processor.destroy()
```

## 🐛 Debug Flag System

The DSP pipeline supports granular debugging at each processing stage:

### Debug Levels

| Flag | Value | Description |
|------|-------|-------------|
| `DEBUG_OFF` | 0 | No debugging (full pipeline) |
| `DEBUG_INPUT` | 1 << 0 | Return after input reception |
| `DEBUG_PREPROCESSING` | 1 << 1 | Return after preprocessing |
| `DEBUG_PROCESSING` | 1 << 2 | Return after core DSP |
| `DEBUG_POSTPROCESSING` | 1 << 3 | Return after postprocessing |
| `DEBUG_FULL` | 0xFFFFFFFF | All flags enabled |

### Combining Flags

```kotlin
// Debug at multiple stages
val debugLevel = DebugLevel.DEBUG_INPUT or DebugLevel.DEBUG_PROCESSING

val result = processor.process(ecgData, debugLevel)
val info = processor.getDebugInfo(ecgData, debugLevel)
```

## 🔬 Processing Pipeline

The ECG signal goes through these stages:

1. **INPUT** - Raw data reception
2. **PREPROCESSING** - Filtering, normalization
3. **PROCESSING** - Core DSP (QRS detection, heart rate, etc.)
4. **POSTPROCESSING** - Smoothing, formatting
5. **COMPLETE** - Final output

Each stage can be inspected individually using debug flags.

## 🧪 Testing

### Unit Tests (TODO)

```bash
./gradlew :android-library:testDebugUnitTest
```

### Instrumented Tests (TODO)

```bash
./gradlew :android-library:connectedAndroidTest
```

## 🛠️ Development

### Building for Specific ABIs

Edit `build.gradle.kts`:

```kotlin
ndk {
    abiFilters += listOf("arm64-v8a")  // Only build for ARM64
}
```

### Adding ECG Processing Logic

Implement the TODO sections in:
- `native/src/ecg_processor.cpp`:
  - `preprocessData()` - Add filtering, noise removal
  - `processCore()` - QRS detection, heart rate calculation
  - `postprocessData()` - Output formatting

### Native Debugging

Enable debugging in `CMakeLists.txt`:

```cmake
target_compile_options(cadmium_dsp PRIVATE
    -Wall
    -Wextra
    -g  # Add debug symbols
    -O0 # Disable optimization for debugging
)
```

## 📊 ECG Multi-Lead Support

The library is designed to support standard ECG lead configurations:

- **3-lead**: I, II, III
- **5-lead**: I, II, III, aVR, aVL
- **12-lead**: I, II, III, aVR, aVL, aVF, V1, V2, V3, V4, V5, V6

Implementation TODO: Add lead-specific processing in `ecg_processor.cpp`

## 🔧 Toolchain

### CMake Configuration

The native library is built using CMake with:
- C++17 standard
- Compiler warnings as errors (`-Werror`)
- Optimization level O2 for release

### Gradle Configuration

- **Kotlin DSL** for build scripts
- **AGP 8.2.0** (Android Gradle Plugin)
- **Kotlin 1.9.20**
- **Java 17** target

## 📝 TODO

- [ ] Implement actual ECG DSP algorithms
- [ ] Add example Android app
- [ ] Add unit tests (C++ and Kotlin)
- [ ] Add instrumented tests
- [ ] Publish to Maven Central
- [ ] Add performance benchmarks
- [ ] Add Javadoc/KDoc documentation
- [ ] Support real-time streaming processing

## 📄 License

[Add your license here]

## 🤝 Contributing

[Add contribution guidelines]
