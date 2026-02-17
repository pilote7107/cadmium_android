# CLAUDE.md

This file provides guidance to Claude Code when working with the Cadmium Android DSP project.

## Project Overview

Cadmium Android DSP is a native Android library for ECG (electrocardiograph) signal processing. It bridges Kotlin/Java Android code with high-performance C++ DSP algorithms via JNI (Java Native Interface).

**Type:** Android Library (AAR)
**Languages:** Kotlin + C++ (JNI)
**Target:** ECG multi-lead signal processing
**Current Phase:** Foundation complete (Hello World validated)

## Architecture

### Component Stack

```
Android App (Kotlin/Java)
    ↓ JNI
DspProcessor.kt (Public API)
    ↓ native methods
jni_bridge.cpp (JNI Bridge)
    ↓ C++ calls
ecg_processor.cpp (DSP Core)
```

### Directory Layout

```
android-library/          # Android Library module
├── src/main/
│   ├── java/com/cadmium/dsp/
│   │   └── DspProcessor.kt          # Public API - main entry point
│   ├── cpp/
│   │   └── jni_bridge.cpp           # JNI bridge - type conversions
│   └── AndroidManifest.xml
├── src/test/java/com/cadmium/dsp/
│   └── DspProcessorTest.kt          # Unit tests (JVM only)
├── src/androidTest/java/com/cadmium/dsp/
│   └── DspProcessorInstrumentedTest.kt  # Instrumented tests (device/emulator)
├── build.gradle.kts                 # Android + NDK build config
└── CMakeLists.txt                   # Native C++ build config

native/                   # Pure C++ DSP library
├── include/
│   ├── debug_flags.h    # Debug level enums
│   └── ecg_processor.h  # ECG processor interface
└── src/
    └── ecg_processor.cpp # DSP implementation - IMPLEMENT ALGORITHMS HERE

example-app/
└── ExampleUsage.kt      # Usage examples
```

## Common Commands

All commands run from project root (`cadmium_android_dsp/`):

```bash
# Build debug AAR
./gradlew :android-library:assembleDebug

# Build release AAR
./gradlew :android-library:assembleRelease

# Run unit tests (JVM - native library not available)
./gradlew :android-library:testDebugUnitTest

# Run instrumented tests (requires device/emulator)
./gradlew :android-library:connectedDebugAndroidTest

# Run specific test
./gradlew :android-library:testDebugUnitTest --tests "*DspProcessorTest.testHelloWorld"

# Clean build
./gradlew clean

# Build all variants
./gradlew :android-library:assemble

# Check for build issues
./gradlew :android-library:check
```

## Key Files to Know

### 1. DspProcessor.kt (Public API)

**Location:** `android-library/src/main/java/com/cadmium/dsp/DspProcessor.kt`

**Purpose:** Kotlin API that Android apps use

**Key Methods:**
```kotlin
fun helloWorld(inputData: ByteArray): ByteArray
fun process(inputData: ByteArray, debugLevel: Int): ByteArray
fun getDebugInfo(inputData: ByteArray, debugLevel: Int): String
fun destroy()
```

**When to edit:**
- Adding new public API methods
- Changing method signatures
- Adding new debug levels

### 2. jni_bridge.cpp (JNI Layer)

**Location:** `android-library/src/main/cpp/jni_bridge.cpp`

**Purpose:** Bridge between Java and C++

**Responsibilities:**
- Convert `jbyteArray` ↔ `std::vector<uint8_t>`
- Convert `jstring` ↔ `std::string`
- Call C++ functions from Java
- Handle JNI lifecycle

**When to edit:**
- Adding new JNI methods
- Changing data types
- Adding error handling

**Important:** JNI method names must match exactly:
```cpp
Java_com_cadmium_dsp_DspProcessor_nativeMethodName
      └────────────┬────────────┘ └──────┬──────┘
            Package.Class            Method
```

### 3. ecg_processor.cpp (DSP Core)

**Location:** `native/src/ecg_processor.cpp`

**Purpose:** ECG signal processing algorithms

**Current Status:** Skeleton with markers (TODO sections)

