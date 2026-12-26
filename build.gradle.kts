plugins {
    id("java")
    alias(libs.plugins.easyPublishing)
}

val checkoutCommit = providers.exec {
    workingDir(rootDir)
    commandLine("git", "rev-parse", "--verify", "HEAD")
}.standardOutput.asText
val snapshot = providers.gradleProperty("jWebGPUSnapshot").orElse(
    providers.environmentVariable("GITHUB_SHA").orElse(checkoutCommit).map { "${it.trim().take(7)}-SNAPSHOT" }
).get()
val buildVersion = if (extra["easyPublishing.releaseRequested"] == true) libs.versions.jWebGPURelease.get() else snapshot

tasks.register("printVersion") {
    doLast { println(buildVersion) }
}

allprojects {
    version = buildVersion

    repositories {
        mavenLocal {
            content {
                excludeGroup("com.github.xpenatan.jParser")
            }
        }
        google()
        mavenCentral()
        maven { url = uri("https://central.sonatype.com/repository/maven-snapshots/") }
        maven {
            url = uri("http://teavm.org/maven/repository/")
            isAllowInsecureProtocol = true
        }
    }

    configurations.configureEach {
        // Check for updates every sync
        resolutionStrategy.cacheChangingModulesFor(0, "seconds")
    }
}

easyPublishing {
    modules(
        ":webgpu:core",
        ":webgpu:bindings:jni",
        ":webgpu:bindings:ffm",
        ":webgpu:bindings:web",
    )

    groupId.set(libs.versions.jWebGPUGroup)
    releaseVersion.set(libs.versions.jWebGPURelease)
    snapshotVersion.set(snapshot)

    snapshotRepositoryUrl.set("https://central.sonatype.com/repository/maven-snapshots/")
    releaseRepositoryUrl.set("https://central.sonatype.com")
    username.set(providers.environmentVariable("CENTRAL_PORTAL_USERNAME"))
    password.set(providers.environmentVariable("CENTRAL_PORTAL_PASSWORD"))
    signingKey.set(providers.environmentVariable("SIGNING_KEY"))
    signingPassword.set(providers.environmentVariable("SIGNING_PASSWORD"))

    pomName.set(libs.versions.jWebGPUName)
    pomDescription.set("WebGPU Java Bindings for wgpu-native and Dawn")
    projectUrl.set("https://github.com/xpenatan/jWebGPU")

    developerId.set("Xpe")
    developerName.set("Natan")

    scmUrl.set("https://github.com/xpenatan/jWebGPU")
    scmConnection.set("scm:git:https://github.com/xpenatan/jWebGPU.git")
    scmDeveloperConnection.set("scm:git:ssh://git@github.com/xpenatan/jWebGPU.git")
}

// The core is a compile-only API. Each runtime ships its own implementation.
fun Project.configureWebGpuHelpers(binding: String) {
    pluginManager.withPlugin("java") {
        extensions.getByType<SourceSetContainer>().named("main") {
            java.srcDir(rootProject.file("webgpu/base/src/main/java"))
            java.srcDir(rootProject.file("webgpu/base/src/$binding/java"))
            if (binding != "web") java.srcDir(rootProject.file("webgpu/base/src/jvm/java"))
        }
        tasks.matching { it.name == "sourcesJar" || it.name == "javadoc" }.configureEach {
            dependsOn(":webgpu:builder:api_generate_sources")
        }
    }
}

project(":webgpu:core").configureWebGpuHelpers("jni")
project(":webgpu:bindings:jni").configureWebGpuHelpers("jni")
project(":webgpu:bindings:ffm").configureWebGpuHelpers("ffm")
project(":webgpu:bindings:web").configureWebGpuHelpers("web")
