#ifndef CADMIUM_DEBUG_FLAGS_H
#define CADMIUM_DEBUG_FLAGS_H

#include <cstdint>

namespace cadmium {

/**
 * Debug levels for DSP processing pipeline
 * Can be combined using bitwise OR
 */
enum DebugLevel : uint32_t {
    DEBUG_OFF = 0,
    DEBUG_INPUT = 1 << 0,           // Return after input reception
    DEBUG_PREPROCESSING = 1 << 1,   // Return after preprocessing
    DEBUG_PROCESSING = 1 << 2,      // Return after core DSP processing
    DEBUG_POSTPROCESSING = 1 << 3,  // Return after postprocessing
    DEBUG_FULL = 0xFFFFFFFF         // All debug flags enabled
};

/**
 * Debug stage identifiers
 */
enum DebugStage {
    STAGE_NONE = 0,
    STAGE_INPUT = 1,
    STAGE_PREPROCESSING = 2,
    STAGE_PROCESSING = 3,
    STAGE_POSTPROCESSING = 4,
    STAGE_COMPLETE = 5
};

} // namespace cadmium

#endif // CADMIUM_DEBUG_FLAGS_H