**Where to implement:**
```cpp
std::vector<uint8_t> EcgProcessor::preprocessData(const std::vector<uint8_t>& data) {
    // TODO: Implement filtering, normalization
}

std::vector<uint8_t> EcgProcessor::processCore(const std::vector<uint8_t>& data) {
    // TODO: Implement QRS detection, heart rate calculation, etc.
}

std::vector<uint8_t> EcgProcessor::postprocessData(const std::vector<uint8_t>& data) {
    // TODO: Implement smoothing, formatting
}
```

**When to edit:**
- Implementing ECG algorithms
- Adding DSP functionality
- Optimizing performance

### 4. debug_flags.h

**Location:** `native/include/debug_flags.h`

**Purpose:** Debug level definitions

**Current Flags:**
```cpp
DEBUG_OFF = 0
DEBUG_INPUT = 1 << 0           (1)
DEBUG_PREPROCESSING = 1 << 1   (2)
DEBUG_PROCESSING = 1 << 2      (4)
DEBUG_POSTPROCESSING = 1 << 3  (8)
DEBUG_FULL = 0xFFFFFFFF
```

## Code Conventions

### Kotlin Code

- **File naming:** PascalCase (e.g., `DspProcessor.kt`)
- **Class naming:** PascalCase
- **Constants:** UPPER_SNAKE_CASE in `object`
- **Formatting:** 4-space indent, 120 char line width

### C++ Code

- **File naming:** snake_case (e.g., `ecg_processor.cpp`)
- **Class naming:** PascalCase
- **Namespace:** `cadmium`
- **Standard:** C++17
- **Formatting:** 4-space indent, 100 char line width
- **Always use:** `std::vector` instead of raw arrays
- **Include guards:** `#ifndef CADMIUM_..._H`

### JNI Conventions

- **Method naming:** `Java_com_cadmium_dsp_ClassName_methodName`
- **Always:** Check for `nullptr` before dereferencing
- **Always:** Release JNI references (`ReleaseByteArrayElements`)
- **Type conversions:** Use helper functions in `jni_bridge.cpp`
- **Unused parameters:** Mark with `(void)paramName;` to avoid `-Werror,-Wunused-parameter`

## Build System

### Gradle (Android)

**File:** `android-library/build.gradle.kts`

**Key settings:**
- `minSdk = 24` (Android 7.0+)
- `targetSdk = 34` (Android 14)
- `compileSdk = 34`
- ABIs: arm64-v8a, armeabi-v7a, x86, x86_64

**Important:** `gradle.properties` must specify JDK path:
```properties
org.gradle.java.home=C:\\Program Files\\Android\\Android Studio\\jbr
```
This prevents Gradle daemon conflicts when system JAVA_HOME differs from Android Studio's JDK.

### CMake (Native)

**File:** `android-library/CMakeLists.txt`

**Key settings:**
- C++ Standard: 17
- Compiler flags: `-Wall -Wextra -Werror -O2`
- Links: `log` library

**To modify compiler flags:**
```cmake
target_compile_options(cadmium_dsp PRIVATE
    -O3              # More aggressive optimization
    -march=armv8-a   # ARM64 specific
)
```

## Debug Flag System

### How It Works

1. User calls `process(data, debugLevel)`
2. Pipeline executes stage by stage
3. At each stage, checks if `debugLevel & DEBUG_STAGE_FLAG`
4. If flag set, returns data at that stage
5. Otherwise, continues to next stage

### Usage Examples

```kotlin
// No debug - full pipeline
val output = processor.process(data, DebugLevel.DEBUG_OFF)

// Stop at preprocessing
val output = processor.process(data, DebugLevel.DEBUG_PREPROCESSING)

// Combine flags
val flags = DebugLevel.DEBUG_INPUT or DebugLevel.DEBUG_PROCESSING
val output = processor.process(data, flags)

// Get debug info
val info = processor.getDebugInfo(data, DebugLevel.DEBUG_PREPROCESSING)
// "Stage: PREPROCESSING, DataSize: 1024 bytes"
```

## Testing

### Unit Tests

**Location:** `android-library/src/test/java/com/cadmium/dsp/DspProcessorTest.kt`

**Run tests:**
```bash
./gradlew :android-library:testDebugUnitTest
```

**Current tests:**
- `testHelloWorld()` - Validates JNI communication
- `testProcessWithDebugInput()` - Tests DEBUG_INPUT flag
- `testProcessWithDebugPreprocessing()` - Tests DEBUG_PREPROCESSING flag
- `testProcessFullPipeline()` - Tests complete pipeline
- `testCombinedDebugFlags()` - Tests combined flags

