import buildlogic.publishBinding

plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    withJavadocJar()
    withSourcesJar()
}

sourceSets.main { java.srcDir(rootProject.file("webgpu/base/src/web/java")) }

dependencies {
    compileOnly(libs.teavmJso)
}

publishBinding("webgpu-web")

// CI keeps short names on disk. Gradle matches the module name and gdx-teavm reads each JAR's marker.
tasks.withType<Jar>().configureEach {
    if (name.endsWith("_jar")) {
        archiveBaseName.set(base.archivesName)
        from("src/wasm/resources")
    }
}
