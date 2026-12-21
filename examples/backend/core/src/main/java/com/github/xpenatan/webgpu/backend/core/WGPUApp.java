package com.github.xpenatan.webgpu.backend.core;

import com.github.xpenatan.webgpu.*;
import java.util.ArrayList;

public class WGPUApp {
    public JWebGPU api;
    public WGPUCallbackMode mode;
    private final ArrayList<Runnable> temporaries = new ArrayList<>();

    /** Descriptors and scratch wrappers are valid until the next update. Release GPU handles separately. */
    public void defer(Runnable dispose) {
        temporaries.add(dispose);
    }

    public int width;
    public int height;
    public WGPUInstance instance;
    public WGPUAdapter adapter;
    public WGPUDevice device;
    public WGPUSurface surface;
    public WGPUQueue queue;

    private InitState initState = InitState.NOT_INITIALIZED;
    private WGPUBackendType[] backends;
    private int attempt;
    private String failure;
    private final StringBuilder failures = new StringBuilder();
    private WGPURequestAdapterCallbackRegistration adapterCallback;
    private WGPURequestDeviceCallbackRegistration deviceCallback;
    private WGPUUncapturedErrorCallbackRegistration errorCallback;
    private boolean adapterPending;
    private boolean devicePending;
    private boolean startupComplete;
    private boolean surfaceStartup;

    public void init() {
        init(WGPUBackendType.Undefined);
    }

    /** Each attempt owns an isolated instance. Undefined uses the loader/browser default. */
    public void init(WGPUBackendType... backends) {
        if(instance != null) throw new IllegalStateException("Dispose the previous WGPU session first");
        if(backends == null || backends.length == 0) throw new IllegalArgumentException("No backends supplied");
        api = new JWebGPU();
        mode = api.getPlatformType() == WGPUPlatformType.WGPU_Web
                ? WGPUCallbackMode.AllowSpontaneous : WGPUCallbackMode.AllowProcessEvents;
        this.backends = backends.clone();
        for(WGPUBackendType backend : this.backends) {
            if(backend == null) throw new IllegalArgumentException("Null backend");
        }
        attempt = 0;
        startupComplete = false;
        surfaceStartup = false;
        failure = null;
        failures.setLength(0);
        startAttempt();
    }

    public WGPUBackendType backendType() { return backends[attempt]; }

    private void startAttempt() {
        System.out.println("WGPU startup attempt: " + backendType());
        WGPUInstanceDescriptor descriptor = api.createWGPUInstanceDescriptor();
        try {
            descriptor.setBackendType(backendType());
            instance = api.createWGPUInstance(descriptor);
        } finally {
            descriptor.dispose();
        }
        if(instance.isValid()) {
            initState = InitState.INSTANCE_VALID;
            requestAdapter();
        }
        else {
            initState = InitState.INSTANCE_NOT_VALID;
            failure = "Instance is unavailable";
        }
    }

    private void requestAdapter() {
        var options = api.createWGPURequestAdapterOptions();
        defer(options::dispose);
        options.setPowerPreference(WGPUPowerPreference.HighPerformance);
        options.setBackendType(backendType());
        adapterPending = true;
        adapter = api.createWGPUAdapter();
        adapterCallback = api.createWGPURequestAdapterCallbackRegistration();
        adapterCallback.setCallback((status, result, message) -> {
            adapterPending = false;
            if(status == WGPURequestAdapterStatus.Success && adapter.takeFrom(result)) {
                initState = InitState.ADAPTER_VALID;
            } else {
                failure = "Adapter " + status + ": " + message;
            }
        });
        instance.requestAdapter(options, mode, adapterCallback);
    }

    protected void configureDeviceDescriptor(WGPUDeviceDescriptor descriptor) { }

