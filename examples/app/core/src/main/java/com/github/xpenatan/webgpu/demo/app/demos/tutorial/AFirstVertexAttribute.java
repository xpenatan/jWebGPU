package com.github.xpenatan.webgpu.demo.app.demos.tutorial;

import com.github.xpenatan.webgpu.*;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.webgpu.backend.core.graphics.GpuBufferUtils;

public class AFirstVertexAttribute extends HelloTriangle {
    private WGPUBuffer vertexBuffer;
    private int vertexCount;

    @Override
    public void create(WGPUApp wgpu) {
        super.create(wgpu);
        float[] positions = {
                -0.5f, -0.5f, 0.5f, -0.5f, 0.0f, 0.5f,
                -0.55f, -0.5f, -0.05f, 0.5f, -0.55f, 0.5f
        };
        vertexCount = positions.length / 2;
        try(var vertices = GpuBufferUtils.createFloatBuffer(wgpu, positions)) {
            vertexBuffer = GpuBufferUtils.createBuffer(wgpu, positions.length * Float.BYTES,
                    WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.Vertex));
            wgpu.queue.writeBuffer(vertexBuffer, 0, vertices.bytes());
        }
    }

    @Override
    protected void configureVertexInput(WGPUApp wgpu, WGPUVertexState vertex) {
        WGPUVertexBufferLayout vertexBufferLayout = wgpu.api.createWGPUVertexBufferLayout();
        wgpu.defer(vertexBufferLayout::dispose);
        WGPUVertexAttribute positionAttrib = wgpu.api.createWGPUVertexAttribute();
        wgpu.defer(positionAttrib::dispose);
        // == For each attribute, describe its layout, i.e., how to interpret the raw data ==
        // Corresponds to @location(...)
        positionAttrib.setShaderLocation(0);
        // Means vec2f in the shader
        positionAttrib.setFormat(WGPUVertexFormat.Float32x2);
        // Index of the first element
        positionAttrib.setOffset(0);

        WGPUVectorVertexAttribute attributes = wgpu.api.createWGPUVectorVertexAttribute();
        wgpu.defer(attributes::dispose);
        attributes.push_back(positionAttrib);
        vertexBufferLayout.setAttributes(attributes);

        // == Common to attributes from the same buffer ==
        vertexBufferLayout.setArrayStride(2 * Float.BYTES);
        vertexBufferLayout.setStepMode(WGPUVertexStepMode.Vertex);

        WGPUVectorVertexBufferLayout buffers = wgpu.api.createWGPUVectorVertexBufferLayout();
        wgpu.defer(buffers::dispose);
        buffers.push_back(vertexBufferLayout);
        vertex.setBuffers(buffers);
    }

    @Override
    protected void draw(WGPURenderPassEncoder pass) {
        pass.setVertexBuffer(0, vertexBuffer, 0, vertexCount * 2 * Float.BYTES);
        pass.draw(vertexCount, 1, 0, 0);
    }

    @Override
    public void dispose() {
        if(vertexBuffer != null) {
            vertexBuffer.release();
            vertexBuffer.dispose();
            vertexBuffer = null;
        }
        super.dispose();
    }

    @Override
    protected String readShaderSource() {
        return "@vertex\n" +
            "fn vs_main(@location(0) in_vertex_position: vec2f) -> @builtin(position) vec4f {\n" +
            "    return vec4f(in_vertex_position, 0.0, 1.0);\n" +
            "}\n" +
            "\n" +
            "@fragment\n" +
            "fn fs_main() -> @location(0) vec4f {\n" +
            "    return vec4f(0.0, 0.4, 1.0, 1.0);\n" +
            "}";
    }
}
