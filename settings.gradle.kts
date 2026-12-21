pluginManagement {
    repositories {
        google()
        maven { url = uri("https://central.sonatype.com/repository/maven-snapshots/") }
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "jWebGPU"

include(":webgpu:download") // Module to download native dependencies

include(":webgpu:builder")
include(":webgpu:base")
include(":webgpu:core")
include(":webgpu:bindings:jni")
include(":webgpu:bindings:ffm")
include(":webgpu:bindings:web")

include(":examples:backend:core")
include(":examples:backend:desktop")
include(":examples:backend:android")
include(":examples:backend:web")
include(":examples:app:core")
include(":examples:app:desktop")
include(":examples:app:android")
include(":examples:app:web")

if (providers.gradleProperty("useLocalJParser").orNull.toBoolean()) {
    val jParserCheckout = file(providers.gradleProperty("jParserPath").getOrElse("../jParser"))
    require(jParserCheckout.resolve("settings.gradle.kts").isFile) { "Missing jParser checkout at $jParserCheckout" }
    includeBuild(jParserCheckout) {
        dependencySubstitution {
            val group = "com.github.xpenatan.jParser"
            substitute(module("$group:$group.gradle.plugin")).using(project(":gradle-plugin"))
            substitute(module("$group:api-core")).using(project(":jParser:api:api-core"))
            substitute(module("$group:loader-core")).using(project(":jParser:loader:loader-core"))
            substitute(module("$group:loader-web")).using(project(":jParser:loader:loader-web"))
            substitute(module("$group:jvm")).using(project(":jParser:runtime:core"))
        }
    }
}
