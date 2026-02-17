#ifndef CADMIUM_ECG_PROCESSOR_H
#define CADMIUM_ECG_PROCESSOR_H

#include "debug_flags.h"
#include <vector>
#include <string>
#include <cstdint>

namespace cadmium {

/**
 * Result structure containing processed data and debug information
 */
struct DspResult {
    std::vector<uint8_t> data;      // Processed data
    DebugStage stage;                // Stage where processing stopped
    std::string debugInfo;           // Debug information string

    DspResult() : stage(STAGE_NONE) {}
};

/**
 * ECG Signal Processor
 * Handles multi-lead ECG signal processing with debug capabilities
 */
class EcgProcessor {
public:
    EcgProcessor();
    ~EcgProcessor();

    /**
     * Process ECG signal data
     * @param inputData Raw input byte array
     * @param debugLevel Debug flags (combination of DebugLevel values)
     * @return DspResult with processed data and debug info
     */
    DspResult process(const std::vector<uint8_t>& inputData, uint32_t debugLevel);

    /**
     * Simple hello world test for JNI validation
     * @param inputData Input byte array
     * @return Modified byte array with "_PROCESSED" appended
     */
    std::vector<uint8_t> helloWorld(const std::vector<uint8_t>& inputData);

private:
    // Processing pipeline stages
    std::vector<uint8_t> preprocessData(const std::vector<uint8_t>& data);
    std::vector<uint8_t> processCore(const std::vector<uint8_t>& data);
    std::vector<uint8_t> postprocessData(const std::vector<uint8_t>& data);

    // Debug helper
    std::string generateDebugInfo(DebugStage stage, size_t dataSize);
};

} // namespace cadmium

#endif // CADMIUM_ECG_PROCESSOR_H