**When adding tests:**
- Test each new public API method
- Test edge cases (empty arrays, large data)
- Test all debug flags
- Test error conditions

### Instrumented Tests ✅

**Location:** `android-library/src/androidTest/java/com/cadmium/dsp/DspProcessorInstrumentedTest.kt`

**Run tests (requires device/emulator):**
```bash
# Start emulator first, then:
./gradlew :android-library:connectedDebugAndroidTest
```

**Current tests (9 tests, all passing):**
- `testHelloWorld()` - Validates JNI communication on real device
- `testProcessWithDebugOff()` - Full pipeline test
- `testProcessWithDebugInput()` - Tests DEBUG_INPUT flag
- `testProcessWithDebugPreprocessing()` - Tests DEBUG_PREPROCESSING flag
- `testProcessWithDebugProcessing()` - Tests DEBUG_PROCESSING flag
- `testProcessWithDebugPostprocessing()` - Tests DEBUG_POSTPROCESSING flag
- `testCombinedDebugFlags()` - Tests combined flags
- `testDebugLevelConstants()` - Verify debug constants
- `testPerformance()` - Performance benchmarks (100, 1000, 10000 bytes)

**Why instrumented tests?**
Unit tests run on JVM and cannot load native `.so` libraries. Instrumented tests run on actual Android devices/emulators where native libraries are available.

**Test results location:**
```
android-library/build/reports/androidTests/connected/debug/index.html
```

## Common Development Tasks

### Adding a New Public API Method

1. **Declare in Kotlin:**
   ```kotlin
   // DspProcessor.kt
   fun newMethod(input: ByteArray): ByteArray {
       return nativeNewMethod(input) ?: ByteArray(0)
   }
   private external fun nativeNewMethod(input: ByteArray): ByteArray?
   ```

2. **Implement JNI bridge:**
   ```cpp
   // jni_bridge.cpp
   JNIEXPORT jbyteArray JNICALL
   Java_com_cadmium_dsp_DspProcessor_nativeNewMethod(
       JNIEnv* env, jobject thiz, jbyteArray input) {
       // Convert and call C++
   }
   ```

3. **Implement C++ function:**
   ```cpp
   // ecg_processor.cpp
   std::vector<uint8_t> EcgProcessor::newMethod(const std::vector<uint8_t>& input) {
       // Implementation
   }
   ```

4. **Add test:**
   ```kotlin
   // DspProcessorTest.kt
   @Test
   fun testNewMethod() { ... }
   ```

### Adding a New Debug Flag

1. **Define in header:**
   ```cpp
   // debug_flags.h
   enum DebugLevel : uint32_t {
       DEBUG_NEW_STAGE = 1 << 4,  // 16
   };
   ```

2. **Define in Kotlin:**
   ```kotlin
   // DspProcessor.kt
   object DebugLevel {
       const val DEBUG_NEW_STAGE = 1 shl 4
   }
   ```

3. **Add check in pipeline:**
   ```cpp
   // ecg_processor.cpp
   if (debugLevel & DEBUG_NEW_STAGE) {
       return result;
   }
   ```

### Implementing ECG Algorithms

**Example: Add band-pass filter**

```cpp
// ecg_processor.cpp
std::vector<uint8_t> EcgProcessor::preprocessData(const std::vector<uint8_t>& data) {
    std::vector<uint8_t> result;

    // Convert bytes to samples (example: 16-bit samples)
    std::vector<int16_t> samples;
    for (size_t i = 0; i + 1 < data.size(); i += 2) {
        int16_t sample = (data[i+1] << 8) | data[i];
        samples.push_back(sample);
    }

    // Apply band-pass filter (0.5-40 Hz for ECG)
    std::vector<int16_t> filtered = applyBandPassFilter(samples, 0.5, 40.0);

    // Convert back to bytes
    for (int16_t sample : filtered) {
        result.push_back(sample & 0xFF);
        result.push_back((sample >> 8) & 0xFF);
    }

    return result;
}
```

## Troubleshooting

### Build Issues

**"NDK not found"**
- Install NDK via SDK Manager in Android Studio
- Or set in `local.properties`: `ndk.dir=/path/to/ndk`

**"CMake version not found"**
- Install CMake via SDK Manager
- Or specify version in `build.gradle.kts`

