# Architecture Documentation

## Overview

Cadmium Android DSP is a native Android library for ECG signal processing. It uses JNI (Java Native Interface) to bridge Kotlin/Java code with high-performance C++ DSP algorithms.

## System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     Android App Layer                   │
│  (Kotlin/Java - User Application Code)                  │
└─────────────────────┬───────────────────────────────────┘
                      │
                      │ Import & Use
                      ▼
┌─────────────────────────────────────────────────────────┐
│              DspProcessor.kt (Public API)               │
│  - helloWorld(ByteArray): ByteArray                     │
│  - process(ByteArray, debugLevel): ByteArray            │
│  - getDebugInfo(ByteArray, debugLevel): String          │
└─────────────────────┬───────────────────────────────────┘
                      │
                      │ JNI Calls (native methods)
                      ▼
┌─────────────────────────────────────────────────────────┐
│             jni_bridge.cpp (JNI Layer)                  │
│  - Java ↔ C++ type conversions                          │
│  - jbyteArray ↔ std::vector<uint8_t>                    │
│  - Error handling & validation                          │
└─────────────────────┬───────────────────────────────────┘
                      │
                      │ Calls native functions
                      ▼
┌─────────────────────────────────────────────────────────┐
│          ecg_processor.cpp (DSP Core)                   │
│                                                          │
│  Processing Pipeline:                                   │
│  1. Input Reception                                     │
│  2. Preprocessing (filtering, normalization)            │
│  3. Core Processing (QRS detection, etc.)               │
│  4. Postprocessing (smoothing, formatting)              │
│  5. Output                                              │
│                                                          │
│  Debug System:                                          │
│  - Configurable breakpoints at each stage               │
│  - Debug info generation                                │
└─────────────────────────────────────────────────────────┘
```

## Component Details

### 1. DspProcessor.kt (Kotlin API Layer)

**Responsibilities:**
- Expose public API to Android apps
- Load native library via `System.loadLibrary()`
- Declare native methods
- Provide type-safe Kotlin interface

**Key Methods:**
```kotlin
class DspProcessor {
    fun helloWorld(inputData: ByteArray): ByteArray
    fun process(inputData: ByteArray, debugLevel: Int): ByteArray
    fun getDebugInfo(inputData: ByteArray, debugLevel: Int): String
    fun destroy()
}

object DebugLevel {
    const val DEBUG_OFF = 0
    const val DEBUG_INPUT = 1
    const val DEBUG_PREPROCESSING = 2
    const val DEBUG_PROCESSING = 4
    const val DEBUG_POSTPROCESSING = 8
    const val DEBUG_FULL = 0xFFFFFFFF
}
```

### 2. jni_bridge.cpp (JNI Bridge Layer)

**Responsibilities:**
- Convert Java types to C++ types and vice versa
- Handle JNI lifecycle (env, references)
- Manage global processor instance
- Call C++ DSP functions

**Type Conversions:**
```cpp
// Java → C++
jbyteArray → std::vector<uint8_t>

// C++ → Java
std::vector<uint8_t> → jbyteArray
std::string → jstring
```

**JNI Method Naming Convention:**
```
Java_com_cadmium_dsp_DspProcessor_nativeMethodName
      └─────────────┬────────────┘ └──────┬──────┘
              Package.Class            Method
```

### 3. ecg_processor.cpp (DSP Core)

**Responsibilities:**
- Implement ECG signal processing algorithms
- Manage processing pipeline stages
- Handle debug flag logic
- Generate debug information

**Processing Pipeline:**

```cpp
DspResult process(input, debugLevel) {
    // Stage 1: Input
    data = input
    if (debugLevel & DEBUG_INPUT) return {data, STAGE_INPUT, info}

    // Stage 2: Preprocessing
    data = preprocessData(data)
    if (debugLevel & DEBUG_PREPROCESSING) return {data, STAGE_PREPROCESSING, info}

    // Stage 3: Core Processing
    data = processCore(data)
    if (debugLevel & DEBUG_PROCESSING) return {data, STAGE_PROCESSING, info}

    // Stage 4: Postprocessing
    data = postprocessData(data)
    if (debugLevel & DEBUG_POSTPROCESSING) return {data, STAGE_POSTPROCESSING, info}

    return {data, STAGE_COMPLETE, info}
}
```

## Build System

### Gradle (Android Build)

**File:** `android-library/build.gradle.kts`

- Manages Android library configuration
- Links to CMake for native compilation
- Specifies target ABIs (arm64-v8a, armeabi-v7a, x86, x86_64)
- Handles dependencies

### CMake (Native Build)

**File:** `android-library/CMakeLists.txt`

- Compiles C++ source files
- Links native libraries
- Sets compiler flags
- Manages include paths

**Build Flow:**
```
Gradle Build Triggered
    ↓
Gradle calls CMake
    ↓
CMake compiles C++ → .so files
    ↓
Gradle packages .so into AAR
    ↓
AAR ready for distribution
```

## Data Flow

### Example: Processing ECG Signal

```
1. Android App creates ByteArray
   val ecgData = byteArrayOf(...)

2. Call DspProcessor
   val output = processor.process(ecgData, DEBUG_PREPROCESSING)

3. Kotlin → JNI Bridge
   jbyteArray inputData
   jint debugLevel

