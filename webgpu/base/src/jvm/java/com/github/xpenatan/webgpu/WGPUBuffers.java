package com.github.xpenatan.webgpu;

import java.lang.ref.Reference;
import java.nio.ByteBuffer;

/**
 * Synchronous WebGPU operations on direct buffers. Each call borrows the requested
 * bytes at the current position and leaves the position and limit unchanged.
 * Use on the queue's thread after loading the binding. Keep any backing arena open
 * through the call. No address is retained.
 */
public final class WGPUBuffers {
    private WGPUBuffers() {
    }

    /** Writes a four-byte aligned range to the destination buffer. */
    public static void writeBuffer(WGPUQueue queue, WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        if (offset < 0 || ((size | offset) & 3) != 0) throw new IllegalArgumentException("Unaligned buffer write");
        try {
            queue.writeBuffer(buffer, offset, address(data, size), size);
        } finally {
            Reference.reachabilityFence(data);
        }
    }

    /** Writes a texture using a layout relative to the start of the borrowed range. */
    public static void writeTexture(WGPUQueue queue, WGPUTexelCopyTextureInfo texture, ByteBuffer data, int size,
            WGPUTexelCopyBufferLayout layout, WGPUExtent3D extent) {
        try {
            queue.writeTexture(texture, address(data, size), size, layout, extent);
        } finally {
            Reference.reachabilityFence(data);
        }
    }

    /** Reads a mapped range directly into writable storage, starting at its current position. */
    public static void getConstMappedRange(WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        if (offset < 0 || (offset & 7) != 0 || (size & 3) != 0) {
            throw new IllegalArgumentException("Unaligned mapped range");
        }
        if (data.isReadOnly()) throw new IllegalArgumentException("Read-only destination buffer");
        try {
            buffer.getConstMappedRange(offset, size, address(data, size));
        } finally {
            Reference.reachabilityFence(data);
        }
    }

    private static long address(ByteBuffer data, int size) {
        if (!data.isDirect() || size < 0 || size > data.remaining()) {
            throw new IllegalArgumentException("Invalid direct buffer range");
        }
        return WGPUBufferAddress.atPosition(data);
    }

}
