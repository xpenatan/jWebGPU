package com.github.xpenatan.webgpu;

import java.nio.ByteBuffer;

final class WGPUBufferAddress {
    private WGPUBufferAddress() {
    }

    static long atPosition(ByteBuffer data) {
        long base = baseAddress(data);
        if (base == 0 && data.capacity() != 0) throw new IllegalArgumentException("No direct buffer address");
        return base + data.position();
    }

    private static native long baseAddress(ByteBuffer data);

}