**"undefined reference to __android_log_print"**
- Ensure `find_library(log-lib log)` in CMakeLtxt
- Ensure `target_link_libraries(cadmium_dsp ${log-lib})`

**"error: unused parameter 'env' [-Werror,-Wunused-parameter]"**
- Mark unused JNI parameters with `(void)paramName;` at function start
- Example: `(void)env; (void)thiz;`
- This satisfies `-Werror` while keeping valid JNI signatures

**"Kotlin compiler cannot parse Java version 25.x.x"**
- Set `org.gradle.java.home` in `gradle.properties` to Android Studio's JDK
- Example: `org.gradle.java.home=C:\\Program Files\\Android\\Android Studio\\jbr`
- Avoids conflicts between system JAVA_HOME and Gradle's JDK

### Runtime Issues

**"UnsatisfiedLinkError: No implementation found"**
- Check JNI method signatures match exactly
- Verify library name: `System.loadLibrary("cadmium_dsp")`
- Check ProGuard rules don't strip native methods

**Null pointer in JNI**
- Always check `g_processor != nullptr`
- Always validate input arrays aren't null
- Use `try-catch` in Kotlin layer

### Test Issues

**"Test skipped" warnings in unit tests**
- Unit tests run on JVM and cannot load native `.so` libraries
- This is expected behavior for JNI projects
- Use instrumented tests instead: `./gradlew :android-library:connectedDebugAndroidTest`
- Instrumented tests run on device/emulator where native libraries work

## Performance Tips

### Optimize for Production

1. **Use release build:**
   ```bash
   ./gradlew :android-library:assembleRelease
   ```

2. **Target specific ABI:**
   ```kotlin
   // build.gradle.kts
   ndk {
       abiFilters += listOf("arm64-v8a")  // Modern devices only
   }
   ```

3. **Enable NEON SIMD (ARM):**
   ```cmake
   # CMakeLists.txt
   target_compile_options(cadmium_dsp PRIVATE -mfpu=neon)
   ```

4. **Aggressive optimization:**
   ```cmake
   target_compile_options(cadmium_dsp PRIVATE -O3 -march=native)
   ```

### Minimize JNI Crossings

- Process large chunks, not individual samples
- Batch operations when possible
- Reuse buffers instead of allocating

## Security

- ✅ Always validate input sizes
- ✅ Use `std::vector` (automatic bounds checking)
- ✅ Never use raw pointers for buffers
- ✅ Check for integer overflow in size calculations
- ✅ ProGuard keeps native methods (already configured)

## Next Steps (Roadmap)

### Phase 2: Core DSP (Current)
- [ ] Implement `preprocessData()` - filtering, normalization
- [ ] Implement `processCore()` - QRS detection, heart rate
- [ ] Implement `postprocessData()` - smoothing, formatting
- [ ] Add multi-lead support (3/5/12-lead ECG)

### Phase 3: Testing & Integration
- [ ] Create example Android app
- [x] Add instrumented tests (9 tests, 100% passing)
- [x] Performance benchmarks (included in instrumented tests)

### Phase 4: Production
- [ ] Optimize with NEON SIMD
- [ ] Real-time streaming support
- [ ] CI/CD pipeline
- [ ] Publish to Maven Central

## Documentation

- **README.md** - Main documentation
- **QUICKSTART.md** - Quick start guide
- **ARCHITECTURE.md** - Detailed architecture (~400 lines)
- **BUILD_GUIDE.md** - Build & compilation guide
- **PROJECT_SUMMARY.md** - Project overview

## Important Notes

- **Always** call `processor.destroy()` when done to avoid memory leaks
- **JNI method names** must match exactly (package + class + method)
- **Debug builds** are larger but easier to debug (use release for production)
- **Multi-threading** not yet implemented (all processing is synchronous)
- **ECG algorithms** are currently placeholders (TODO sections)

## Contact & Support

For questions or issues:
1. Check documentation in `.md` files
2. Review test files for examples
3. Check `example-app/ExampleUsage.kt` for usage patterns

---

**Current Status:** Phase 1 Complete ✅ (Foundation + Hello World + Instrumented Tests)
**Tests Status:** 9/9 instrumented tests passing on Android 16 emulator
**Next Milestone:** Implement ECG processing algorithms (Phase 2)
**Last Updated:** 2026-02-17
