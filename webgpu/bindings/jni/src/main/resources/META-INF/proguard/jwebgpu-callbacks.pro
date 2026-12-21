# JNI retainListener resolves this callback by name and signature.
-keepclassmembers class * implements com.github.xpenatan.webgpu.IntListener {
    public void accept(int);
}
