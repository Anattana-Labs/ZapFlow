# R8 full-mode release rules for ZapFlow.
# Library consumer rules (Room, kotlinx.serialization, Glasmio JNI, Compose) are merged automatically.

# Strip verbose/debug logging calls in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
