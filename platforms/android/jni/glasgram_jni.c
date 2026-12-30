#include <jni.h>
#include <stdlib.h>

extern char *glasgram_version(void);
extern char *glasgram_icons_json(void);
extern char *glasgram_transform_text(const char *mode, const char *input);
extern void glasgram_free_string(char *ptr);

static jstring take_rust_string(JNIEnv *env, char *ptr) {
    if (!ptr) {
        return (*env)->NewStringUTF(env, "");
    }
    jstring result = (*env)->NewStringUTF(env, ptr);
    glasgram_free_string(ptr);
    return result;
}

JNIEXPORT jstring JNICALL
Java_app_glasgram_android_GlasgramNative_nativeVersion(JNIEnv *env, jclass clazz) {
    (void)clazz;
    return take_rust_string(env, glasgram_version());
}

JNIEXPORT jstring JNICALL
Java_app_glasgram_android_GlasgramNative_nativeIconsJson(JNIEnv *env, jclass clazz) {
    (void)clazz;
    return take_rust_string(env, glasgram_icons_json());
}

JNIEXPORT jstring JNICALL
Java_app_glasgram_android_GlasgramNative_nativeTransformText(JNIEnv *env, jclass clazz, jstring mode, jstring input) {
    (void)clazz;
    if (!mode || !input) {
        return (*env)->NewStringUTF(env, "");
    }
    const char *c_mode = (*env)->GetStringUTFChars(env, mode, NULL);
    const char *c_input = (*env)->GetStringUTFChars(env, input, NULL);
    char *out = glasgram_transform_text(c_mode, c_input);
    (*env)->ReleaseStringUTFChars(env, mode, c_mode);
    (*env)->ReleaseStringUTFChars(env, input, c_input);
    return take_rust_string(env, out);
}
