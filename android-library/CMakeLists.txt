cmake_minimum_required(VERSION 3.22.1)

project("cadmium_dsp")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Include directories
include_directories(
    ${CMAKE_SOURCE_DIR}/../native/include
)

# Source files
set(NATIVE_SOURCES
    ${CMAKE_SOURCE_DIR}/../native/src/ecg_processor.cpp
)

set(JNI_SOURCES
    ${CMAKE_SOURCE_DIR}/src/main/cpp/jni_bridge.cpp
)

# Create shared library
add_library(
    cadmium_dsp
    SHARED
    ${NATIVE_SOURCES}
    ${JNI_SOURCES}
)

# Link against Android log library
find_library(log-lib log)

target_link_libraries(
    cadmium_dsp
    ${log-lib}
)

# Compiler flags
target_compile_options(cadmium_dsp PRIVATE
    -Wall
    -Wextra
    -Werror
    -O2
)
