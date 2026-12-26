package com.github.xpenatan.webgpu;

import com.github.xpenatan.jparser.api.NativeBuffer;
import com.github.xpenatan.jparser.api.NativeMemory;
import com.github.xpenatan.jparser.api.helper.NativeIntArray;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ReadOnlyBufferException;

/**
 * Reusable native staging for synchronous WebGPU transfers from heap or direct buffers.
 * Create after loading the binding, use on one thread and close before unloading it.
 * Transfers copy whole four-byte words starting at the current buffer position, preserving
 * byte order, position and limit. Storage grows on demand and is retained until close.
 */
public final class WGPUTransferBuffer implements AutoCloseable {
    private final NativeMemory memory;
    private final NativeIntArray words;
    private NativeBuffer.Lease lease;

    /** Uses the loaded binding's allocator. The caller retains ownership of the API. */
    public WGPUTransferBuffer(JWebGPU api) {
        memory = api.memory();
        words = memory.ints(0);
    }

    /** Writes size bytes to a four-byte aligned buffer offset. */
    public void writeBuffer(WGPUQueue queue, WGPUBuffer target, int offset, ByteBuffer data, int size) {
        if (offset < 0 || (offset & 3) != 0) throw new IllegalArgumentException("Invalid buffer offset");
        queue.writeBuffer(target, offset, upload(data, size), size);
    }

    /** Writes size bytes using a texture layout relative to the supplied range. */
    public void writeTexture(WGPUQueue queue, WGPUTexelCopyTextureInfo target, ByteBuffer data, int size,
            WGPUTexelCopyBufferLayout layout, WGPUExtent3D extent) {
        queue.writeTexture(target, upload(data, size), size, layout, extent);
    }

    /** Copies a mapped range starting at an eight-byte aligned offset into writable storage. */
    public void getConstMappedRange(WGPUBuffer buffer, int offset, ByteBuffer output, int size) {
        if (offset < 0 || (offset & 7) != 0) throw new IllegalArgumentException("Invalid mapped offset");
        if (output.isReadOnly()) throw new ReadOnlyBufferException();
        buffer.getConstMappedRange(offset, size, address(output, size));
        int start = output.position();
        boolean reverse = output.order() != ByteOrder.nativeOrder();
        for (int i = 0; i < size; i += 4) {
            int value = words.get(i / 4);
            output.putInt(start + i, reverse ? Integer.reverseBytes(value) : value);
        }
    }

    private long upload(ByteBuffer data, int size) {
        long address = address(data, size);
        int start = data.position();
        boolean reverse = data.order() != ByteOrder.nativeOrder();
        for (int i = 0; i < size; i += 4) {
            int value = data.getInt(start + i);
            words.set(i / 4, reverse ? Integer.reverseBytes(value) : value);
        }
        return address;
    }

    private long address(ByteBuffer data, int size) {
        if (size < 0 || size > data.remaining() || (size & 3) != 0)
            throw new IllegalArgumentException("Invalid four-byte transfer size: " + size);
        int capacity = words.size();
        if (size / 4 > capacity) {
            // A borrowed address must be released before its storage can move.
            if (lease != null) lease.close();
            lease = null;
            words.resize(Math.max(size / 4, Math.min(capacity * 2, Integer.MAX_VALUE / 4)));
        }
        if (lease == null) lease = words.bytes().borrow(memory, true);
        return lease.address();
    }

    /** Releases the retained native storage. Safe to call more than once. */
    @Override
    public void close() {
        if (lease != null) lease.close();
        lease = null;
        words.close();
    }

}
