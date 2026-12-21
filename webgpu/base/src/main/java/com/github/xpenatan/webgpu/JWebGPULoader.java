package com.github.xpenatan.webgpu;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class JWebGPULoader {
    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    private static volatile JWebGPUBackend backend;

    public static void init(OnLoad listener) {
        init(null, listener);
    }

    public static void init(JWebGPUBackend expected, OnLoad listener) {
        JParserLibraryLoader.loadAsync("jWebGPU", () -> {
            try {
                backend = new JWebGPU().isDawnBackend() ? JWebGPUBackend.DAWN : JWebGPUBackend.WGPU;
                if (expected != null && expected != backend) {
                    throw new IllegalStateException("Expected " + expected + " but loaded " + backend);
                }
            } catch (Throwable failure) {
                listener.onLoad(false, failure);
                return;
            }
            listener.onLoad(true, null);
        }, failure -> listener.onLoad(false, failure));
    }

    public static JWebGPUBackend getBackend() {
        return backend;
    }
}
