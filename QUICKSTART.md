# 🚀 Quick Start Guide

This guide will help you build and test the Cadmium Android DSP library in minutes.

## Prerequisites Check

Before starting, ensure you have:

- [ ] Android Studio (Arctic Fox or later)
- [ ] Android SDK 34
- [ ] Android NDK r25c or later
- [ ] CMake 3.22.1+ (usually bundled with Android Studio)

### Installing NDK and CMake

1. Open Android Studio
2. Go to **Tools → SDK Manager**
3. Select **SDK Tools** tab
4. Check:
   - ✅ NDK (Side by side)
   - ✅ CMake
5. Click **Apply** and wait for installation

## Step 1: Open the Project

1. Launch Android Studio
2. **File → Open**
3. Navigate to `cadmium_android_dsp/`
4. Click **OK**
5. Wait for Gradle sync to complete

## Step 2: Build the Native Library

### Option A: Using Gradle (Recommended)

```bash
cd cadmium_android_dsp
./gradlew :android-library:assembleDebug
```

### Option B: Using Android Studio

1. Open **Build → Make Project** (Ctrl+F9 / Cmd+F9)
2. Wait for build to complete
3. Check **Build** tab for any errors

## Step 3: Verify the Build

Check that the native library was compiled:

```bash
ls -la android-library/build/intermediates/cmake/debug/obj/
```

You should see folders for each ABI:
```
arm64-v8a/
armeabi-v7a/
x86/
x86_64/
```

Each folder should contain `libcadmium_dsp.so`

## Step 4: Run Hello World Test

### Using Android Studio

1. Open `DspProcessorTest.kt`
2. Right-click on `testHelloWorld()`
3. Select **Run 'testHelloWorld()'**

### Using Command Line

```bash
./gradlew :android-library:testDebugUnitTest --tests "*DspProcessorTest.testHelloWorld"
```

**Expected Output:**
```
✅ Hello World test passed!
Input: HELLO
Output: HELLO_PROCESSED
```

## Step 5: Test Debug Flags

Run all tests to verify the debug flag system:

```bash
./gradlew :android-library:testDebugUnitTest
```

**Expected Output:**
```
✅ Hello World test passed!
✅ Process test (no debug) passed!
✅ Debug INPUT test passed!
✅ Debug PREPROCESSING test passed!
✅ Debug PROCESSING test passed!
✅ Debug POSTPROCESSING test passed!
✅ Full pipeline test passed!
✅ Debug level constants test passed!
✅ Combined debug flags test passed!

BUILD SUCCESSFUL
```

## Step 6: Create Your First Integration

Create a simple Kotlin file to test the library:

```kotlin
import com.cadmium.dsp.DspProcessor
import com.cadmium.dsp.DebugLevel

fun main() {
    // Initialize processor
    val processor = DspProcessor()

    // Test 1: Hello World validation
    println("=== Test 1: Hello World ===")
    val helloInput = "HELLO".toByteArray()
    val helloOutput = processor.helloWorld(helloInput)
    println("Input: ${String(helloInput)}")
    println("Output: ${String(helloOutput)}")

    // Test 2: Process with preprocessing debug
    println("\n=== Test 2: Debug Preprocessing ===")
    val ecgData = "ECG_SIGNAL_DATA".toByteArray()
    val debugOutput = processor.process(ecgData, DebugLevel.DEBUG_PREPROCESSING)
    val debugInfo = processor.getDebugInfo(ecgData, DebugLevel.DEBUG_PREPROCESSING)
    println("Debug Info: $debugInfo")
    println("Output: ${String(debugOutput)}")

    // Test 3: Full pipeline
    println("\n=== Test 3: Full Pipeline ===")
    val fullOutput = processor.process(ecgData, DebugLevel.DEBUG_OFF)
    println("Processed ${fullOutput.size} bytes")
    println("Output: ${String(fullOutput)}")

    // Cleanup
    processor.destroy()
    println("\n✅ All tests completed successfully!")
}
```

## Common Issues & Solutions

### Issue 1: "UnsatisfiedLinkError: Native library not found"

**Solution:**
- Ensure NDK is installed
- Rebuild the project: `./gradlew clean :android-library:assembleDebug`
- Check CMake output for compilation errors

### Issue 2: "CMake Error: Could not find CMAKE_C_COMPILER"

**Solution:**
- Install NDK via SDK Manager
- Set NDK path in `local.properties`:
  ```
  ndk.dir=/path/to/android-sdk/ndk/25.2.9519653
  ```

### Issue 3: Build hangs on "Building C++ object"

**Solution:**
- Check available RAM (build requires ~2GB)
- Reduce parallel builds in `gradle.properties`:
  ```
  org.gradle.workers.max=2
  ```

### Issue 4: Tests show "⚠️ Test skipped"

**Solution:**
- Unit tests may not have native library access
- Use instrumented tests on a device/emulator instead
- Or run the example app

## Next Steps

### 1. Integrate into Your App

Add dependency in your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":android-library"))
    // Or if published:
    // implementation("com.cadmium:dsp:1.0.0")
}
```

### 2. Implement Real ECG Processing

Edit `native/src/ecg_processor.cpp` and implement:
- `preprocessData()` - Add band-pass filtering, noise removal
- `processCore()` - QRS complex detection, heart rate calculation
- `postprocessData()` - Result formatting

### 3. Add Instrumented Tests

Create device/emulator tests in:
```
android-library/src/androidTest/java/com/cadmium/dsp/
```

### 4. Build Example App

Create a full Android app in `example-app/` directory

## Performance Tips

1. **Use release builds for benchmarking:**
   ```bash
   ./gradlew :android-library:assembleRelease
   ```

2. **Profile native code:**
   - Enable debug symbols in CMakeLists.txt
   - Use Android Studio Profiler

3. **Optimize for specific ABI:**
   ```kotlin
   ndk {
       abiFilters += listOf("arm64-v8a")  // ARM64 only
   }
   ```

## Need Help?

- Check `README.md` for full documentation
- Review test files in `android-library/src/test/`
- Inspect C++ code in `native/src/`

Happy coding! 🎉
