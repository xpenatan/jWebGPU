package buildlogic

import org.gradle.api.Project
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.bundling.Jar
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType

fun Project.publishBinding(moduleName: String) {
    extensions.getByType<BasePluginExtension>().archivesName.set(moduleName)

    // Native runners and the publishing runner can have different project versions.
    val classifiers = layout.buildDirectory.dir("classifiers")
    tasks.withType<Jar>().configureEach {
        if (name.endsWith("_jar")) {
            destinationDirectory.set(classifiers)
            archiveFileName.set(archiveClassifier.map { "$it.jar" })
        }
    }

    // Publish the collected jParser JARs without running native compilers on the upload host.
    val requested = gradle.startParameter.taskNames.map { it.substringAfterLast(':') }
    val availableOnly = "prepareRelease" in requested && "publish" !in requested && "publishRelease" !in requested
    val binding = name
    extensions.getByType<PublishingExtension>().publications.create<MavenPublication>("maven") {
        artifactId = moduleName
        from(components.getByName("java"))

        fun attach(id: String) {
            val jar = classifiers.get().file("$id.jar").asFile
            if (!availableOnly || jar.isFile) {
                artifact(jar) { classifier = id }
            }
        }

        fun desktop(backend: String) {
            attach("windows-x86_64-$backend")
            attach("linux-x86_64-$backend")
            attach("macos-x86_64-$backend")
            attach("macos-aarch64-$backend")
        }

        fun android(backend: String) {
            attach("android-arm64-v8a-$backend")
            attach("android-armeabi-v7a-$backend")
            attach("android-x86-$backend")
            attach("android-x86_64-$backend")
        }

        if (binding == "web") {
            attach("wasm-standalone")
            attach("wasm-shared")
        } else {
            desktop("wgpu")
            desktop("dawn")
            if (binding == "jni") {
                android("wgpu")
                android("dawn")
            }
        }
    }
}
