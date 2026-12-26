#include <jni.h>

extern "C" JNIEXPORT jlong JNICALL
Java_com_github_xpenatan_webgpu_WGPUBufferAddress_baseAddress(JNIEnv* env, jclass, jobject buffer) {
    return reinterpret_cast<jlong>(env->GetDirectBufferAddress(buffer));
}
