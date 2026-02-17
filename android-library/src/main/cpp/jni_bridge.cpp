#include <jni.h>
#include <string>
#include <vector>
#include "ecg_processor.h"

using namespace cadmium;

// Global processor instance
static EcgProcessor* g_processor = nullptr;

/**
 * Helper function to convert jbyteArray to std::vector<uint8_t>
 */
std::vector<uint8_t> jbyteArrayToVector(JNIEnv* env, jbyteArray array) {
    jsize length = env->GetArrayLength(array);
    std::vector<uint8_t> result(length);

    jbyte* bytes = env->GetByteArrayElements(array, nullptr);
    for (jsize i = 0; i < length; i++) {
        result[i] = static_cast<uint8_t>(bytes[i]);
    }
    env->ReleaseByteArrayElements(array, bytes, JNI_ABORT);

    return result;
}

/**
 * Helper function to convert std::vector<uint8_t> to jbyteArray
 */
jbyteArray vectorToJbyteArray(JNIEnv* env, const std::vector<uint8_t>& data) {
    jbyteArray result = env->NewByteArray(data.size());
    env->SetByteArrayRegion(result, 0, data.size(),
                           reinterpret_cast<const jbyte*>(data.data()));
    return result;
}

extern "C" {

/**
 * Initialize the DSP processor
 * Called once when the library is loaded
 */
JNIEXPORT void JNICALL
Java_com_cadmium_dsp_DspProcessor_nativeInit(JNIEnv* env, jobject thiz) {
    (void)env;
    (void)thiz;
    if (g_processor == nullptr) {
        g_processor = new EcgProcessor();
    }
}

/**
 * Cleanup the DSP processor
 * Called when the library is unloaded
 */
JNIEXPORT void JNICALL
Java_com_cadmium_dsp_DspProcessor_nativeDestroy(JNIEnv* env, jobject thiz) {
    (void)env;
    (void)thiz;
    if (g_processor != nullptr) {
        delete g_processor;
        g_processor = nullptr;
    }
}

/**
 * Hello World test function
 * Validates JNI communication is working correctly
 *
 * @param inputData Byte array to process
 * @return Byte array with "_PROCESSED" appended
 */
JNIEXPORT jbyteArray JNICALL
Java_com_cadmium_dsp_DspProcessor_nativeHelloWorld(
    JNIEnv* env,
    jobject thiz,
    jbyteArray inputData) {
    (void)thiz;

    if (g_processor == nullptr) {
        return nullptr;
    }

    // Convert Java byte array to C++ vector
    std::vector<uint8_t> input = jbyteArrayToVector(env, inputData);

    // Process
    std::vector<uint8_t> output = g_processor->helloWorld(input);

    // Convert back to Java byte array
    return vectorToJbyteArray(env, output);
}

/**
 * Process ECG signal data
 *
 * @param inputData Raw ECG signal data
 * @param debugLevel Debug flags (combination of DebugLevel values)
 * @return Processed byte array
 */
JNIEXPORT jbyteArray JNICALL
Java_com_cadmium_dsp_DspProcessor_nativeProcess(
    JNIEnv* env,
    jobject thiz,
    jbyteArray inputData,
    jint debugLevel) {
    (void)thiz;

    if (g_processor == nullptr) {
        return nullptr;
    }

    // Convert Java byte array to C++ vector
    std::vector<uint8_t> input = jbyteArrayToVector(env, inputData);

    // Process with debug level
    DspResult result = g_processor->process(input, static_cast<uint32_t>(debugLevel));

    // Convert back to Java byte array
    return vectorToJbyteArray(env, result.data);
}

/**
 * Get debug information from last processing
 *
 * @param inputData Raw ECG signal data
 * @param debugLevel Debug flags
 * @return Debug information string
 */
JNIEXPORT jstring JNICALL
Java_com_cadmium_dsp_DspProcessor_nativeGetDebugInfo(
    JNIEnv* env,
    jobject thiz,
    jbyteArray inputData,
    jint debugLevel) {
    (void)thiz;

    if (g_processor == nullptr) {
        return env->NewStringUTF("");
    }

    // Convert Java byte array to C++ vector
    std::vector<uint8_t> input = jbyteArrayToVector(env, inputData);

    // Process with debug level
    DspResult result = g_processor->process(input, static_cast<uint32_t>(debugLevel));

    // Return debug info
    return env->NewStringUTF(result.debugInfo.c_str());
}

} // extern "C"
