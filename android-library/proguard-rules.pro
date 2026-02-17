# Add project specific ProGuard rules here.
# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep DspProcessor class
-keep class com.cadmium.dsp.DspProcessor { *; }
-keep class com.cadmium.dsp.DebugLevel { *; }
