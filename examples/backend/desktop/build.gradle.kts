plugins {
    id("java-library")
}

base.archivesName.set("backend-desktop")

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
}

val lwjglWindowsNatives = "natives-windows"
val lwjglLinuxNatives = "natives-linux"
val lwjglMacNatives = "natives-macos"
val lwjglMacArmNatives = "natives-macos-arm64"

dependencies {
    api(project(":examples:backend:core"))
    implementation(libs.lwjglCore)
    implementation(libs.lwjglGlfw)
    runtimeOnly(variantOf(libs.lwjglCore) { classifier(lwjglWindowsNatives) })
    runtimeOnly(variantOf(libs.lwjglGlfw) { classifier(lwjglWindowsNatives) })
    runtimeOnly(variantOf(libs.lwjglCore) { classifier(lwjglLinuxNatives) })
    runtimeOnly(variantOf(libs.lwjglGlfw) { classifier(lwjglLinuxNatives) })
    runtimeOnly(variantOf(libs.lwjglCore) { classifier(lwjglMacNatives) })
    runtimeOnly(variantOf(libs.lwjglGlfw) { classifier(lwjglMacNatives) })
    runtimeOnly(variantOf(libs.lwjglCore) { classifier(lwjglMacArmNatives) })
    runtimeOnly(variantOf(libs.lwjglGlfw) { classifier(lwjglMacArmNatives) })
}