    private void requestDevice() {
        var descriptor = api.createWGPUDeviceDescriptor();
        defer(descriptor::dispose);
        descriptor.setLabel("Demo device");
        configureDeviceDescriptor(descriptor);
        devicePending = true;
        device = api.createWGPUDevice();
        deviceCallback = api.createWGPURequestDeviceCallbackRegistration();
        deviceCallback.setCallback((status, result, message) -> {
            devicePending = false;
            if(status == WGPURequestDeviceStatus.Success && device.takeFrom(result)) {
                queue = device.getQueue();
                initState = InitState.DEVICE_VALID;
            } else {
                failure = "Device " + status + ": " + message;
            }
        });
        errorCallback = api.createWGPUUncapturedErrorCallbackRegistration();
        errorCallback.setCallback((errorType, message) -> {
            initState = InitState.ERROR;
            failure = errorType + ": " + message;
            System.err.println(failure);
        });
        adapter.requestDevice(descriptor, mode, deviceCallback, errorCallback);
    }

    /** Call after the first successfully rendered/presented frame. Later errors are not startup retries. */
    public void startupComplete() { startupComplete = true; }

    public void beginSurfaceStartup() { surfaceStartup = true; }

    public void checkStartupErrors() {
        if(failure != null) throw new IllegalStateException(failure);
    }

    /** Call after disposing any partially created example resources, outside a native callback. */
    public void failStartup(String message) {
        if(startupComplete) throw new IllegalStateException(message);
        failure = message != null ? message : "Startup failed";
        surfaceStartup = false;
        initState = InitState.ERROR;
    }

    private void disposeTemporaries() {
        for(int i = temporaries.size() - 1; i >= 0; i--) temporaries.get(i).run();
        temporaries.clear();
    }

    public void update() {
        disposeTemporaries();
        if(backends == null) return;
        if(mode == WGPUCallbackMode.AllowProcessEvents && instance != null && instance.isValid()) {
            instance.processEvents();
        }
        if(adapterCallback != null && !adapterPending) {
            adapterCallback.dispose();
            adapterCallback = null;
        }
        if(deviceCallback != null && !devicePending) {
            deviceCallback.dispose();
            deviceCallback = null;
        }
        if(failure != null && !adapterPending && !devicePending) {
            if(surfaceStartup) checkStartupErrors(); // The platform must dispose example resources before retrying.
            if(failures.length() > 0) failures.append("; ");
            failures.append(backendType()).append(": ").append(failure);
            System.err.println("WGPU startup failed: " + backendType() + ": " + failure);
            if(startupComplete) throw new IllegalStateException(failures.toString());
            releaseAttempt();
            failure = null;
            if(attempt + 1 == backends.length) {
                initState = InitState.INSTANCE_NOT_VALID;
                throw new IllegalStateException("All WGPU startup attempts failed: " + failures);
            }
            attempt++;
            startAttempt();
        } else if(initState == InitState.ADAPTER_VALID && !devicePending) {
            requestDevice();
        }
    }

    /** Detach pending listeners before releasing their native resources. */
    public void dispose() {
        if(backends == null) return;
        disposeTemporaries();
        if(adapterCallback != null) { adapterCallback.dispose(); adapterCallback = null; }
        if(deviceCallback != null) { deviceCallback.dispose(); deviceCallback = null; }
        adapterPending = false;
        devicePending = false;
        releaseAttempt();
        backends = null;
    }

    private void releaseAttempt() {
        if(surface != null) {
            surface.unconfigure();
            surface.release();
            surface.dispose();
            surface = null;
        }
        if(queue != null) {
            queue.release(); // The wrapper belongs to the device.
            queue = null;
            device.destroyHandle();
        }
        if(device != null) { device.release(); device.dispose(); device = null; }
        if(errorCallback != null) { errorCallback.dispose(); errorCallback = null; }
        if(adapter != null) { adapter.release(); adapter.dispose(); adapter = null; }
        if(instance != null) {
            if(instance.isValid()) instance.release();
            instance.dispose();
            instance = null;
        }
        initState = InitState.NOT_INITIALIZED;
        System.out.println("WGPU startup attempt released: " + backendType());
    }

    public boolean isReady() {
        return initState == InitState.DEVICE_VALID;
    }

    private enum InitState {
        NOT_INITIALIZED, INSTANCE_VALID, ADAPTER_VALID, DEVICE_VALID, INSTANCE_NOT_VALID, ERROR
    }
}
