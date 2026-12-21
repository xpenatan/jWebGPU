package buildlogic

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.attributes.Usage
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.bundling.Zip
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import java.io.File

/** Packages the existing JNI/FFM native outputs for each desktop platform and backend. */
fun Project.configureDesktopNativeJars(bridge: String, artifactName: String) {
    val nativeRoot = rootProject.file("webgpu/builder/build/staged")
    val taskNames = gradle.startParameter.taskNames
    fun requested(name: String) = taskNames.any { it == name || it.endsWith(":$name") }
    // Local release preparation packages available outputs; a full publish still requires all platforms.
    val availableOnly = requested("prepareRelease") && !requested("publish") && !requested("publishRelease")
    val publications = extensions.getByType<PublishingExtension>().publications

    fun registerNativeJar(backend: String, platform: String, host: String, binary: String) {
        val suffix = "${backend}_$platform"
        val artifactId = "$artifactName-$suffix"
        val nativeFile = nativeRoot.resolve("$backend/$platform/$bridge/$binary")
        val nativeJar = tasks.register<Jar>("nativeJar_$suffix") {
            from(nativeFile)
            manifest.attributes(mapOf("JParser-Native-Platform" to host))
            archiveBaseName.set(artifactId)
            archiveClassifier.set("")
            doFirst {
                if (!nativeFile.isFile) {
                    throw GradleException("Missing desktop ${bridge.uppercase()} $backend native library for $platform: ${nativeFile.absolutePath}")
                }
            }
        }

        nativeRuntime("nativeRuntime_$suffix", artifactId, nativeJar)

        if (!availableOnly || nativeFile.isFile) {
            publications.create<MavenPublication>("mavenNative_$suffix") {
                this.artifactId = artifactId
                artifact(nativeJar)
            }
        }
    }

    registerNativeJar("wgpu", "windows_x64", "windows-x86_64", "jWebGPU.dll")
    registerNativeJar("dawn", "windows_x64", "windows-x86_64", "jWebGPU.dll")
    registerNativeJar("wgpu", "linux_x64", "linux-x86_64", "libjWebGPU.so")
    registerNativeJar("dawn", "linux_x64", "linux-x86_64", "libjWebGPU.so")
    registerNativeJar("wgpu", "mac_x64", "macos-x86_64", "libjWebGPU.dylib")
    registerNativeJar("dawn", "mac_x64", "macos-x86_64", "libjWebGPU.dylib")
    registerNativeJar("wgpu", "mac_arm64", "macos-aarch64", "libjWebGPU.dylib")
    registerNativeJar("dawn", "mac_arm64", "macos-aarch64", "libjWebGPU.dylib")
}

/** Packages the staged JNI libraries without applying the Android plugin to the Java binding. */
fun Project.registerAndroidAar(backend: String): TaskProvider<Zip> {
    val nativeRoot = rootProject.file("webgpu/builder/build/staged/$backend/android")
    return tasks.register<Zip>("bundle${backend.replaceFirstChar { it.uppercaseChar() }}ReleaseAar") {
        archiveBaseName.set("webgpu-android-$backend")
        archiveExtension.set("aar")
        destinationDirectory.set(layout.buildDirectory.dir("outputs/aar"))
        inputs.file("src/android/AndroidManifest.xml")
        from("src/android/AndroidManifest.xml")
        fun includeAbi(abi: String) {
            val library = nativeRoot.resolve("$abi/libjWebGPU.so")
            inputs.file(library)
            from(library) { into("jni/$abi") }
        }
        includeAbi("arm64-v8a")
        includeAbi("armeabi-v7a")
        includeAbi("x86")
        includeAbi("x86_64")
    }
}

/** Publishes the browser payload separately from its Java implementation. */
fun Project.configureWasmJar(artifactName: String, files: List<File>) {
    val wasmJar = tasks.register<Jar>("wasmJar") {
        from(files)
        doFirst {
            val missing = files.firstOrNull { !it.isFile }
            check(missing == null) { "Missing browser payload $missing" }
        }
        archiveBaseName.set(artifactName)
        archiveClassifier.set("")
    }
    extensions.getByType<PublishingExtension>().publications.create<MavenPublication>("mavenWasm") {
        artifactId = artifactName
        artifact(wasmJar)
    }
}

/** Exposes the same native artifact to includeBuild consumers, with its own capability. */
private fun Project.nativeRuntime(name: String, artifactName: String, jar: TaskProvider<Jar>): Configuration {
    val groupId = extensions.getByType<VersionCatalogsExtension>()
        .named("libs").findVersion("jWebGPUGroup").get().requiredVersion
    return configurations.create(name) {
        isCanBeConsumed = true
        isCanBeResolved = false
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
        }
        outgoing.capability("$groupId:$artifactName:${project.version}")
        outgoing.artifact(jar)
    }
}
