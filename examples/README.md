# jWebGPU examples

These demos use the bindings built in this checkout. Start with JDK 25 and follow the [native build instructions](../README.md#building-from-source) for the target you want to run. The examples do not require a Maven publish or a second checkout. Rebuild the native target after changing the IDL or C++.

Run commands from the repository root. On Linux and macOS use `./gradlew`.

## Desktop

After building Windows JNI WGPU, try a short run of the Studio scene.

```powershell
.\gradlew.bat :examples:app:desktop:run --args=studio -Pframes=120
```

Omit `-Pframes` to keep the window open. The same launcher supports `-Pbridge=jni` (default) or `-Pbridge=ffm` and `-Pbackend=wgpu` (default) or `-Pbackend=dawn`. Build each combination before running it. For example, on Windows x64 with GLFW and Dawn downloaded, run

```powershell
.\gradlew.bat :webgpu:builder:ffm_windows_x64_dawn
.\gradlew.bat :examples:app:desktop:run -Pbridge=ffm -Pbackend=dawn --args=buffers
```

The `buffers` demo draws a triangle and prints `bufferData = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]` after GPU readback. To inspect the Studio render, use `--args=studio -Pcapture=true -Pframes=120`. Look for the capture message and an 800 x 600 RGBA file under `examples/app/desktop/build/captures/`.

## Android

The [Android backend](backend/android) depends on `:webgpu:bindings:jni` and supplies [JWebGPUAndroid](backend/android/src/main/java/com/github/xpenatan/webgpu/JWebGPUAndroid.java). Each app flavor uses the corresponding `android-<abi>-<backend>.jar` files from `webgpu/bindings/jni/build/classifiers/`.

Build `:webgpu:builder:jni_android_wgpu` or `:webgpu:builder:jni_android_dawn` after downloading that backend for all four ABIs. Connect a device or start an emulator with a supported GPU. Use host GPU acceleration if Dawn rejects the emulator's software Vulkan adapter.

```powershell
.\gradlew.bat :examples:app:android:installWgpuDebug
adb shell am start -n com.github.xpenatan.webgpu.demo/.app.MainAndroid --es demo studio
```

Use `installDawnDebug` for Dawn. The arrows switch demos. The two variants share an application ID.

## Browser

After building `:webgpu:builder:web_wasm_release`, run

```powershell
.\gradlew.bat :examples:app:web:run
```

Open [Studio](http://localhost:8080/) or [the vertex tutorial](http://localhost:8080/?demo=vertex) in a WebGPU browser. Stop the server with Ctrl+C. For deployment, run `:examples:app:web:webDist` for standalone or `:examples:app:web:webDistShared` for a shared Emscripten host. Serve the selected directory (`examples/app/web/build/dist/` or `examples/app/web/build/dist-shared/`) over HTTPS. Both packages use the same Java binding and TeaVM JavaScript application.

For TeaVM Wasm GC run `:examples:app:web:webDistWasm` for standalone or `:examples:app:web:webDistWasmShared` for shared. Serve `examples/app/web/build/dist-wasm/` or `examples/app/web/build/dist-wasm-shared/` respectively. Both run the same game. TeaVM creates the memory and the shared runtime attaches when the Java binding opens. Open `?demo=buffers` to upload bytes 0 through 15, clear the original direct slice and verify the GPU readback in that same slice.

## Demo sources

The default is `studio`. Other names are `triangle`, `vertex`, `buffers`, `cube`, `cone`, `sphere` and `torus`. Use the same name with desktop `--args`, Android's `demo` intent extra or the browser's `?demo=` query.

[Shared demos and registry](app/core/src/main/java/com/github/xpenatan/webgpu/demo/app) use the [shared backend](backend/core/src/main/java/com/github/xpenatan/webgpu/backend/core). The desktop, Android and web modules supply the launchers and platform surfaces. These examples were adapted from [jWebGPU-Examples at 8cfd405](https://github.com/xpenatan/jWebGPU-Examples/tree/8cfd405c4c4770e1f3d7a6fea50b3ff7954b1dbd).
