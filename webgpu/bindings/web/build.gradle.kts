import buildlogic.configureWasmJar

plugins {
    id("java-library")
}

val moduleName = "webgpu-web"

base {
    archivesName.set(moduleName)
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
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

val nativeRoot = layout.buildDirectory.dir("emscripten/web_wasm/lib").get().asFile
configureWasmJar(
    artifactName = "${moduleName}_wasm",
    files = listOf(nativeRoot.resolve("jWebGPU.js"), nativeRoot.resolve("jWebGPU.wasm"))
)

tasks.named("wasmJar") {
    mustRunAfter(":webgpu:builder:web_release_compile_wasm")
}
