package com.cadmium.dsp.example

import com.cadmium.dsp.DspProcessor
import com.cadmium.dsp.DebugLevel

/**
 * Example usage of the Cadmium DSP library
 * This demonstrates the main features and debugging capabilities
 */
class ExampleUsage {

    fun runAllExamples() {
        val processor = DspProcessor()

        example1_HelloWorld(processor)
        example2_BasicProcessing(processor)
        example3_DebugFlags(processor)
        example4_EcgSimulation(processor)

        processor.destroy()
    }

    /**
     * Example 1: Hello World
     * Validates JNI communication is working
     */
    private fun example1_HelloWorld(processor: DspProcessor) {
        println("\n" + "=".repeat(50))
        println("Example 1: Hello World (JNI Validation)")
        println("=".repeat(50))

        val input = "HELLO".toByteArray()
        val output = processor.helloWorld(input)

        println("Input:  ${String(input)}")
        println("Output: ${String(output)}")
        println("✅ JNI communication verified!")
    }

    /**
     * Example 2: Basic Processing
     * Process data through the full pipeline
     */
    private fun example2_BasicProcessing(processor: DspProcessor) {
        println("\n" + "=".repeat(50))
        println("Example 2: Basic Processing")
        println("=".repeat(50))

        val ecgData = "RAW_ECG_SIGNAL".toByteArray()
        val processed = processor.process(ecgData, DebugLevel.DEBUG_OFF)

        println("Input size:  ${ecgData.size} bytes")
        println("Output size: ${processed.size} bytes")
        println("Output data: ${String(processed)}")
        println("✅ Full pipeline executed!")
    }

    /**
     * Example 3: Debug Flags
     * Demonstrates debugging at different pipeline stages
     */
    private fun example3_DebugFlags(processor: DspProcessor) {
        println("\n" + "=".repeat(50))
        println("Example 3: Debug Flags")
        println("=".repeat(50))

        val testData = "TEST_SIGNAL".toByteArray()

        // Debug at each stage
        val stages = listOf(
            "INPUT" to DebugLevel.DEBUG_INPUT,
            "PREPROCESSING" to DebugLevel.DEBUG_PREPROCESSING,
            "PROCESSING" to DebugLevel.DEBUG_PROCESSING,
            "POSTPROCESSING" to DebugLevel.DEBUG_POSTPROCESSING
        )

        for ((stageName, debugLevel) in stages) {
            val output = processor.process(testData, debugLevel)
            val debugInfo = processor.getDebugInfo(testData, debugLevel)

            println("\n[$stageName Stage]")
            println("  Debug Info: $debugInfo")
            println("  Output Size: ${output.size} bytes")
        }

        println("\n✅ All debug stages tested!")
    }

    /**
     * Example 4: ECG Simulation
     * Simulates processing of multi-lead ECG data
     */
    private fun example4_EcgSimulation(processor: DspProcessor) {
        println("\n" + "=".repeat(50))
        println("Example 4: ECG Multi-Lead Simulation")
        println("=".repeat(50))

        // Simulate ECG leads (Lead I, II, III)
        val leads = mapOf(
            "Lead I" to generateMockEcgData(500),
            "Lead II" to generateMockEcgData(500),
            "Lead III" to generateMockEcgData(500)
        )

        for ((leadName, leadData) in leads) {
            println("\nProcessing $leadName...")

            // Process with preprocessing debug
            val processed = processor.process(leadData, DebugLevel.DEBUG_PREPROCESSING)
            val debugInfo = processor.getDebugInfo(leadData, DebugLevel.DEBUG_PREPROCESSING)

            println("  Input: ${leadData.size} bytes")
            println("  Output: ${processed.size} bytes")
            println("  $debugInfo")
        }

        // Process all leads together (combined)
        println("\nProcessing all leads combined...")
        val combinedData = leads.values.reduce { acc, bytes -> acc + bytes }
        val finalOutput = processor.process(combinedData, DebugLevel.DEBUG_OFF)

        println("  Combined input: ${combinedData.size} bytes")
        println("  Final output: ${finalOutput.size} bytes")
        println("\n✅ Multi-lead ECG simulation completed!")
    }

    /**
     * Generate mock ECG data for testing
     * In a real application, this would come from sensors
     */
    private fun generateMockEcgData(samples: Int): ByteArray {
        // Simulate ECG waveform (simplified sine wave pattern)
        return ByteArray(samples) { index ->
            val angle = (index * 2.0 * Math.PI) / 100.0
            val value = (Math.sin(angle) * 127).toInt()
            value.toByte()
        }
    }

    /**
     * Example 5: Performance Testing
     * Measure processing throughput
     */
    fun example5_PerformanceTest() {
        println("\n" + "=".repeat(50))
        println("Example 5: Performance Test")
        println("=".repeat(50))

        val processor = DspProcessor()
        val testSizes = listOf(100, 1000, 10000, 100000)

        for (size in testSizes) {
            val data = ByteArray(size) { it.toByte() }

            val startTime = System.nanoTime()
            processor.process(data, DebugLevel.DEBUG_OFF)
            val endTime = System.nanoTime()

            val durationMs = (endTime - startTime) / 1_000_000.0

            println("Size: ${size.toString().padStart(6)} bytes | " +
                    "Time: ${String.format("%.3f", durationMs)} ms | " +
                    "Throughput: ${String.format("%.2f", size / durationMs)} KB/ms")
        }

        processor.destroy()
        println("\n✅ Performance test completed!")
    }
}

/**
 * Main function to run all examples
 */
fun main() {
    println("╔════════════════════════════════════════════════╗")
    println("║   Cadmium Android DSP - Usage Examples        ║")
    println("╚════════════════════════════════════════════════╝")

    val examples = ExampleUsage()
    examples.runAllExamples()
    examples.example5_PerformanceTest()

    println("\n" + "=".repeat(50))
    println("All examples completed successfully! 🎉")
    println("=".repeat(50))
}
