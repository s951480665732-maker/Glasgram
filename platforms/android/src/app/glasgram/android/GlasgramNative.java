package app.glasgram.android;

/**
 * Thin JNI wrapper around Glasgram's pure-Rust core (libglasgram_core.so via libglasgram_jni.so).
 */
public final class GlasgramNative {
    private static final boolean LOADED;

    static {
        boolean ok = false;
        try {
            System.loadLibrary("glasgram_core");
            System.loadLibrary("glasgram_jni");
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        LOADED = ok;
    }

    private GlasgramNative() {}

    public static boolean isLoaded() {
        return LOADED;
    }

    public static String version() {
        if (!LOADED) return "2.0.0";
        try {
            String v = nativeVersion();
            return v != null ? v : "2.0.0";
        } catch (Throwable ignored) {
            return "2.0.0";
        }
    }

    public static String iconsJson() {
        if (!LOADED) return "";
        try {
            String j = nativeIconsJson();
            return j != null ? j : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String transformText(String mode, String input) {
        if (!LOADED || mode == null || input == null) return input;
        try {
            String out = nativeTransformText(mode, input);
            return out != null ? out : input;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private static native String nativeVersion();
    private static native String nativeIconsJson();
    private static native String nativeTransformText(String mode, String input);
}
