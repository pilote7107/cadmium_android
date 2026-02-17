# Build & Compilation Guide

Complete guide for building the Cadmium Android DSP library from source.

## Prerequisites

### Required Software

| Tool | Version | Download |
|------|---------|----------|
| Android Studio | Arctic Fox+ | https://developer.android.com/studio |
| Android SDK | 34 | Via SDK Manager |
| Android NDK | r25c+ | Via SDK Manager |
| CMake | 3.22.1+ | Via SDK Manager |
| JDK | 17 | Bundled with Android Studio |
| Git | Latest | https://git-scm.com/ |

### Installing NDK and CMake

1. Open Android Studio
2. **Tools → SDK Manager**
3. **SDK Tools** tab
4. Check:
   - ✅ NDK (Side by side)
   - ✅ CMake
   - ✅ LLDB (for debugging)
5. Click **Apply**

### Verify Installation

```bash
# Check NDK
ls ~/Android/Sdk/ndk/
# Should show: 25.2.9519653 (or similar)

# Check CMake
~/Android/Sdk/cmake/3.22.1/bin/cmake --version
# Should show: cmake version 3.22.1
```

## Building the Library

### Method 1: Android Studio (GUI)

1. **Open Project**
   - Launch Android Studio
   - File → Open → Select `cadmium_android_dsp/`

2. **Sync Gradle**
   - Wait for "Gradle sync" to complete
   - Check "Build" tab for errors

3. **Build**
   - Build → Make Project (Ctrl+F9 / Cmd+F9)
   - Or Build → Build Bundle(s) / APK(s) → Build APK(s)

4. **Verify Output**
   - Navigate to `android-library/build/outputs/aar/`
   - You should see `android-library-debug.aar` or `android-library-release.aar`

### Method 2: Command Line (Gradle)

```bash
cd cadmium_android_dsp

# Debug build
./gradlew :android-library:assembleDebug

# Release build
./gradlew :android-library:assembleRelease

# Both
./gradlew :android-library:assemble

# Clean build
./gradlew clean :android-library:assembleDebug
```

### Method 3: CMake Direct (Advanced)

For native development/debugging only:

```bash
cd android-library

# Create build directory
mkdir -p build/native
cd build/native

# Configure
cmake ../.. \
  -DCMAKE_TOOLCHAIN_FILE=$ANDROID_NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-24

# Build
cmake --build .
```

## Build Configuration

### Gradle Configuration

**File:** `build.gradle.kts`

```kotlin
android {
    compileSdk = 34

    defaultConfig {
        minSdk = 24      // Android 7.0+
        targetSdk = 34   // Android 14

        // Native build config
        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++17"
                arguments += "-DANDROID_STL=c++_shared"
            }
        }

        // Target ABIs
        ndk {
            abiFilters += listOf(
                "arm64-v8a",    // 64-bit ARM (most modern devices)
                "armeabi-v7a",  // 32-bit ARM (older devices)
                "x86",          // 32-bit Intel (emulators)
                "x86_64"        // 64-bit Intel (some emulators)
            )
        }
    }
}
```

### CMake Configuration

**File:** `CMakeLists.txt`

```cmake
cmake_minimum_required(VERSION 3.22.1)
project("cadmium_dsp")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Compiler flags
target_compile_options(cadmium_dsp PRIVATE
    -Wall          # All warnings
    -Wextra        # Extra warnings
    -Werror        # Warnings as errors
    -O2            # Optimization level 2
)
```

## Build Variants

### Debug Build

```bash
./gradlew :android-library:assembleDebug
```

**Characteristics:**
- Debug symbols included
- No optimization
- Larger binary size
- Easier to debug with LLDB

### Release Build

```bash
./gradlew :android-library:assembleRelease
```

**Characteristics:**
- Optimized code (-O2)
- Debug symbols stripped
- Smaller binary size
- ProGuard enabled (if configured)

## ABI Selection

### All ABIs (Default)

```kotlin
ndk {
    abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
}
```

**Pros:** Works on all devices
**Cons:** Larger APK size

### ARM64 Only (Recommended for Production)

```kotlin
ndk {
    abiFilters += listOf("arm64-v8a")
}
```

**Pros:** Smaller APK, most modern devices
**Cons:** Won't work on very old devices (pre-2015)

### Multiple APKs (Advanced)

Generate separate APKs per ABI:

```kotlin
android {
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = false
        }
    }
}
```

## Build Output

### Directory Structure

```
android-library/build/
├── intermediates/
│   ├── cmake/
│   │   └── debug/
│   │       └── obj/
│   │           ├── arm64-v8a/
│   │           │   └── libcadmium_dsp.so
│   │           ├── armeabi-v7a/
│   │           │   └── libcadmium_dsp.so
│   │           ├── x86/
│   │           │   └── libcadmium_dsp.so
│   │           └── x86_64/
│   │               └── libcadmium_dsp.so
│   └── ...
└── outputs/
    └── aar/
        ├── android-library-debug.aar
        └── android-library-release.aar
```

