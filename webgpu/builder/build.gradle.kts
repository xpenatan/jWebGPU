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
            cppFlags("-fexceptions", "-mreference-types")
            linkerFlags("-fexceptions", "-mreference-types", "--no-entry")
            linkerFlags("-sMODULARIZE=1", "-sEXPORT_NAME=jp_jWebGPU")
            linkerFlags("-sALLOW_MEMORY_GROWTH=1", "-sALLOW_TABLE_GROWTH=1")
            linkerFlags("--use-port=$emdawn/emdawnwebgpu.port.py")
            linkerFlags("--closure-args=--externs=$emdawn/webgpu/src/webgpu-externs.js")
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
        linkerFlags("-sEXPORTED_RUNTIME_METHODS=HEAP8,UTF8ToString,addFunction,removeFunction")
    }

    // Emdawn's JS imports and native system libraries must be linked into the main.
    web("shared") {
        linkerFlags("-sMAIN_MODULE=1")
        linkerFlags("-sEXPORTED_RUNTIME_METHODS=HEAP8,UTF8ToString,addFunction,removeFunction,loadDynamicLibrary")
    }
}
