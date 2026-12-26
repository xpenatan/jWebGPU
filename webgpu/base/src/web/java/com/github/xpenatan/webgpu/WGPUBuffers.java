package com.github.xpenatan.webgpu;

import java.nio.ByteBuffer;

/** Direct NIO operations using the active browser binding's memory or typed views. */
public final class WGPUBuffers {
    private WGPUBuffers() {
    }

    /** Borrows size bytes at the current position for a synchronous buffer write. */
    public static void writeBuffer(WGPUQueue queue, WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        WGPUWebBuffers.writeBuffer(queue, buffer, offset, data, size);
    }

    /** Borrows size bytes at the current position for a synchronous texture write. */
    public static void writeTexture(WGPUQueue queue, WGPUTexelCopyTextureInfo texture, ByteBuffer data, int size,
            WGPUTexelCopyBufferLayout layout, WGPUExtent3D extent) {
        WGPUWebBuffers.writeTexture(queue, texture, data, size, layout, extent);
    }

    /** Reads a mapped range into writable storage without changing the buffer's position. */
    public static void getConstMappedRange(WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        WGPUWebBuffers.getConstMappedRange(buffer, offset, data, size);
    }

}
