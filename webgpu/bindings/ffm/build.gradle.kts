import buildlogic.publishBinding

plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    withJavadocJar()
    withSourcesJar()
}

publishBinding("webgpu-ffm")
