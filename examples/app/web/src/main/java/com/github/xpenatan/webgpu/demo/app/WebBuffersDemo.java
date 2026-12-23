package com.github.xpenatan.webgpu.demo.app;

import com.github.xpenatan.webgpu.WGPUWebBuffers;
import com.github.xpenatan.webgpu.WGPUBuffer;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.webgpu.demo.app.demos.tutorial.PlayingWithBuffers;
import java.nio.ByteBuffer;

/** Upload and read back the same positioned slice through the browser binding. */
final class WebBuffersDemo extends PlayingWithBuffers {
    private final ByteBuffer owner = ByteBuffer.allocateDirect(SIZE + 12);
    private final ByteBuffer data = owner.position(3).slice().position(5).limit(5 + SIZE);

    @Override
    protected void upload(WGPUApp wgpu, WGPUBuffer source) {
        owner.put(7, (byte) 91).put(8 + SIZE, (byte) 92);
        for (int i = 0; i < SIZE; i++) data.put(5 + i, (byte) i);
        WGPUWebBuffers.writeBuffer(wgpu.queue, source, 0, data.asReadOnlyBuffer(), SIZE);
        for (int i = 0; i < SIZE; i++) data.put(5 + i, (byte) -1);
    }

    @Override
    protected void verify(WGPUApp wgpu, WGPUBuffer buffer) {
        WGPUWebBuffers.getConstMappedRange(buffer, 0, data, SIZE);
        if (data.position() != 5 || data.limit() != 5 + SIZE || owner.get(7) != 91 || owner.get(8 + SIZE) != 92) {
            throw new AssertionError("Direct buffer bounds changed");
        }
        StringBuilder values = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            if (data.get(5 + i) != i) throw new AssertionError("Wrong mapped byte at " + i);
            if (i > 0) values.append(", ");
            values.append(data.get(5 + i));
        }
        System.out.println("bufferData = [" + values + "]");
    }

}
