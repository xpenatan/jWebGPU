plugins {
    java
    alias(libs.plugins.teavm)
}

dependencies {
    implementation(project(":examples:app:core"))
    implementation(project(":examples:backend:web"))
}

teavm {
    js {
        mainClass.set("com.github.xpenatan.webgpu.demo.app.Launcher")
        targetFileName.set("app.js")
        entryPointName.set("launch")
    }
}

val web = project(":webgpu:bindings:web")
evaluationDependsOn(web.path)
val wasm = web.tasks.named<Jar>("wasmJar")
val bindings = web.tasks.named<Jar>("jar")
val webDist by tasks.registering(Sync::class) {
    dependsOn("generateJavaScript", wasm, bindings)
    into(layout.buildDirectory.dir("dist"))
    from("src/main/web")
    from(layout.buildDirectory.dir("generated/teavm/js"))
    from(zipTree(wasm.flatMap { it.archiveFile })) {
        include("*.js", "*.wasm")
    }
    from(zipTree(bindings.flatMap { it.archiveFile })) {
        include("META-INF/jparser/web/loaders/wasm/jWebGPU.loader.js")
        eachFile { path = name }
        includeEmptyDirs = false
    }
}

tasks.register<Exec>("run") {
    group = "application"
    dependsOn(webDist)
    commandLine("jwebserver", "-p", "8080", "-d", webDist.get().destinationDir)
}
