package com.github.xpenatan.webgpu.backend.core.graphics;

import com.github.xpenatan.webgpu.WGPUBuffer;
import com.github.xpenatan.webgpu.WGPUBufferUsage;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.jparser.api.helper.NativeByteArray;
import com.github.xpenatan.jparser.api.helper.NativeFloatArray;

public class GpuBufferUtils {
    public static WGPUBuffer createBuffer(WGPUApp wgpu, int size, WGPUBufferUsage usage) {
        var descriptor = wgpu.api.createWGPUBufferDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setSize(size);
        descriptor.setUsage(usage);
        var buffer = wgpu.api.createWGPUBuffer();
        wgpu.device.createBuffer(descriptor, buffer);
        return buffer;
    }

    public static NativeFloatArray createFloatBuffer(WGPUApp wgpu, float[] values) {
        var data = wgpu.api.memory().floats(values.length);
        data.copyFrom(values, 0, 0, values.length);
        return data;
    }

    public static NativeByteArray createShortBuffer(WGPUApp wgpu, short[] values) {
        // WebGPU expects little-endian Uint16 indices and four-byte aligned uploads.
        var data = wgpu.api.memory().bytes((values.length * 2 + 3) & ~3);
        for(int i = 0; i < values.length; i++) {
            data.set(2 * i, (byte)values[i]);
            data.set(2 * i + 1, (byte)(values[i] >>> 8));
        }
        return data;
    }
}
