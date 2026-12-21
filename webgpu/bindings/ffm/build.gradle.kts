import buildlogic.configureDesktopNativeJars

plugins {
    id("java-library")
}

val moduleName = "webgpu-desktop-ffm"

base {
    archivesName.set(moduleName)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = moduleName
            from(components["java"])
        }
    }
}

configureDesktopNativeJars(
    bridge = "ffm",
    artifactName = moduleName
)
