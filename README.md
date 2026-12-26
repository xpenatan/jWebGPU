# jWebGPU

![Build](https://github.com/xpenatan/jWebGPU/actions/workflows/snapshot.yml/badge.svg)
[![Maven Central Version](https://img.shields.io/maven-central/v/com.github.xpenatan.jWebGPU/webgpu-core)](https://central.sonatype.com/namespace/com.github.xpenatan.jWebGPU)
[![Snapshot](https://img.shields.io/badge/snapshot-commit--SNAPSHOT-red)](https://central.sonatype.com/service/rest/repository/browse/maven-snapshots/com/github/xpenatan/jWebGPU/)

Java bindings for WebGPU on desktop (JNI and FFM), Android (JNI) and the browser (TeaVM).

`master` uses jParser 2.0. The [jparser-1.x branch](https://github.com/xpenatan/jWebGPU/tree/jparser-1.x) preserves the previous API and TeaVM C artifacts.

<img width="790" height="592" alt="jWebGPU Studio demo" src="https://github.com/user-attachments/assets/21317836-0c92-4457-9354-22b494cfc438" />

## Get started

[Run the examples](examples/README.md) against the bindings in this checkout. See [Moving to jParser 2.0](#moving-to-jparser-20) for the new API.

- **Try it:** [browser demo](https://xpenatan.github.io/jWebGPU/index.html?demo=studio) or [Android app](https://play.google.com/store/apps/details?id=com.github.xpenatan.webgpu.demo).

## Add to your project

Use Java 17 or later for core, JNI and web. FFM requires Java 25. For snapshots, copy the version from the summary of a successful [Build Snapshot](https://github.com/xpenatan/jWebGPU/actions/workflows/snapshot.yml) run. It uses the first seven characters of the triggering commit followed by `-SNAPSHOT`. Replace the example below with that version and use it for all jWebGPU dependencies.

```kotlin
repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}

val jWebGPUVersion = "abcdef1-SNAPSHOT"
```

The four artifacts are `webgpu-core`, `webgpu-jni`, `webgpu-ffm` and `webgpu-web`. Native libraries and browser files are classifier JARs. These coordinates require a snapshot built with this layout. Snapshot `a0862c2-SNAPSHOT` and earlier versions use the [previous coordinates](https://github.com/xpenatan/jWebGPU/blob/a0862c2/README.md#add-to-your-project).

### Shared core module

For code shared between platforms, add `include(":core")` to `settings.gradle.kts`. In `core/build.gradle.kts`, use the repositories and version above with:

```kotlin
plugins {
    `java-library`
}

dependencies {
    compileOnlyApi("com.github.xpenatan.jWebGPU:webgpu-core:$jWebGPUVersion")
}
```

In each platform module, add the shared project alongside its platform dependencies below:

```kotlin
dependencies {
    implementation(project(":core"))
}
```

`compileOnlyApi` exposes the shared API for compilation without packaging its stubs as the native runtime. Each platform supplies its implementation; jParser dependencies are transitive.

### Desktop JNI

```kotlin
dependencies {
    implementation("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion:windows-x86_64-wgpu")
}
```

Use `webgpu-jni` for both desktop and Android. The old `webgpu-desktop-jni` forwarding POM is retired.

### Desktop FFM

Requires JDK 25.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jWebGPU:webgpu-ffm:$jWebGPUVersion")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-ffm:$jWebGPUVersion:windows-x86_64-wgpu")
}
```

Choose one native backend per process. WGPU and Dawn both supply the same logical library, `jWebGPU`. For Dawn replace the final `-wgpu` with `-dawn`. Add a `runtimeOnly` dependency for each supported desktop platform. Both bindings offer `windows-x86_64`, `linux-x86_64`, `macos-x86_64` and `macos-aarch64`.

For JNI/FFM, run with `--enable-native-access=ALL-UNNAMED`. Initialize through `JWebGPULoader.init(...)` before using WebGPU. Do not add `webgpu-core` to the runtime classpath; jParser dependencies are transitive.

### Android

Add `google()` to the repositories and set `minSdk = 29` or later.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion:android-arm64-v8a-wgpu")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion:android-armeabi-v7a-wgpu")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion:android-x86-wgpu")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-jni:$jWebGPUVersion:android-x86_64-wgpu")
}
```

Keep only the ABIs you ship. For Dawn replace the final `-wgpu` with `-dawn` on every classifier. The Android Gradle plugin packages the native libraries directly from the JARs.

**Android migration.** The Android backend now owns the surface bridge. If you use `JWebGPUAndroid.setSurface`, copy [JWebGPUAndroid.java](examples/backend/android/src/main/java/com/github/xpenatan/webgpu/JWebGPUAndroid.java) into your Android source set once. Keep the package, class name and native method name intact, including in minified builds. Attach the surface with `JWebGPUAndroid.setSurface(window, surface)`. After releasing the WebGPU surface, detach with `JWebGPUAndroid.setSurface(window, null)` and dispose the window. See [AndroidApplication](examples/backend/android/src/main/java/com/github/xpenatan/webgpu/backend/android/AndroidApplication.java).

### Browser WebGPU

Use Java 17+ and a TeaVM application.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jWebGPU:webgpu-web:$jWebGPUVersion")
    runtimeOnly("com.github.xpenatan.jWebGPU:webgpu-web:$jWebGPUVersion:wasm-standalone")
}
```

Use one runtime per application. The default standalone runtime owns a private heap. Select `wasm-shared` instead to share the application’s memory with compatible Emscripten side modules. Only one module can host them. The binding includes the metadata gdx-teavm needs for asynchronous initialization without a jParser plugin or custom launcher.

The [direct buffer API](#direct-bytebuffers) uses the original Wasm offset with shared memory and a typed view with standalone memory. Existing browser callers can also use [WGPUWebBuffers](webgpu/base/src/web/java/com/github/xpenatan/webgpu/WGPUWebBuffers.java). See the [browser examples](examples/README.md).

For a local Gradle composite, substitute `com.github.xpenatan.jWebGPU:webgpu-web` with `:webgpu:bindings:web` inside `includeBuild`. Keep the classifier selectors. The same dependencies work with the local project, and gdx-teavm discovers the selected native resources from the JAR.

The [web example](examples/app/web/build.gradle.kts) packages the application and its loaders together. Serve the entire distribution over localhost or HTTPS. Give each deployment its own versioned directory to keep cached files together.

## Moving to jParser 2.0

Use the generated facade after loading. The overload `init(JWebGPUBackend.DAWN, listener)` also checks the packaged backend.

```java
JWebGPULoader.init((success, failure) -> {
    if (!success) throw new IllegalStateException(failure);
    JWebGPU gpu = new JWebGPU();
    WGPUInstance instance = gpu.createWGPUInstance();
    try {
        if (!instance.isValid()) throw new IllegalStateException("WebGPU unavailable");
        instance.release();
    } finally {
        instance.dispose();
    }
});
```

Use `gpu.createWGPU�()` for owned wrappers. `dispose()` frees the wrapper. `close()` is an alias. Generated bindings report invalid handles and native call failures with `JParserException`. For a WebGPU handle, call `release()` once before closing it. Use `destroyHandle()` for explicit GPU destruction when required. Creation methods such as `device.createBuffer(descriptor, buffer)` fill caller-owned outputs. Keep descriptors and any referenced data alive through the native call. Nested views such as `descriptor.getSize()` borrow the parent.

Each outstanding request needs its own registration. Keep the instance, registration and output alive until completion. For example, an application can retain these as fields.

```java
WGPUAdapter adapter = gpu.createWGPUAdapter();
WGPURequestAdapterCallbackRegistration request = gpu.createWGPURequestAdapterCallbackRegistration();
request.setCallback((status, borrowed, message) -> {
    if (status == WGPURequestAdapterStatus.Success && adapter.takeFrom(borrowed)) {
        // Signal the application that it can use adapter after this callback.
    }
});
instance.requestAdapter(options, WGPUCallbackMode.AllowProcessEvents, request);
```

Pump `instance.processEvents()` on desktop for this mode. On web use `AllowSpontaneous` and return to the browser event loop. Close the registration outside the callback after completion, failure or cancellation. A late result with no listener is released. Use `takeFrom` on an empty adapter, device or pipeline before the callback returns. Copy any compilation information you need during the callback. Keep device-lost and uncaptured-error registrations until the device and its children have been released. WGPU 29 reports `InternalError` for asynchronous pipeline creation and `CallbackCancelled` for compilation info. Use Dawn for those operations.

After loading the backend, pass combined flags directly to the binding with `descriptor.setUsage(WGPUBufferUsage.MapRead.or(WGPUBufferUsage.CopyDst))`. Check a returned flag with `buffer.getUsage().contains(WGPUBufferUsage.MapRead)`.

Each enum type shares one temporary `CUSTOM` value across all threads. Consume the result of `or()`, `and()`, or an unknown native value immediately. Save `getValue()` if you need the integer later. Concurrent callers must synchronize the whole operation, including the binding call.

The generated queue writes, encoder immediates and mapped readback accept `NativeBuffer`. Offsets and slice lengths are bytes.

```java
try (var data = gpu.memory().ints(4)) {
    data.set(1, 42);
    queue.writeBuffer(buffer, 0, data.bytes().slice(4, 4).asReadOnly());
}
```

Keep the allocation open through each call. After a successful read mapping, pass a writable slice to `buffer.getConstMappedRange(offset, destination)`. Stop using mapped views before unmapping or destroying the buffer.

### Direct ByteBuffers

Use `WGPUBuffers` on JNI, FFM and web when the data already lives in a direct `ByteBuffer`. Each call borrows the requested bytes starting at the current position. It leaves the position and limit unchanged. Keep the backing memory alive and accessible on the calling thread until the call returns.

```java
WGPUBuffers.writeBuffer(queue, buffer, 0, vertices, vertices.remaining());
WGPUBuffers.writeTexture(queue, destination, pixels, pixels.remaining(), layout, extent);
// After mapping the readback buffer successfully
WGPUBuffers.getConstMappedRange(readback, 0, output, output.remaining());
```

Uploads accept read-only views. Mapped reads require a writable destination. The binding uses the original memory without an intermediate allocation or copy. WebGPU still transfers the data to the GPU, and a mapped read copies the result into the destination.

## Building from source

### 1. Install tools and generate bindings

Use **JDK 25** with `JAVA_HOME` set and CMake 3.20 or newer. Android and web also require Ninja on PATH. Install the tools for the target you want to build:

| Target | Required tools |
| --- | --- |
| Windows x64 | Visual Studio C++ Build Tools and Windows SDK; use an x64 Developer terminal |
| Linux x64 | GCC/G++ and binutils (`build-essential` on Ubuntu/Debian) |
| macOS x64 / arm64 | Xcode Command Line Tools (`xcode-select --install`) |
| Android | Android SDK 36 and NDK r27; set `ANDROID_HOME` and `ANDROID_NDK_HOME` to their installed directories |
| Browser | Emscripten SDK 6.0.3; activate it and load `./emsdk_env.ps1` in PowerShell, `emsdk_env.bat` in cmd, or `source ./emsdk_env.sh` on Linux/macOS so `EMSDK` is set |

The Android NDK and Emscripten versions above match the [build workflow](.github/workflows/build_and_upload.yml). Build desktop natives on their corresponding OS; Android CI uses Linux, and web CI uses Linux with Emscripten.

```sh
git clone https://github.com/xpenatan/jWebGPU.git
cd jWebGPU
```

Run from this checkout. Commands below use the Windows wrapper; on Linux/macOS use `./gradlew` instead of `.\gradlew.bat` and run `chmod +x gradlew` if needed.

```powershell
.\gradlew.bat :webgpu:builder:api_generate_sources
```

On a fresh checkout, the generation task above creates the Java API in `webgpu/core` and the JNI, FFM and web implementations in `webgpu/bindings/{jni,ffm,web}`. Compilation also runs generation automatically. Git ignores these generated Java sources.

The JNI binding packages desktop and Android native classifier JARs. Desktop builds need no Android SDK. Only the example Android backend imports `android.view.Surface`.

Gradle and IDE sync use the published jParser snapshot pinned in `gradle/libs.versions.toml`. To develop against a local checkout, pass `-PuseLocalJParser=true`. This uses `../jParser` unless you also specify `-PjParserPath=...`.

### 2. Download and build your target

Run the downloads before the native build; build tasks do not download dependencies automatically. The desktop and Android commands below select **WGPU**. For **Dawn**, use the same commands with `_wgpu` replaced by `_dawn`. Build either backend or repeat for both.

For every desktop target, download the shared GLFW headers first. Despite its name, this task supplies the headers for Windows, Linux and macOS:

```powershell
.\gradlew.bat :webgpu:download:webgpu_download_glfw_windows
```

Each desktop block builds JNI and FFM. Omit the tasks for bridges you do not need.

**Windows x64**

```powershell
.\gradlew.bat :webgpu:download:webgpu_download_windows_x86_64_wgpu
.\gradlew.bat :webgpu:builder:jni_windows_x64_wgpu :webgpu:builder:ffm_windows_x64_wgpu
```

**Linux x64**

```sh
./gradlew :webgpu:download:webgpu_download_linux_x86_64_wgpu
./gradlew :webgpu:builder:jni_linux_x64_wgpu :webgpu:builder:ffm_linux_x64_wgpu
```

**macOS Intel (x64)**

```sh
./gradlew :webgpu:download:webgpu_download_macos_x86_64_wgpu
./gradlew :webgpu:builder:jni_macos_x64_wgpu :webgpu:builder:ffm_macos_x64_wgpu
```

**macOS Apple Silicon (arm64)**

```sh
./gradlew :webgpu:download:webgpu_download_macos_aarch64_wgpu
./gradlew :webgpu:builder:jni_macos_arm64_wgpu :webgpu:builder:ffm_macos_arm64_wgpu
```

**Android JNI** � download all four ABIs before building the native libraries:

```powershell
.\gradlew.bat :webgpu:download:webgpu_download_android_i686_wgpu :webgpu:download:webgpu_download_android_x86_64_wgpu
.\gradlew.bat :webgpu:download:webgpu_download_android_armv7_wgpu :webgpu:download:webgpu_download_android_aarch64_wgpu
.\gradlew.bat :webgpu:builder:jni_android_wgpu
```

**Browser WebGPU** � uses Emdawnwebgpu, without a WGPU/Dawn variant switch:

```powershell
.\gradlew.bat :webgpu:download:webgpu_download_emdawnwebgpu
.\gradlew.bat :webgpu:builder:web_wasm_release
.\gradlew.bat :webgpu:builder:web_wasm_shared
```

### 3. Use the build

The builder tasks create classifier JARs in `webgpu/bindings/<binding>/build/classifiers/`. Rebuild the matching targets after changing the IDL or C++. CI collects the JARs from each runner before publishing the four modules.

After building the matching native target, run a demo directly from this checkout.

```powershell
.\gradlew.bat :examples:app:desktop:run --args=studio
```

See [examples](examples/README.md) for FFM, Dawn, Android, browser and frame capture options.

For LibGDX integration, see [gdx-webgpu](https://github.com/MonstrousSoftware/gdx-webgpu).

[Apache License 2.0](LICENSE) � [Sponsor](https://github.com/sponsors/xpenatan)
