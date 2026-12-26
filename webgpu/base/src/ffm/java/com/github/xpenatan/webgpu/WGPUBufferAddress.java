package com.github.xpenatan.webgpu;

import java.lang.foreign.MemorySegment;
import java.nio.ByteBuffer;

final class WGPUBufferAddress {
    private WGPUBufferAddress() {
    }

    static long atPosition(ByteBuffer data) {
        MemorySegment range = MemorySegment.ofBuffer(data);
        if (!range.scope().isAlive() || !range.isAccessibleBy(Thread.currentThread())) {
            throw new IllegalStateException("Inaccessible direct buffer");
        }
        return range.address();
    }

}
