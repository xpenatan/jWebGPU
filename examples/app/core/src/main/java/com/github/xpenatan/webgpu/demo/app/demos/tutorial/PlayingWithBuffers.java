package com.github.xpenatan.webgpu.demo.app.demos.tutorial;

import com.github.xpenatan.webgpu.*;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.webgpu.backend.core.graphics.GpuBufferUtils;

public class PlayingWithBuffers extends HelloTriangle {
    protected static final int SIZE = 16;
    private WGPUBuffer readback;
    private WGPUBufferMapCallbackRegistration callback;

    @Override
    public void create(WGPUApp wgpu) {
        super.create(wgpu);
        var source = GpuBufferUtils.createBuffer(wgpu, SIZE, WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.CopySrc));
        readback = GpuBufferUtils.createBuffer(wgpu, SIZE, WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.MapRead));
        upload(wgpu, source);

        var encoder = wgpu.api.createWGPUCommandEncoder();
        wgpu.defer(encoder::dispose);
        var command = wgpu.api.createWGPUCommandBuffer();
        wgpu.defer(command::dispose);
        var encoderDesc = wgpu.api.createWGPUCommandEncoderDescriptor();
        wgpu.defer(encoderDesc::dispose);
        wgpu.device.createCommandEncoder(encoderDesc, encoder);
        encoder.copyBufferToBuffer(source, 0, readback, 0, SIZE);
        var commandDesc = wgpu.api.createWGPUCommandBufferDescriptor();
        wgpu.defer(commandDesc::dispose);
        encoder.finish(commandDesc, command);
        encoder.release();
        wgpu.queue.submit(command);
        command.release();
        source.release();
        source.dispose();

        callback = wgpu.api.createWGPUBufferMapCallbackRegistration();
        callback.setCallback((status, message) -> {
            if(status != WGPUMapAsyncStatus.Success) {
                System.err.println("Buffer map failed: " + message);
                return;
            }
            try {
                verify(wgpu, readback);
            } finally {
                readback.unmap();
            }
        });
        readback.mapAsync(WGPUMapMode.Read, 0, SIZE, wgpu.mode, callback).dispose();
    }

    protected void upload(WGPUApp wgpu, WGPUBuffer source) {
        try(var numbers = wgpu.api.memory().bytes(SIZE)) {
            for(int i = 0; i < SIZE; i++) numbers.set(i, (byte)i);
            wgpu.queue.writeBuffer(source, 0, numbers.bytes());
        }
    }

    protected void verify(WGPUApp wgpu, WGPUBuffer buffer) {
        try(var bytes = wgpu.api.memory().bytes(SIZE)) {
            buffer.getConstMappedRange(0, bytes.bytes());
            StringBuilder values = new StringBuilder();
            for(int i = 0; i < SIZE; i++) {
                if(i > 0) values.append(", ");
                values.append(bytes.get(i));
            }
            System.out.println("bufferData = [" + values + "]");
        }
    }

    @Override
    public void dispose() {
        if(callback != null) { callback.dispose(); callback = null; }
        if(readback != null) {
            readback.release();
            readback.dispose();
            readback = null;
        }
        super.dispose();
    }
}
