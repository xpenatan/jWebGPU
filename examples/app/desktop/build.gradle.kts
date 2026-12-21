plugins {
    application
}

val bridge = providers.gradleProperty("bridge").getOrElse("jni")
val backend = providers.gradleProperty("backend").getOrElse("wgpu")
require(backend == "wgpu" || backend == "dawn") { "Expected -Pbackend=wgpu or dawn" }
val binding = when (bridge) {
    "jni" -> ":webgpu:bindings:jni"
    "ffm" -> ":webgpu:bindings:ffm"
    else -> error("Expected -Pbridge=jni or ffm")
}
val os = System.getProperty("os.name").lowercase()
val platform = when {
    os.startsWith("windows") -> "windows_x64"
    os.startsWith("mac") -> if (System.getProperty("os.arch") == "aarch64") "mac_arm64" else "mac_x64"
    else -> "linux_x64"
}

dependencies {
    implementation(project(":examples:app:core"))
    implementation(project(":examples:backend:desktop"))
    runtimeOnly(project(binding))
    runtimeOnly(project(path = binding, configuration = "nativeRuntime_${backend}_$platform"))
}

application {
    mainClass.set("com.github.xpenatan.webgpu.demo.app.Main")
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED",
        "-Djwebgpu.bridge=$bridge", "-Djwebgpu.backend=$backend") +
        if (os.startsWith("mac")) listOf("-XstartOnFirstThread") else emptyList()
}

tasks.named<JavaExec>("run") {
    systemProperty("studio.capture", providers.gradleProperty("capture").getOrElse("false"))
    systemProperty("studio.capture.path", layout.buildDirectory.dir("captures").get().asFile.absolutePath)
    systemProperty("jwebgpu.frames", providers.gradleProperty("frames").getOrElse("0"))
}
