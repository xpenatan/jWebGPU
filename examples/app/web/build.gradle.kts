import com.github.xpenatan.jparser.builder.Builder

plugins {
    alias(libs.plugins.jParser) apply false
    java
    alias(libs.plugins.teavm)
}

val web = project(":webgpu:bindings:web")
evaluationDependsOn(web.path)
val binding = web.tasks.named<Jar>("jar")
val standalone = web.tasks.named<Jar>("web_wasm_jar")
val shared = web.tasks.named<Jar>("web_shared_wasm_jar")

dependencies {
    implementation(project(":examples:app:core"))
    implementation(project(":examples:backend:web"))
}

teavm {
    wasmGC {
        mainClass.set("com.github.xpenatan.webgpu.demo.app.Launcher")
        targetFileName.set("app.wasm")
        copyRuntime.set(true)
    }
    js {
        mainClass.set("com.github.xpenatan.webgpu.demo.app.Launcher")
        targetFileName.set("app.js")
        entryPointName.set("launch")
    }
}

fun webDistribution(name: String, runtime: TaskProvider<Jar>, folder: String) = tasks.register(name) {
    val startup = layout.buildDirectory.file("generated/teavm/js/app.js")
    val output = layout.buildDirectory.dir(folder)
    val html = file("src/main/web/index.html")
    dependsOn("generateJavaScript", binding, runtime)
    inputs.files(binding, runtime, startup, html)
    outputs.dir(output)
    doLast {
        val root = output.get().asFile
        Builder.game(listOf(binding.get().archiveFile.get().asFile))
            .prepareWeb(listOf(runtime.get().archiveFile.get().asFile), root, startup.get().asFile)
        root.resolve("index.html").writeText(html.readText().replace("@runtime@", "app.js")
            .replace("@startup@", "jpLoad().then(() => launch([]))"))
    }
}

val webDist = webDistribution("webDist", standalone, "dist")
val webDistShared = webDistribution("webDistShared", shared, "dist-shared")

fun wasmDistribution(name: String, runtime: TaskProvider<Jar>, folder: String) = tasks.register(name) {
    group = "application"
    description = "Build the TeaVM Wasm GC demos in $folder."
    val generated = layout.buildDirectory.dir("generated/teavm/wasm-gc")
    dependsOn("generateWasmGC", "copyWasmGCRuntime")
    val output = layout.buildDirectory.dir(folder)
    val html = file("src/main/web/index.html")
    inputs.files(binding, runtime, generated, html)
    outputs.dir(output)
    doLast {
        val root = output.get().asFile
        Builder.game(listOf(binding.get().archiveFile.get().asFile))
            .prepareWeb(listOf(runtime.get().archiveFile.get().asFile), root)
        val script = root.resolve("jparser.js")
        val page = html.readText().replace("@runtime@", "app.wasm-runtime.js")
            .replace("@startup@", script.readText().replace("</", "<\\/") +
                "\njpLoad().then(() => TeaVM.wasmGC.load('app.wasm')).then(app => app.exports.main([]))")
        script.delete()
        root.resolve("index.html").writeText(page)
        generated.get().file("app.wasm").asFile.copyTo(root.resolve("app.wasm"))
        generated.get().file("app.wasm-runtime.js").asFile.copyTo(root.resolve("app.wasm-runtime.js"))
    }
}

wasmDistribution("webDistWasm", standalone, "dist-wasm")
wasmDistribution("webDistWasmShared", shared, "dist-wasm-shared")

tasks.register<Exec>("run") {
    group = "application"
    dependsOn(webDist)
    commandLine("jwebserver", "-p", "8080", "-d", layout.buildDirectory.dir("dist").get().asFile)
}
