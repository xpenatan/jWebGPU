# JNI retainListener resolves this callback by name and signature.
-keepclassmembers class * implements com.github.xpenatan.webgpu.IntListener {
    public void accept(int);
}

# DirectBuffer.cpp uses the standard JNI symbol for this method.
-keep class com.github.xpenatan.webgpu.WGPUBufferAddress {
    private static native long baseAddress(java.nio.ByteBuffer);
}