4. JNI → C++ Conversion
   std::vector<uint8_t> input = jbyteArrayToVector(env, inputData)

5. C++ Processing
   DspResult result = g_processor->process(input, debugLevel)

6. C++ → JNI Conversion
   jbyteArray output = vectorToJbyteArray(env, result.data)

7. JNI → Kotlin Return
   return output (ByteArray)

8. Android App receives result
   println("Processed: ${output.size} bytes")
```

## Debug Flag System

### Flag Values (Bitwise)

```
DEBUG_OFF            = 0b00000000 (0)
DEBUG_INPUT          = 0b00000001 (1)
DEBUG_PREPROCESSING  = 0b00000010 (2)
DEBUG_PROCESSING     = 0b00000100 (4)
DEBUG_POSTPROCESSING = 0b00001000 (8)
DEBUG_FULL           = 0b11111111 (255)
```

### Combining Flags

```kotlin
val debugLevel = DebugLevel.DEBUG_INPUT or DebugLevel.DEBUG_PROCESSING
// Result: 0b00000101 (5)

processor.process(data, debugLevel)
// Will stop at INPUT stage first, or PROCESSING if INPUT not set
```

### Debug Info Format

```
"Stage: PREPROCESSING, DataSize: 1024 bytes"
```

## Memory Management

### Kotlin Side

```kotlin
val processor = DspProcessor()  // Allocates native processor
// ... use processor ...
processor.destroy()              // Deallocates native resources
```

### JNI Side

```cpp
static EcgProcessor* g_processor = nullptr;

// On init
g_processor = new EcgProcessor();

// On destroy
delete g_processor;
g_processor = nullptr;
```

### Important Notes

- Always call `destroy()` when done to avoid memory leaks
- JNI local references are automatically cleaned up
- ByteArray copies are made for thread safety

## Threading Model

### Current Implementation

- **Synchronous:** Processing blocks until complete
- **Single-threaded:** One request at a time
- **Main thread safe:** Can be called from UI thread (for small data)

### Future Improvements

For production use with large ECG datasets:

```kotlin
// Async processing
suspend fun processAsync(data: ByteArray): ByteArray =
    withContext(Dispatchers.Default) {
        processor.process(data)
    }

// Streaming processing
fun processStream(flow: Flow<ByteArray>): Flow<ByteArray> =
    flow.map { data -> processor.process(data) }
        .flowOn(Dispatchers.Default)
```

## Performance Considerations

### Optimization Strategies

1. **Minimize JNI Crossings**
   - Process large chunks instead of individual samples
   - Batch operations when possible

2. **Use Appropriate ABIs**
   - ARM64 (arm64-v8a) for modern devices
   - NEON SIMD for ARM optimization

3. **Compiler Optimizations**
   ```cmake
   target_compile_options(cadmium_dsp PRIVATE -O3 -march=native)
   ```

4. **Memory Pooling**
   - Reuse buffers instead of allocating
   - Pre-allocate output buffers

### Benchmarking

See `ExampleUsage.kt` for performance testing code.

Expected throughput (on modern ARM64 device):
- Small data (1KB): ~0.1 ms
- Medium data (10KB): ~0.5 ms
- Large data (100KB): ~3 ms

## Security Considerations

### Input Validation

```cpp
// Always validate input size
if (input.empty() || input.size() > MAX_ECG_SIZE) {
    return nullptr;  // Or error handling
}
```

### Buffer Overflow Protection

- Use `std::vector` instead of raw pointers
- Bounds checking in all array accesses
- CMake enables stack protection by default

### Proguard Rules

Prevent obfuscation of native methods:

```proguard
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class com.cadmium.dsp.DspProcessor { *; }
```

## Testing Strategy

### Unit Tests (Kotlin)

- Test public API surface
- Verify debug flags
- Validate data transformations

### Instrumented Tests (Android)

- Test on real devices
- Verify JNI communication
- Performance benchmarking

### Native Tests (C++)

- Use Google Test framework
- Test DSP algorithms independently
- Mock JNI layer

## Deployment

### AAR Distribution

1. Build release AAR:
   ```bash
   ./gradlew :android-library:assembleRelease
   ```

2. Output location:
   ```
   android-library/build/outputs/aar/android-library-release.aar
   ```

3. Publish to Maven Central or distribute directly

### Integration

```kotlin
// In app's build.gradle.kts
dependencies {
    implementation("com.cadmium:dsp:1.0.0")
}
```

## Future Enhancements

### Planned Features

1. **Real-time Streaming**
   - Circular buffer for continuous data
   - Low-latency processing (<10ms)

2. **Multi-lead Processing**
   - Parallel processing per lead
   - Cross-lead analysis (12-lead ECG)

3. **Advanced DSP**
   - QRS complex detection
   - Heart rate variability (HRV)
   - Arrhythmia classification

4. **GPU Acceleration**
   - RenderScript for Android
   - Vulkan compute shaders

5. **Model Inference**
   - TensorFlow Lite integration
   - ML-based ECG analysis

## References

- [JNI Documentation](https://docs.oracle.com/javase/8/docs/technotes/guides/jni/)
- [Android NDK Guide](https://developer.android.com/ndk/guides)
- [CMake for Android](https://developer.android.com/ndk/guides/cmake)
- [ECG Signal Processing](https://en.wikipedia.org/wiki/Electrocardiography)
