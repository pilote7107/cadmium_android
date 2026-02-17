package com.cadmium.dsp

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.runner.RunWith

/**
 * Instrumented tests for DspProcessor
 * These tests run on an Android device/emulator and can access native libraries
 */
@RunWith(AndroidJUnit4::class)
class DspProcessorInstrumentedTest {

    private lateinit var processor: DspProcessor

    @Before
    fun setup() {
        // Verify we're running on Android
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.cadmium.dsp.test", appContext.packageName)

        // Initialize processor
        processor = DspProcessor()
    }

    @After
    fun tearDown() {
        processor.destroy()
    }

    @Test
    fun testHelloWorld() {
        println("\n========================================")
        println("TEST: Hello World")
        println("========================================")

        val input = "HELLO".toByteArray()
        val expectedOutput = "HELLO_PROCESSED".toByteArray()

        val output = processor.helloWorld(input)

        println("Input:  ${String(input)}")
        println("Output: ${String(output)}")

        assertArrayEquals(
            "Output should match expected processed data",
            expectedOutput,
            output
        )

        println("✅ Hello World test PASSED!")
    }

    @Test
    fun testProcessWithDebugOff() {
        println("\n========================================")
        println("TEST: Process with DEBUG_OFF")
        println("========================================")

        val input = "TEST_SIGNAL".toByteArray()
        val output = processor.process(input, DebugLevel.DEBUG_OFF)
        val outputStr = String(output)

        println("Input:  ${String(input)}")
        println("Output: $outputStr")

        assertNotNull("Output should not be null", output)
        assertTrue("Output should contain preprocessing marker",
            outputStr.contains("[PREPROC]"))
        assertTrue("Output should contain core processing marker",
            outputStr.contains("[CORE]"))
        assertTrue("Output should contain postprocessing marker",
            outputStr.contains("[POSTPROC]"))

        println("✅ Full pipeline test PASSED!")
    }

    @Test
    fun testProcessWithDebugInput() {
        println("\n========================================")
        println("TEST: Process with DEBUG_INPUT")
        println("========================================")

        val input = "TEST_SIGNAL".toByteArray()
        val output = processor.process(input, DebugLevel.DEBUG_INPUT)
        val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_INPUT)

        println("Debug Info: $debugInfo")
        println("Output: ${String(output)}")

        assertNotNull("Output should not be null", output)
        assertTrue("Debug info should contain 'INPUT'", debugInfo.contains("INPUT"))
        assertArrayEquals("Output should be unchanged at INPUT stage", input, output)

