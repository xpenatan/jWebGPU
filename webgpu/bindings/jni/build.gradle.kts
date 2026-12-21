import buildlogic.configureDesktopNativeJars
import buildlogic.registerAndroidAar

plugins {
    id("java-library")
}

val moduleName = "webgpu-jni"

base {
    archivesName.set(moduleName)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    withJavadocJar()
    withSourcesJar()
}

configureDesktopNativeJars("jni", "webgpu-desktop-jni")
val wgpuAar = registerAndroidAar("wgpu")
val dawnAar = registerAndroidAar("dawn")

// The legacy desktop coordinate and both Android AARs share the same Java binding.
fun MavenPublication.dependsOnJni() {
    pom.withXml {
        val dependency = asNode().appendNode("dependencies").appendNode("dependency")
        dependency.appendNode("groupId", groupId)
        dependency.appendNode("artifactId", moduleName)
        dependency.appendNode("version", version)
        dependency.appendNode("scope", "compile")
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = moduleName
            from(components["java"])
        }
        create<MavenPublication>("mavenDesktop") {
            artifactId = "webgpu-desktop-jni"
            pom.packaging = "pom"
            dependsOnJni()
        }
        create<MavenPublication>("mavenWgpu") {
            artifactId = "webgpu-android-wgpu"
            artifact(wgpuAar)
            dependsOnJni()
        }
        create<MavenPublication>("mavenDawn") {
            artifactId = "webgpu-android-dawn"
            artifact(dawnAar)
            dependsOnJni()
        }
    }
}
