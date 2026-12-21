plugins {
    alias(libs.plugins.jParser)
}

version = project(":webgpu:core").version
val emdawn = file("../download/build/dawn-natives-web-emdawnwebgpu").invariantSeparatorsPath

jParser {
    shared {
        libName.set("jWebGPU")
        idlRenaming { name -> name.replaceFirstChar { it.lowercaseChar() } }
        packageName.set("com.github.xpenatan.webgpu")
        facadeName.set("JWebGPU")
        mavenGroup.set(libs.versions.jWebGPUGroup)
        apiArtifact.set("webgpu-core")
        idlFile.set(file("src/main/cpp/jWebGPU.idl"))
        nativeHeader.set("jWebGPUBindings.h")
        cppSourcePath("src/main/cpp/custom")
        baseSourceDir.set(file("../base/src/bindings/java"))
        obfuscateBindings(true)
        cmake("-DJWEBGPU_ROOT=${file("..").canonicalFile.invariantSeparatorsPath}")
        cmake("-DCMAKE_BUILD_TYPE=Release", "-DCMAKE_POSITION_INDEPENDENT_CODE=ON")
        android {
            architectures("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            androidNdkToolchain()
            cmake("-G", "Ninja", "-DANDROID_ABI=@ARCH@", "-DANDROID_PLATFORM=android-29")
        }
        web {
            emscriptenToolchain()
            cmake("-G", "Ninja")
        }
    }

    jni("wgpu") {
        cmake("-DBUILD_SHARED_LIBS=ON", "-DJWEBGPU_BACKEND=wgpu")
        windows {}
        linux {}
        macos {}
        android {}
    }

    ffm("wgpu") {
        cmake("-DBUILD_SHARED_LIBS=ON", "-DJWEBGPU_BACKEND=wgpu")
        windows {}
        linux {}
        macos {}
    }

    jni("dawn") {
        cmake("-DBUILD_SHARED_LIBS=ON", "-DJWEBGPU_BACKEND=dawn")
        windows {}
        linux {}
        macos {}
        android {}
    }

    ffm("dawn") {
        cmake("-DBUILD_SHARED_LIBS=ON", "-DJWEBGPU_BACKEND=dawn")
        windows {}
        linux {}
        macos {}
    }

    web("release") {
        primaryArtifact()
        cppFlags("-fexceptions")
        linkerFlags("-fexceptions", "--no-entry")
        linkerFlags("-sMODULARIZE=1", "-sEXPORT_NAME=jp_jWebGPU")
        linkerFlags("-sALLOW_MEMORY_GROWTH=1", "-sALLOW_TABLE_GROWTH=1")
        linkerFlags("-sEXPORTED_RUNTIME_METHODS=HEAP8,UTF8ToString,addFunction,removeFunction")
        linkerFlags("--use-port=$emdawn/emdawnwebgpu.port.py")
        linkerFlags("--closure-args=--externs=$emdawn/webgpu/src/webgpu-externs.js")
    }
}

// Keep host outputs separate when CI merges installations from several runners.
val nativeTask = Regex("(jni|ffm)_(windows_x64|linux_x64|macos_x64|macos_arm64|android)_(wgpu|dawn)")
tasks.configureEach {
    val (bridge, platform, backend) = nativeTask.matchEntire(name)?.destructured ?: return@configureEach
    val installed = layout.buildDirectory.dir("jParser/${bridge}_$backend").get().asFile
    val staged = layout.buildDirectory.dir("staged/$backend").get().asFile
    doLast {
        if (platform == "android") {
            fun stageAndroid(abi: String) {
                installed.resolve("android-$abi-shared/lib/libjWebGPU.so")
                    .copyTo(staged.resolve("android/$abi/libjWebGPU.so"), overwrite = true)
            }
            stageAndroid("arm64-v8a")
            stageAndroid("armeabi-v7a")
            stageAndroid("x86")
            stageAndroid("x86_64")
        } else {
            val binary = when (platform) {
                "windows_x64" -> "bin/jWebGPU.dll"
                "linux_x64" -> "lib/libjWebGPU.so"
                else -> "lib/libjWebGPU.dylib"
            }
            val source = installed.resolve("shared/$binary")
            val folder = platform.replace("macos_", "mac_")
            source.copyTo(staged.resolve("$folder/$bridge/${source.name}"), overwrite = true)
        }
    }
}
