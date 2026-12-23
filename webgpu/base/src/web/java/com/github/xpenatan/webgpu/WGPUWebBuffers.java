package com.github.xpenatan.webgpu;

import com.github.xpenatan.jparser.loader.web.WebBuffers;
import java.nio.ByteBuffer;
import org.teavm.jso.JSBody;
import org.teavm.jso.typedarrays.Uint8Array;

/**
 * Browser transfers with direct TeaVM buffers. Operations synchronously borrow
 * the requested bytes at the current position without advancing the buffer.
 * Call on the owning queue's thread after the web binding has initialized.
 */
public final class WGPUWebBuffers {
    private WGPUWebBuffers() {
    }

    /** Writes a four-byte aligned range to the destination buffer. */
    public static void writeBuffer(WGPUQueue queue, WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        if (offset < 0 || ((size | offset) & 3) != 0) throw new IllegalArgumentException("Unaligned buffer write");
        long address = WebBuffers.address("jWebGPU", data, size, false);
        if (address != 0) {
            queue.writeBuffer(buffer, offset, address, size);
            return;
        }
        writeBufferView((int) queue.native_getAddressLong(), (int) buffer.native_getAddressLong(), offset,
                Uint8Array.fromJavaBuffer(data), data.position(), size);
    }

    /** Writes a texture using the supplied layout relative to the start of the borrowed range. */
    public static void writeTexture(WGPUQueue queue, WGPUTexelCopyTextureInfo texture, ByteBuffer data, int size,
            WGPUTexelCopyBufferLayout layout, WGPUExtent3D extent) {
        long address = WebBuffers.address("jWebGPU", data, size, false);
        if (address != 0) {
            queue.writeTexture(texture, address, size, layout, extent);
            return;
        }
        writeTextureView((int) queue.native_getAddressLong(), (int) texture.native_getAddressLong(),
                Uint8Array.fromJavaBuffer(data), data.position(), size, (int) layout.native_getAddressLong(),
                (int) extent.native_getAddressLong());
    }

    /** Reads a mapped range into writable direct storage without advancing its position. */
    public static void getConstMappedRange(WGPUBuffer buffer, int offset, ByteBuffer data, int size) {
        if (offset < 0 || (offset & 7) != 0 || (size & 3) != 0) {
            throw new IllegalArgumentException("Unaligned mapped range");
        }
        long address = WebBuffers.address("jWebGPU", data, size, true);
        if (address != 0) {
            buffer.getConstMappedRange(offset, size, address);
            return;
        }
        readView((int) buffer.native_getAddressLong(), offset, Uint8Array.fromJavaBuffer(data), data.position(), size);
    }

    @JSBody(params = {"buffer", "offset", "bytes", "position", "size"}, script = """
            globalThis.jpReadyModules.jWebGPU._jWebGPUReadMappedView(buffer, offset, bytes, position, size);
            """)
    private static native void readView(int buffer, int offset, Uint8Array bytes, int position, int size);

    @JSBody(params = {"queue", "buffer", "offset", "bytes", "position", "size"}, script = """
            globalThis.jpReadyModules.jWebGPU._jWebGPUWriteBufferView(queue, buffer, offset, bytes, position, size);
            """)
    private static native void writeBufferView(int queue, int buffer, int offset, Uint8Array bytes, int position, int size);

    @JSBody(params = {"queue", "texture", "bytes", "position", "size", "layout", "extent"}, script = """
            globalThis.jpReadyModules.jWebGPU._jWebGPUWriteTextureView(queue, texture, bytes, position, size, layout, extent);
            """)
    private static native void writeTextureView(int queue, int texture, Uint8Array bytes, int position, int size,
            int layout, int extent);

}