        println("✅ DEBUG_INPUT test PASSED!")
    }

    @Test
    fun testProcessWithDebugPreprocessing() {
        println("\n========================================")
        println("TEST: Process with DEBUG_PREPROCESSING")
        println("========================================")

        val input = "TEST_SIGNAL".toByteArray()
        val output = processor.process(input, DebugLevel.DEBUG_PREPROCESSING)
        val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_PREPROCESSING)
        val outputStr = String(output)

        println("Debug Info: $debugInfo")
        println("Output: $outputStr")

        assertNotNull("Output should not be null", output)
        assertTrue("Debug info should contain 'PREPROCESSING'",
            debugInfo.contains("PREPROCESSING"))
        assertTrue("Output should contain preprocessing marker",
            outputStr.contains("[PREPROC]"))
        assertFalse("Output should NOT contain core processing marker yet",
            outputStr.contains("[CORE]"))

        println("✅ DEBUG_PREPROCESSING test PASSED!")
    }

    @Test
    fun testProcessWithDebugProcessing() {
        println("\n========================================")
        println("TEST: Process with DEBUG_PROCESSING")
        println("========================================")

        val input = "TEST_SIGNAL".toByteArray()
        val output = processor.process(input, DebugLevel.DEBUG_PROCESSING)
        val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_PROCESSING)
        val outputStr = String(output)

        println("Debug Info: $debugInfo")
        println("Output: $outputStr")

        assertNotNull("Output should not be null", output)
        assertTrue("Debug info should contain 'PROCESSING'",
            debugInfo.contains("PROCESSING"))
        assertTrue("Output should contain preprocessing marker",
            outputStr.contains("[PREPROC]"))
        assertTrue("Output should contain core processing marker",
            outputStr.contains("[CORE]"))
        assertFalse("Output should NOT contain postprocessing marker yet",
            outputStr.contains("[POSTPROC]"))

        println("✅ DEBUG_PROCESSING test PASSED!")
    }

    @Test
    fun testProcessWithDebugPostprocessing() {
        println("\n========================================")
        println("TEST: Process with DEBUG_POSTPROCESSING")
        println("========================================")

        val input = "TEST_SIGNAL".toByteArray()
        val output = processor.process(input, DebugLevel.DEBUG_POSTPROCESSING)
        val debugInfo = processor.getDebugInfo(input, DebugLevel.DEBUG_POSTPROCESSING)
        val outputStr = String(output)

        println("Debug Info: $debugInfo")
        println("Output: $outputStr")

        assertNotNull("Output should not be null", output)
        assertTrue("Debug info should contain 'POSTPROCESSING'",
            debugInfo.contains("POSTPROCESSING"))
        assertTrue("Output should contain all markers",
            outputStr.contains("[PREPROC]") &&
            outputStr.contains("[CORE]") &&
            outputStr.contains("[POSTPROC]"))

        println("✅ DEBUG_POSTPROCESSING test PASSED!")
    }

    @Test
    fun testCombinedDebugFlags() {
        println("\n========================================")
        println("TEST: Combined Debug Flags")
        println("========================================")

        val input = "TEST".toByteArray()
        val combinedFlags = DebugLevel.DEBUG_INPUT or DebugLevel.DEBUG_PROCESSING

        assertEquals("Combined flags should be 5 (1 | 4)", 5, combinedFlags)

        val output = processor.process(input, combinedFlags)
        assertNotNull("Output with combined flags should not be null", output)

        println("Combined flags value: $combinedFlags")
        println("Output: ${String(output)}")
        println("✅ Combined flags test PASSED!")
    }

    @Test
    fun testDebugLevelConstants() {
        println("\n========================================")
        println("TEST: Debug Level Constants")
        println("========================================")

        assertEquals("DEBUG_OFF should be 0", 0, DebugLevel.DEBUG_OFF)
        assertEquals("DEBUG_INPUT should be 1", 1, DebugLevel.DEBUG_INPUT)
        assertEquals("DEBUG_PREPROCESSING should be 2", 2, DebugLevel.DEBUG_PREPROCESSING)
        assertEquals("DEBUG_PROCESSING should be 4", 4, DebugLevel.DEBUG_PROCESSING)
        assertEquals("DEBUG_POSTPROCESSING should be 8", 8, DebugLevel.DEBUG_POSTPROCESSING)

        println("All debug level constants are correct:")
        println("  DEBUG_OFF = ${DebugLevel.DEBUG_OFF}")
        println("  DEBUG_INPUT = ${DebugLevel.DEBUG_INPUT}")
        println("  DEBUG_PREPROCESSING = ${DebugLevel.DEBUG_PREPROCESSING}")
        println("  DEBUG_PROCESSING = ${DebugLevel.DEBUG_PROCESSING}")
        println("  DEBUG_POSTPROCESSING = ${DebugLevel.DEBUG_POSTPROCESSING}")
        println("✅ Constants test PASSED!")
    }

    @Test
    fun testPerformance() {
        println("\n========================================")
        println("TEST: Performance")
        println("========================================")

        val testSizes = listOf(100, 1000, 10000)

        for (size in testSizes) {
            val data = ByteArray(size) { it.toByte() }

            val startTime = System.nanoTime()
            processor.process(data, DebugLevel.DEBUG_OFF)
            val endTime = System.nanoTime()

            val durationMs = (endTime - startTime) / 1_000_000.0
            val throughput = size / durationMs

            println("Size: ${size.toString().padStart(6)} bytes | " +
                    "Time: ${String.format("%.3f", durationMs)} ms | " +
                    "Throughput: ${String.format("%.2f", throughput)} KB/ms")

            assertTrue("Processing should complete in reasonable time",
                durationMs < 1000) // Should be much faster than 1 second
        }

        println("✅ Performance test PASSED!")
    }
}
