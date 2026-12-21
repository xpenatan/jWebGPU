plugins {
    id("java-library")
}

base.archivesName.set("backend-core")

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

dependencies {
    compileOnlyApi(project(":webgpu:core"))
}
