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

    sourceSets {
        named("wgpu") { jniLibs.directories.add("$rootDir/webgpu/builder/build/staged/wgpu/android") }
        named("dawn") { jniLibs.directories.add("$rootDir/webgpu/builder/build/staged/dawn/android") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(project(":examples:app:core"))
    implementation(project(":examples:backend:android"))
}
