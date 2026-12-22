plugins {
    alias(libs.plugins.androidApplication)
}

android {
    namespace = "com.github.xpenatan.webgpu.demo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.github.xpenatan.webgpu.demo"
        minSdk = 29
        targetSdk = 36
        versionCode = 6
        versionName = "0.0.6"
    }

    flavorDimensions += "backend"
    productFlavors {
        create("wgpu") {
            dimension = "backend"
        }
        create("dawn") {
            dimension = "backend"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    }
    buildFeatures {
        viewBinding = true
    }
}

val jni = project(":webgpu:bindings:jni")
val classifiers = jni.layout.buildDirectory.dir("classifiers")
val androidJars = jni.tasks.withType<Jar>().matching { it.name.contains("_android_") }

// Respect native builds requested alongside the app without requiring the NDK for every launch.
tasks.configureEach { mustRunAfter(androidJars) }

dependencies {
    implementation(project(":examples:app:core"))
    implementation(project(":examples:backend:android"))
    add("wgpuRuntimeOnly", fileTree(classifiers) { include("android-*-wgpu.jar") })
    add("dawnRuntimeOnly", fileTree(classifiers) { include("android-*-dawn.jar") })
}
