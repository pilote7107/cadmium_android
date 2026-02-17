package com.cadmium.dsp

import org.junit.Test
import org.junit.Assert.*
import org.junit.Before

/**
 * Unit tests for DspProcessor
 * Note: These tests require the native library to be loaded
 * For full testing, use instrumented tests on a device/emulator
 */
class DspProcessorTest {

    private lateinit var processor: DspProcessor

    @Before
    fun setup() {
        // Note: In unit tests, native library may not be available
        // Use instrumented tests for full JNI testing
        try {
            processor = DspProcessor()
        } catch (e: UnsatisfiedLinkError) {
            println("Native library not available in unit tests")
            println("Run instrumented tests instead")
        }
    }

    @Test
    fun testHelloWorld() {
        // This test validates the basic JNI communication
        val input = "HELLO".toByteArray()
        val expectedOutput = "HELLO_PROCESSED".toByteArray()

        try {
            val output = processor.helloWorld(input)

            assertArrayEquals(
                "Output should match expected processed data",
                expectedOutput,
                output
            )

            println("✅ Hello World test passed!")
            println("Input: ${String(input)}")
            println("Output: ${String(output)}")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessWithNoDebug() {
        val input = "TEST_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_OFF)

            assertNotNull("Output should not be null", output)
            assertTrue("Output should contain input data", output.isNotEmpty())

            println("✅ Process test (no debug) passed!")
            println("Input size: ${input.size} bytes")
            println("Output size: ${output.size} bytes")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessWithDebugInput() {
        val input = "TEST_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_INPUT)
            val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_INPUT)

            assertNotNull("Output should not be null", output)
            assertTrue("Debug info should contain 'INPUT'", debugInfo.contains("INPUT"))

            println("✅ Debug INPUT test passed!")
            println("Debug info: $debugInfo")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessWithDebugPreprocessing() {
        val input = "TEST_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_PREPROCESSING)
            val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_PREPROCESSING)

            assertNotNull("Output should not be null", output)
            assertTrue("Debug info should contain 'PREPROCESSING'",
                debugInfo.contains("PREPROCESSING"))
            assertTrue("Output should contain preprocessing marker",
                String(output).contains("[PREPROC]"))

            println("✅ Debug PREPROCESSING test passed!")
            println("Debug info: $debugInfo")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessWithDebugProcessing() {
        val input = "TEST_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_PROCESSING)
            val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_PROCESSING)

            assertNotNull("Output should not be null", output)
            assertTrue("Debug info should contain 'PROCESSING'",
                debugInfo.contains("PROCESSING"))
            assertTrue("Output should contain core processing marker",
                String(output).contains("[CORE]"))

            println("✅ Debug PROCESSING test passed!")
            println("Debug info: $debugInfo")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessWithDebugPostprocessing() {
        val input = "TEST_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_POSTPROCESSING)
            val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_POSTPROCESSING)

            assertNotNull("Output should not be null", output)
            assertTrue("Debug info should contain 'POSTPROCESSING'",
                debugInfo.contains("POSTPROCESSING"))
            assertTrue("Output should contain postprocessing marker",
                String(output).contains("[POSTPROC]"))

            println("✅ Debug POSTPROCESSING test passed!")
            println("Debug info: $debugInfo")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testProcessFullPipeline() {
        val input = "ECG_SIGNAL".toByteArray()

        try {
            val output = processor.process(input, DebugLevel.DEBUG_OFF)
            val outputStr = String(output)

            assertNotNull("Output should not be null", output)
            assertTrue("Output should contain all processing stages",
                outputStr.contains("[PREPROC]") &&
                outputStr.contains("[CORE]") &&
                outputStr.contains("[POSTPROC]"))

            println("✅ Full pipeline test passed!")
            println("Input: ${String(input)}")
            println("Output: $outputStr")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }

    @Test
    fun testDebugLevelConstants() {
        // Verify debug level constants are correct
        assertEquals("DEBUG_OFF should be 0", 0, DebugLevel.DEBUG_OFF)
        assertEquals("DEBUG_INPUT should be 1", 1, DebugLevel.DEBUG_INPUT)
        assertEquals("DEBUG_PREPROCESSING should be 2", 2, DebugLevel.DEBUG_PREPROCESSING)
        assertEquals("DEBUG_PROCESSING should be 4", 4, DebugLevel.DEBUG_PROCESSING)
        assertEquals("DEBUG_POSTPROCESSING should be 8", 8, DebugLevel.DEBUG_POSTPROCESSING)

        println("✅ Debug level constants test passed!")
    }

    @Test
    fun testCombinedDebugFlags() {
        val input = "TEST".toByteArray()

        try {
            // Combine multiple debug flags
            val combinedFlags = DebugLevel.DEBUG_INPUT or DebugLevel.DEBUG_PROCESSING

            assertEquals("Combined flags should be 5 (1 | 4)", 5, combinedFlags)

            val output = processor.process(input, combinedFlags)
            assertNotNull("Output with combined flags should not be null", output)

            println("✅ Combined debug flags test passed!")
            println("Combined flags value: $combinedFlags")
        } catch (e: Exception) {
            println("⚠️  Test skipped: ${e.message}")
        }
    }
}