### Inspecting AAR Contents

```bash
# Extract AAR (it's a ZIP file)
unzip android-library-release.aar -d extracted/

# Check native libraries
ls -lh extracted/jni/
# arm64-v8a/libcadmium_dsp.so
# armeabi-v7a/libcadmium_dsp.so
# x86/libcadmium_dsp.so
# x86_64/libcadmium_dsp.so

# Check library size
du -sh extracted/jni/*/libcadmium_dsp.so
```

## Troubleshooting

### Issue 1: "NDK not found"

```
Error: NDK is not installed
```

**Solution:**
1. Open SDK Manager
2. Install NDK (Side by side)
3. Or set manually in `local.properties`:
   ```properties
   ndk.dir=/Users/you/Library/Android/sdk/ndk/25.2.9519653
   ```

### Issue 2: "CMake not found"

```
Error: CMake version not found
```

**Solution:**
1. Install CMake via SDK Manager
2. Or specify version in `build.gradle.kts`:
   ```kotlin
   externalNativeBuild {
       cmake {
           version = "3.22.1"
       }
   }
   ```

### Issue 3: "undefined reference to __android_log_print"

```
error: undefined reference to '__android_log_print'
```

**Solution:**
Add log library to `CMakeLists.txt`:
```cmake
find_library(log-lib log)
target_link_libraries(cadmium_dsp ${log-lib})
```

### Issue 4: Build hangs or is very slow

**Solution:**
Reduce parallel builds in `gradle.properties`:
```properties
org.gradle.parallel=false
org.gradle.workers.max=2
org.gradle.jvmargs=-Xmx2048m
```

### Issue 5: "No toolchains found"

```
Error: No toolchains found in the NDK
```

**Solution:**
- Update to latest NDK (r25c+)
- Check NDK installation is complete
- Delete `.gradle` and `.cxx` folders, rebuild

### Issue 6: C++ compilation errors

```
error: use of undeclared identifier 'std::vector'
```

**Solution:**
Ensure C++17 in `CMakeLists.txt`:
```cmake
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
```

### Issue 7: JNI method not found at runtime

```
UnsatisfiedLinkError: No implementation found for ...
```

**Solution:**
1. Check JNI method signatures match exactly
2. Verify library name: `System.loadLibrary("cadmium_dsp")`
3. ProGuard: ensure native methods not stripped
   ```proguard
   -keepclasseswithmembernames class * {
       native <methods>;
   }
   ```

## Advanced Build Options

### Debug Native Code

Enable debug symbols:

```cmake
# CMakeLists.txt
target_compile_options(cadmium_dsp PRIVATE
    -g      # Debug symbols
    -O0     # No optimization
)
```

Then debug with LLDB in Android Studio.

### Optimization Levels

```cmake
# CMakeLists.txt
# -O0: No optimization (debug)
# -O1: Basic optimization
# -O2: Moderate optimization (recommended)
# -O3: Aggressive optimization
# -Os: Optimize for size
target_compile_options(cadmium_dsp PRIVATE -O2)
```

### Enable NEON SIMD (ARM)

```kotlin
// build.gradle.kts
externalNativeBuild {
    cmake {
        cppFlags += "-mfpu=neon"
        arguments += "-DANDROID_ARM_NEON=TRUE"
    }
}
```

### Static Analysis

Enable compiler warnings:

```cmake
target_compile_options(cadmium_dsp PRIVATE
    -Wall -Wextra -Wpedantic
    -Wconversion -Wshadow
    -Werror  # Treat warnings as errors
)
```

## Continuous Integration

### GitHub Actions Example

```yaml
name: Build

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'

      - name: Setup Android SDK
        uses: android-actions/setup-android@v2

      - name: Build
        run: ./gradlew :android-library:assembleRelease

      - name: Upload AAR
        uses: actions/upload-artifact@v3
        with:
          name: library-aar
          path: android-library/build/outputs/aar/*.aar
```

## Performance Profiling

### Build with Profiling

```cmake
# Enable profiling
target_compile_options(cadmium_dsp PRIVATE
    -pg                    # GNU profiler
    -fno-omit-frame-pointer
)
```

### Measure Build Time

```bash
# Gradle build scan
./gradlew :android-library:assembleDebug --scan

# Time the build
time ./gradlew clean :android-library:assembleRelease
```

## Clean Build

Remove all build artifacts:

```bash
# Gradle clean
./gradlew clean

# Manual clean
rm -rf android-library/build
rm -rf android-library/.cxx
rm -rf .gradle
```

## Next Steps

After successful build:

1. **Run Tests:** See `QUICKSTART.md`
2. **Integrate into App:** Add AAR to your project
3. **Profile Performance:** Use Android Profiler
4. **Optimize:** Tune compiler flags for your use case

## Resources

- [Android NDK Guide](https://developer.android.com/ndk/guides)
- [CMake Documentation](https://cmake.org/documentation/)
- [Gradle Build Guide](https://developer.android.com/studio/build)
