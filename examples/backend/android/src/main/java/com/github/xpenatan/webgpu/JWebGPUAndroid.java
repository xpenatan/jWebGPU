package com.github.xpenatan.webgpu;

import android.view.Surface;

public final class JWebGPUAndroid {
    private JWebGPUAndroid() {}

    public static void setSurface(WGPUAndroidWindow window, Surface surface) {
        if (window.isDisposed()) throw new IllegalStateException("Window is closed");
        window.setWindow(surface == null ? 0 : acquireWindow(surface));
    }

    private static native long acquireWindow(Surface surface);
}
