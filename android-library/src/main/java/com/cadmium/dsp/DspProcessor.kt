package com.cadmium.dsp

/**
 * Debug levels for DSP processing pipeline
 * Can be combined using bitwise OR
 */
object DebugLevel {
    const val DEBUG_OFF = 0
    const val DEBUG_INPUT = 1 shl 0              // Return after input reception
    const val DEBUG_PREPROCESSING = 1 shl 1       // Return after preprocessing
    const val DEBUG_PROCESSING = 1 shl 2          // Return after core DSP processing
    const val DEBUG_POSTPROCESSING = 1 shl 3      // Return after postprocessing
    const val DEBUG_FULL = 0xFFFFFFFF.toInt()    // All debug flags enabled
}

/**
 * Main DSP Processor class
 * Handles ECG signal processing via native C++ library
 */
class DspProcessor {

    companion object {
        // Load the native library
        init {
            System.loadLibrary("cadmium_dsp")
        }
    }

    init {
        // Initialize native processor
        nativeInit()
    }

    /**
     * Hello World test function
     * Validates JNI communication is working correctly
     *
     * @param inputData Byte array to send to native code
     * @return Byte array with "_PROCESSED" appended
     */
    fun helloWorld(inputData: ByteArray): ByteArray {
        return nativeHelloWorld(inputData) ?: ByteArray(0)
    }

    /**
     * Process ECG signal data
     *
     * @param inputData Raw ECG signal data
     * @param debugLevel Debug flags (default: DEBUG_OFF)
     * @return Processed byte array
     */
    fun process(inputData: ByteArray, debugLevel: Int = DebugLevel.DEBUG_OFF): ByteArray {
        return nativeProcess(inputData, debugLevel) ?: ByteArray(0)
    }

    /**
     * Get debug information from processing
     *
     * @param inputData Raw ECG signal data
     * @param debugLevel Debug flags to control processing stages
     * @return Debug information string
     */
    fun getDebugInfo(inputData: ByteArray, debugLevel: Int): String {
        return nativeGetDebugInfo(inputData, debugLevel) ?: ""
    }

    /**
     * Cleanup native resources
     * Should be called when the processor is no longer needed
     */
    fun destroy() {
        nativeDestroy()
    }

    // Native method declarations
    private external fun nativeInit()
    private external fun nativeDestroy()
    private external fun nativeHelloWorld(inputData: ByteArray): ByteArray?
    private external fun nativeProcess(inputData: ByteArray, debugLevel: Int): ByteArray?
    private external fun nativeGetDebugInfo(inputData: ByteArray, debugLevel: Int): String?
}
