package com.github.xpenatan.webgpu.demo.app.demos.mesh;

import com.github.xpenatan.webgpu.WGPUAddressMode;
import com.github.xpenatan.webgpu.WGPUBlendFactor;
import com.github.xpenatan.webgpu.WGPUBlendOperation;
import com.github.xpenatan.webgpu.WGPUBlendState;
import com.github.xpenatan.webgpu.WGPUBuffer;
import com.github.xpenatan.webgpu.WGPUBufferBindingLayout;
import com.github.xpenatan.webgpu.WGPUBufferBindingType;
import com.github.xpenatan.webgpu.WGPUBufferUsage;
import com.github.xpenatan.webgpu.WGPUBindGroup;
import com.github.xpenatan.webgpu.WGPUBindGroupDescriptor;
import com.github.xpenatan.webgpu.WGPUBindGroupEntry;
import com.github.xpenatan.webgpu.WGPUBindGroupLayout;
import com.github.xpenatan.webgpu.WGPUBindGroupLayoutDescriptor;
import com.github.xpenatan.webgpu.WGPUBindGroupLayoutEntry;
import com.github.xpenatan.webgpu.WGPUColorTargetState;
import com.github.xpenatan.webgpu.WGPUColorWriteMask;
import com.github.xpenatan.webgpu.WGPUCompareFunction;
import com.github.xpenatan.webgpu.WGPUCullMode;
import com.github.xpenatan.webgpu.WGPUCommandBuffer;
import com.github.xpenatan.webgpu.WGPUCommandBufferDescriptor;
import com.github.xpenatan.webgpu.WGPUCommandEncoder;
import com.github.xpenatan.webgpu.WGPUCommandEncoderDescriptor;
import com.github.xpenatan.webgpu.WGPUDepthStencilState;
import com.github.xpenatan.webgpu.WGPUFilterMode;
import com.github.xpenatan.webgpu.WGPUFragmentState;
import com.github.xpenatan.webgpu.WGPUFrontFace;
import com.github.xpenatan.webgpu.WGPUIndexFormat;
import com.github.xpenatan.webgpu.WGPULoadOp;
import com.github.xpenatan.webgpu.WGPUMipmapFilterMode;
import com.github.xpenatan.webgpu.WGPUOptionalBool;
import com.github.xpenatan.webgpu.WGPUPipelineLayout;
import com.github.xpenatan.webgpu.WGPUPipelineLayoutDescriptor;
import com.github.xpenatan.webgpu.WGPUPrimitiveTopology;
import com.github.xpenatan.webgpu.WGPURenderPassColorAttachment;
import com.github.xpenatan.webgpu.WGPURenderPassDepthStencilAttachment;
import com.github.xpenatan.webgpu.WGPURenderPassDescriptor;
import com.github.xpenatan.webgpu.WGPURenderPassEncoder;
import com.github.xpenatan.webgpu.WGPURenderPipeline;
import com.github.xpenatan.webgpu.WGPURenderPipelineDescriptor;
import com.github.xpenatan.webgpu.WGPUShaderModule;
import com.github.xpenatan.webgpu.WGPUShaderModuleDescriptor;
import com.github.xpenatan.webgpu.WGPUShaderSourceWGSL;
import com.github.xpenatan.webgpu.WGPUShaderStage;
import com.github.xpenatan.webgpu.WGPUSType;
import com.github.xpenatan.webgpu.WGPUSampler;
import com.github.xpenatan.webgpu.WGPUSamplerBindingLayout;
import com.github.xpenatan.webgpu.WGPUSamplerBindingType;
import com.github.xpenatan.webgpu.WGPUSamplerDescriptor;
import com.github.xpenatan.webgpu.WGPUStoreOp;
import com.github.xpenatan.webgpu.WGPUTexture;
import com.github.xpenatan.webgpu.WGPUTextureAspect;
import com.github.xpenatan.webgpu.WGPUTextureBindingLayout;
import com.github.xpenatan.webgpu.WGPUTextureDescriptor;
import com.github.xpenatan.webgpu.WGPUTextureDimension;
import com.github.xpenatan.webgpu.WGPUTextureFormat;
import com.github.xpenatan.webgpu.WGPUTextureSampleType;
import com.github.xpenatan.webgpu.WGPUTextureUsage;
import com.github.xpenatan.webgpu.WGPUTextureView;
import com.github.xpenatan.webgpu.WGPUTextureViewDescriptor;
import com.github.xpenatan.webgpu.WGPUTextureViewDimension;
import com.github.xpenatan.webgpu.WGPUVectorBindGroupEntry;
import com.github.xpenatan.webgpu.WGPUVectorBindGroupLayout;
import com.github.xpenatan.webgpu.WGPUVectorBindGroupLayoutEntry;
import com.github.xpenatan.webgpu.WGPUVectorColorTargetState;
import com.github.xpenatan.webgpu.WGPUVectorCommandBuffer;
import com.github.xpenatan.webgpu.WGPUVectorRenderPassColorAttachment;
import com.github.xpenatan.webgpu.WGPUVectorVertexAttribute;
import com.github.xpenatan.webgpu.WGPUVectorVertexBufferLayout;
import com.github.xpenatan.webgpu.WGPUVertexAttribute;
import com.github.xpenatan.webgpu.WGPUVertexBufferLayout;
import com.github.xpenatan.webgpu.WGPUVertexFormat;
import com.github.xpenatan.webgpu.WGPUVertexStepMode;
import com.github.xpenatan.webgpu.backend.core.ApplicationListener;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.webgpu.backend.core.graphics.DepthTextureTarget;
import com.github.xpenatan.webgpu.backend.core.graphics.GpuBufferUtils;
import com.github.xpenatan.jparser.api.helper.NativeFloatArray;
import com.github.xpenatan.webgpu.backend.core.graphics.LitMeshShaderSource;
import com.github.xpenatan.webgpu.backend.core.graphics.Mat4f;
import com.github.xpenatan.webgpu.backend.core.graphics.MeshData;
import com.github.xpenatan.webgpu.backend.core.graphics.ParametricMeshGenerator;
import com.github.xpenatan.webgpu.backend.core.graphics.StudioShaderOptions;
import com.github.xpenatan.webgpu.backend.core.graphics.SurfaceFrameContext;
import java.util.ArrayList;
import java.util.List;

public class StudioSceneDemo implements ApplicationListener {

    private static final int SHADOW_MAP_SIZE = 2048;
    private static final int UNIFORM_SIZE_BYTES = 56 * Float.BYTES;

    // Studio look controls are centralized here for easier tweaking.
    private final StudioShaderOptions shaderOptions = new StudioShaderOptions();

    private static class RenderItem {
        WGPUBuffer vertexBuffer;
        WGPUBuffer indexBuffer;
        int vertexBufferSize;
        int indexBufferSize;
        WGPUBuffer uniformBuffer;
        WGPUBindGroup bindGroup;
        WGPUBindGroup shadowBindGroup;
        WGPURenderPipeline pipeline;
        NativeFloatArray uniformData;
        int indexCount;
        float posX;
        float posY;
        float posZ;
        float rotX;
        float rotY;
        float rotZ;
        boolean isGround;
    }

    private final SurfaceFrameContext surfaceFrameContext = new SurfaceFrameContext();
    private final DepthTextureTarget depthTextureTarget = new DepthTextureTarget();
    private final StudioFrameCapture frameCaptureColor = new StudioFrameCapture(false);
    private final StudioFrameCapture frameCaptureShadow = new StudioFrameCapture(true);
    private final List<RenderItem> items = new ArrayList<>();

    private WGPUBindGroupLayout bindGroupLayout;
    private WGPUBindGroupLayout shadowBindGroupLayout;
    private WGPUPipelineLayout pipelineLayout;
    private WGPUPipelineLayout shadowPipelineLayout;
    private WGPURenderPipeline shadowPipeline;
    private WGPUTexture shadowTexture;
    private WGPUTextureView shadowTextureView;
    private WGPUSampler shadowSampler;

    private final float[] view = new float[16];
    private final float[] projection = new float[16];
    private final float[] lightView = new float[16];
    private final float[] lightProjection = new float[16];
    private final float[] lightViewProjection = new float[16];

    private final float[] cameraPosition = new float[3];
    private final float[] lightDirection = new float[3];
    private float cameraAngle = 0;

    @Override
    public void create(WGPUApp wgpu) {
        if(wgpu.surface == null) {
            System.out.println("Surface not created");
            return;
        }

        WGPUTextureFormat surfaceFormat = surfaceFrameContext.configure(wgpu, true);
        depthTextureTarget.create(wgpu, wgpu.width, wgpu.height, WGPUTextureFormat.Depth24Plus);
        createShadowResources(wgpu);

        shadowBindGroupLayout = createShadowBindGroupLayout(wgpu);
        shadowPipelineLayout = createPipelineLayout(wgpu, shadowBindGroupLayout);
        bindGroupLayout = createBindGroupLayout(wgpu);
        pipelineLayout = createPipelineLayout(wgpu, bindGroupLayout);
        shadowPipeline = createShadowPipeline(wgpu);

        addSceneItems(wgpu, surfaceFormat);

    }

    @Override
    public void render(WGPUApp wgpu) {
        if(items.isEmpty()) {
            return;
        }

        cameraAngle += 0.0001f;

        updateFrameState(wgpu);

        // Update all per-object uniforms before command encoding.
        for(RenderItem item : items) {
            updateUniforms(item, wgpu);
        }

        WGPUTextureView targetView = surfaceFrameContext.acquireCurrentView(wgpu);

        WGPUCommandEncoder encoder = wgpu.api.createWGPUCommandEncoder();
        wgpu.defer(encoder::dispose);
        WGPUCommandEncoderDescriptor encoderDesc = wgpu.api.createWGPUCommandEncoderDescriptor();
        wgpu.defer(encoderDesc::dispose);
        encoderDesc.setLabel("studio command encoder");
        wgpu.device.createCommandEncoder(encoderDesc, encoder);

        WGPURenderPassDepthStencilAttachment shadowDepthAttachment = createShadowAttachment(wgpu);

        WGPURenderPassDescriptor shadowPassDesc = wgpu.api.createWGPURenderPassDescriptor();
        wgpu.defer(shadowPassDesc::dispose);
        shadowPassDesc.setDepthStencilAttachment(shadowDepthAttachment);

        WGPURenderPassEncoder shadowPass = wgpu.api.createWGPURenderPassEncoder();
        wgpu.defer(shadowPass::dispose);
        encoder.beginRenderPass(shadowPassDesc, shadowPass);

        for(RenderItem item : items) {
            shadowPass.setPipeline(shadowPipeline);
            shadowPass.setBindGroup(0, item.shadowBindGroup);
            shadowPass.setVertexBuffer(0, item.vertexBuffer, 0, item.vertexBufferSize);
            shadowPass.setIndexBuffer(item.indexBuffer, WGPUIndexFormat.Uint16, 0, item.indexBufferSize);
            shadowPass.drawIndexed(item.indexCount, 1, 0, 0, 0);
        }

        shadowPass.end();
        shadowPass.release();

        WGPURenderPassColorAttachment colorAttachment = wgpu.api.createWGPURenderPassColorAttachment();
        wgpu.defer(colorAttachment::dispose);
        colorAttachment.setView(targetView);
        colorAttachment.setLoadOp(WGPULoadOp.Clear);
        colorAttachment.setStoreOp(WGPUStoreOp.Store);
        colorAttachment.getClearValue().setColor(0.045f, 0.065f, 0.10f, 1.0f);

        WGPUVectorRenderPassColorAttachment colorAttachments = wgpu.api.createWGPUVectorRenderPassColorAttachment();
        wgpu.defer(colorAttachments::dispose);
        colorAttachments.clear();
        colorAttachments.push_back(colorAttachment);

        WGPURenderPassDepthStencilAttachment depthAttachment = depthTextureTarget.createAttachment(wgpu);

        WGPURenderPassDescriptor renderPassDesc = wgpu.api.createWGPURenderPassDescriptor();
        wgpu.defer(renderPassDesc::dispose);
        renderPassDesc.setColorAttachments(colorAttachments);
        renderPassDesc.setDepthStencilAttachment(depthAttachment);

        WGPURenderPassEncoder renderPass = wgpu.api.createWGPURenderPassEncoder();
        wgpu.defer(renderPass::dispose);
        encoder.beginRenderPass(renderPassDesc, renderPass);

        for(RenderItem item : items) {
            renderPass.setPipeline(item.pipeline);
            renderPass.setBindGroup(0, item.bindGroup);
            renderPass.setVertexBuffer(0, item.vertexBuffer, 0, item.vertexBufferSize);
            renderPass.setIndexBuffer(item.indexBuffer, WGPUIndexFormat.Uint16, 0, item.indexBufferSize);
            renderPass.drawIndexed(item.indexCount, 1, 0, 0, 0);
        }

        renderPass.end();
        renderPass.release();

        frameCaptureColor.encodeCopyIfNeeded(wgpu, encoder, surfaceFrameContext.getCurrentTexture(), wgpu.width, wgpu.height);
        frameCaptureShadow.encodeCopyIfNeeded(wgpu, encoder, shadowTexture, SHADOW_MAP_SIZE, SHADOW_MAP_SIZE);

        WGPUCommandBuffer command = wgpu.api.createWGPUCommandBuffer();
        wgpu.defer(command::dispose);
        WGPUCommandBufferDescriptor commandDesc = wgpu.api.createWGPUCommandBufferDescriptor();
        wgpu.defer(commandDesc::dispose);
        commandDesc.setLabel("studio command");
        encoder.finish(commandDesc, command);
        encoder.release();

        WGPUVectorCommandBuffer commands = wgpu.api.createWGPUVectorCommandBuffer();
        wgpu.defer(commands::dispose);
        commands.clear();
        commands.push_back(command);
        wgpu.queue.submit(commands);
        frameCaptureColor.mapAfterSubmit(wgpu);
        frameCaptureShadow.mapAfterSubmit(wgpu);
        command.release();

        targetView.release();
        surfaceFrameContext.present(wgpu);
    }

    @Override
    public void dispose() {
        for(RenderItem item : items) {
            if(item.pipeline != null) { item.pipeline.release(); item.pipeline.dispose(); }
            if(item.bindGroup != null) { item.bindGroup.release(); item.bindGroup.dispose(); }
            if(item.shadowBindGroup != null) { item.shadowBindGroup.release(); item.shadowBindGroup.dispose(); }
            if(item.uniformData != null) item.uniformData.dispose();
            if(item.uniformBuffer != null) { item.uniformBuffer.release(); item.uniformBuffer.dispose(); }
            if(item.indexBuffer != null) { item.indexBuffer.release(); item.indexBuffer.dispose(); }
            if(item.vertexBuffer != null) { item.vertexBuffer.release(); item.vertexBuffer.dispose(); }
        }
        items.clear();

        if(pipelineLayout != null) {
            pipelineLayout.release();
            pipelineLayout.dispose();
            pipelineLayout = null;
        }
        if(shadowPipelineLayout != null) {
            shadowPipelineLayout.release();
            shadowPipelineLayout.dispose();
            shadowPipelineLayout = null;
        }
        if(shadowPipeline != null) {
            shadowPipeline.release();
            shadowPipeline.dispose();
            shadowPipeline = null;
        }
        if(bindGroupLayout != null) {
            bindGroupLayout.release();
            bindGroupLayout.dispose();
            bindGroupLayout = null;
        }
        if(shadowBindGroupLayout != null) {
            shadowBindGroupLayout.release();
            shadowBindGroupLayout.dispose();
            shadowBindGroupLayout = null;
        }
        if(shadowSampler != null) {
            shadowSampler.release();
            shadowSampler.dispose();
            shadowSampler = null;
        }
        if(shadowTextureView != null) {
            shadowTextureView.release();
            shadowTextureView.dispose();
            shadowTextureView = null;
        }
        if(shadowTexture != null) {
            shadowTexture.destroyHandle();
            shadowTexture.release();
            shadowTexture.dispose();
            shadowTexture = null;
        }

        frameCaptureColor.dispose();
        frameCaptureShadow.dispose();

        depthTextureTarget.dispose();
    }

    private void addSceneItems(WGPUApp wgpu, WGPUTextureFormat surfaceFormat) {
        MeshData cone = ParametricMeshGenerator.cone(0.60f, 1.70f, 72, 1);
        MeshData cube = ParametricMeshGenerator.cube(0.90f);
        MeshData sphere = ParametricMeshGenerator.sphere(0.45f, 24, 32);
        MeshData torus = ParametricMeshGenerator.torus(0.40f, 0.18f, 48, 24);
        MeshData ground = ParametricMeshGenerator.plane(6.0f, 6.0f);

        items.add(createItem(wgpu, surfaceFormat, cone, 1.00f, 0.27f, 0.14f, 0.30f, 0.12f, -1.00f, -0.20f, 0.70f, 0.00f, 0.08f, 0.00f, false));
        items.add(createItem(wgpu, surfaceFormat, cube, 0.42f, 0.74f, 0.62f, 0.34f, 0.04f, -1.30f, -0.40f, -0.46f, 0.00f, -0.85f, 0.00f, false));
        items.add(createItem(wgpu, surfaceFormat, sphere, 0.58f, 0.32f, 0.80f, 0.12f, 0.40f, 0.60f, -0.50f, -0.40f, 0.00f, 0.00f, 0.00f, false));
        items.add(createItem(wgpu, surfaceFormat, torus, 0.10f, 0.42f, 0.92f, 0.28f, 0.30f, 0.20f, -0.70f, 0.90f, 0.00f, 0.00f, 0.00f, false));
        items.add(createItem(wgpu, surfaceFormat, ground, 0.26f, 0.24f, 0.28f, 0.98f, 0.00f, 0.0f, -0.85f, 0.0f, 0.0f, 0.0f, 0.0f, true));
    }

    private RenderItem createItem(
            WGPUApp wgpu,
            WGPUTextureFormat surfaceFormat,
            MeshData meshData,
            float r,
            float g,
            float b,
            float roughness,
            float metallic,
            float posX,
            float posY,
            float posZ,
            float rotX,
            float rotY,
            float rotZ,
            boolean isGround
    ) {
        RenderItem item = new RenderItem();
        item.posX = posX;
        item.posY = posY;
        item.posZ = posZ;
        item.rotX = rotX;
        item.rotY = rotY;
        item.rotZ = rotZ;
        item.isGround = isGround;
        item.indexCount = meshData.indices.length;

        var vertexData = GpuBufferUtils.createFloatBuffer(wgpu, meshData.vertices);
        var indexData = GpuBufferUtils.createShortBuffer(wgpu, meshData.indices);

        item.vertexBuffer = GpuBufferUtils.createBuffer(
                wgpu,
                vertexData.size() * Float.BYTES,
                WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.Vertex)
        );
        item.vertexBufferSize = vertexData.size() * Float.BYTES;
        wgpu.queue.writeBuffer(item.vertexBuffer, 0, vertexData.bytes());
        vertexData.dispose();

        item.indexBuffer = GpuBufferUtils.createBuffer(
                wgpu,
                indexData.size(),
                WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.Index)
        );
        item.indexBufferSize = indexData.size();
        wgpu.queue.writeBuffer(item.indexBuffer, 0, indexData.bytes());
        indexData.dispose();

        item.uniformBuffer = GpuBufferUtils.createBuffer(
                wgpu,
                UNIFORM_SIZE_BYTES,
                WGPUBufferUsage.CopyDst.or(WGPUBufferUsage.Uniform)
        );

        item.uniformData = wgpu.api.memory().floats(UNIFORM_SIZE_BYTES / Float.BYTES);

        item.shadowBindGroup = createShadowBindGroup(wgpu, item.uniformBuffer);
        item.bindGroup = createBindGroup(wgpu, item.uniformBuffer, shadowSampler, shadowTextureView);
        item.pipeline = createRenderPipeline(
                wgpu,
                surfaceFormat,
                r,
                g,
                b,
                roughness,
                metallic,
                isGround
        );
        if(item.shadowBindGroup == null || !item.shadowBindGroup.isValid()) {
            throw new RuntimeException("StudioSceneDemo: invalid shadow bind group");
        }
        if(item.bindGroup == null || !item.bindGroup.isValid()) {
            throw new RuntimeException("StudioSceneDemo: invalid bind group");
        }
        if(item.pipeline == null || !item.pipeline.isValid()) {
            throw new RuntimeException("StudioSceneDemo: invalid render pipeline");
        }
        return item;
    }

    private WGPUBindGroupLayout createBindGroupLayout(WGPUApp wgpu) {
        WGPUBindGroupLayoutEntry uniformEntry = wgpu.api.createWGPUBindGroupLayoutEntry();
        wgpu.defer(uniformEntry::dispose);
        uniformEntry.setBinding(0);
        uniformEntry.setVisibility(WGPUShaderStage.Vertex.or(WGPUShaderStage.Fragment));

        WGPUBufferBindingLayout bindingLayout = wgpu.api.createWGPUBufferBindingLayout();
        wgpu.defer(bindingLayout::dispose);
        bindingLayout.setType(WGPUBufferBindingType.Uniform);
        bindingLayout.setHasDynamicOffset(0);
        bindingLayout.setMinBindingSize(UNIFORM_SIZE_BYTES);
        uniformEntry.setBuffer(bindingLayout);

        WGPUBindGroupLayoutEntry samplerEntry = wgpu.api.createWGPUBindGroupLayoutEntry();
        wgpu.defer(samplerEntry::dispose);
        samplerEntry.setBinding(1);
        samplerEntry.setVisibility(WGPUShaderStage.Fragment);

        WGPUSamplerBindingLayout samplerBindingLayout = wgpu.api.createWGPUSamplerBindingLayout();
        wgpu.defer(samplerBindingLayout::dispose);
        samplerBindingLayout.setType(WGPUSamplerBindingType.Comparison);
        samplerEntry.setSampler(samplerBindingLayout);

        WGPUBindGroupLayoutEntry shadowTextureEntry = wgpu.api.createWGPUBindGroupLayoutEntry();
        wgpu.defer(shadowTextureEntry::dispose);
        shadowTextureEntry.setBinding(2);
        shadowTextureEntry.setVisibility(WGPUShaderStage.Fragment);

        WGPUTextureBindingLayout textureBindingLayout = wgpu.api.createWGPUTextureBindingLayout();
        wgpu.defer(textureBindingLayout::dispose);
        textureBindingLayout.setSampleType(WGPUTextureSampleType.Depth);
        textureBindingLayout.setViewDimension(WGPUTextureViewDimension._2D);
        textureBindingLayout.setMultisampled(0);
        shadowTextureEntry.setTexture(textureBindingLayout);

        WGPUVectorBindGroupLayoutEntry entries = wgpu.api.createWGPUVectorBindGroupLayoutEntry();
        wgpu.defer(entries::dispose);
        entries.clear();
        entries.push_back(uniformEntry);
        entries.push_back(samplerEntry);
        entries.push_back(shadowTextureEntry);

        WGPUBindGroupLayoutDescriptor descriptor = wgpu.api.createWGPUBindGroupLayoutDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setEntries(entries);

        WGPUBindGroupLayout layout = wgpu.api.createWGPUBindGroupLayout();
        wgpu.device.createBindGroupLayout(descriptor, layout);
        return layout;
    }

    private WGPUBindGroupLayout createShadowBindGroupLayout(WGPUApp wgpu) {
        WGPUBindGroupLayoutEntry uniformEntry = wgpu.api.createWGPUBindGroupLayoutEntry();
        wgpu.defer(uniformEntry::dispose);
        uniformEntry.setBinding(0);
        uniformEntry.setVisibility(WGPUShaderStage.Vertex);

        WGPUBufferBindingLayout bindingLayout = wgpu.api.createWGPUBufferBindingLayout();
        wgpu.defer(bindingLayout::dispose);
        bindingLayout.setType(WGPUBufferBindingType.Uniform);
        bindingLayout.setHasDynamicOffset(0);
        bindingLayout.setMinBindingSize(UNIFORM_SIZE_BYTES);
        uniformEntry.setBuffer(bindingLayout);

        WGPUVectorBindGroupLayoutEntry entries = wgpu.api.createWGPUVectorBindGroupLayoutEntry();
        wgpu.defer(entries::dispose);
        entries.clear();
        entries.push_back(uniformEntry);

        WGPUBindGroupLayoutDescriptor descriptor = wgpu.api.createWGPUBindGroupLayoutDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setEntries(entries);

        WGPUBindGroupLayout layout = wgpu.api.createWGPUBindGroupLayout();
        wgpu.device.createBindGroupLayout(descriptor, layout);
        return layout;
    }

    private WGPUPipelineLayout createPipelineLayout(WGPUApp wgpu, WGPUBindGroupLayout groupLayout) {
        WGPUVectorBindGroupLayout layouts = wgpu.api.createWGPUVectorBindGroupLayout();
        wgpu.defer(layouts::dispose);
        layouts.push_back(groupLayout);

        WGPUPipelineLayoutDescriptor descriptor = wgpu.api.createWGPUPipelineLayoutDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setBindGroupLayouts(layouts);

        WGPUPipelineLayout result = wgpu.api.createWGPUPipelineLayout();
        wgpu.device.createPipelineLayout(descriptor, result);
        return result;
    }

    private WGPUBindGroup createBindGroup(WGPUApp wgpu, WGPUBuffer uniformBuffer, WGPUSampler sampler, WGPUTextureView textureView) {
        WGPUBindGroupEntry uniformEntry = wgpu.api.createWGPUBindGroupEntry();
        wgpu.defer(uniformEntry::dispose);
        uniformEntry.setBinding(0);
        uniformEntry.setBuffer(uniformBuffer);
        uniformEntry.setOffset(0);
        uniformEntry.setSize(UNIFORM_SIZE_BYTES);

        WGPUBindGroupEntry samplerEntry = wgpu.api.createWGPUBindGroupEntry();
        wgpu.defer(samplerEntry::dispose);
        samplerEntry.setBinding(1);
        samplerEntry.setSampler(sampler);

        WGPUBindGroupEntry textureEntry = wgpu.api.createWGPUBindGroupEntry();
        wgpu.defer(textureEntry::dispose);
        textureEntry.setBinding(2);
        textureEntry.setTextureView(textureView);

        WGPUVectorBindGroupEntry entries = wgpu.api.createWGPUVectorBindGroupEntry();
        wgpu.defer(entries::dispose);
        entries.clear();
        entries.push_back(uniformEntry);
        entries.push_back(samplerEntry);
        entries.push_back(textureEntry);

        WGPUBindGroupDescriptor descriptor = wgpu.api.createWGPUBindGroupDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setLayout(bindGroupLayout);
        descriptor.setEntries(entries);

        WGPUBindGroup bindGroup = wgpu.api.createWGPUBindGroup();
        wgpu.device.createBindGroup(descriptor, bindGroup);
        return bindGroup;
    }

    private WGPUBindGroup createShadowBindGroup(WGPUApp wgpu, WGPUBuffer uniformBuffer) {
        WGPUBindGroupEntry uniformEntry = wgpu.api.createWGPUBindGroupEntry();
        wgpu.defer(uniformEntry::dispose);
        uniformEntry.setBinding(0);
        uniformEntry.setBuffer(uniformBuffer);
        uniformEntry.setOffset(0);
        uniformEntry.setSize(UNIFORM_SIZE_BYTES);

        WGPUVectorBindGroupEntry entries = wgpu.api.createWGPUVectorBindGroupEntry();
        wgpu.defer(entries::dispose);
        entries.clear();
        entries.push_back(uniformEntry);

        WGPUBindGroupDescriptor descriptor = wgpu.api.createWGPUBindGroupDescriptor();
        wgpu.defer(descriptor::dispose);
        descriptor.setLayout(shadowBindGroupLayout);
        descriptor.setEntries(entries);

        WGPUBindGroup bindGroup = wgpu.api.createWGPUBindGroup();
        wgpu.device.createBindGroup(descriptor, bindGroup);
        return bindGroup;
    }

    private WGPURenderPipeline createRenderPipeline(
            WGPUApp wgpu,
            WGPUTextureFormat surfaceFormat,
            float r,
            float g,
            float b,
            float roughness,
            float metallic,
            boolean isGround
    ) {
        String shaderCode = isGround
                ? LitMeshShaderSource.studioGroundShader(r, g, b, shaderOptions)
                : LitMeshShaderSource.studioPbrShader(r, g, b, roughness, metallic, shaderOptions);
        WGPUShaderModule shaderModule = createShaderModule(wgpu, shaderCode);

        WGPURenderPipelineDescriptor pipelineDesc = wgpu.api.createWGPURenderPipelineDescriptor();
        wgpu.defer(pipelineDesc::dispose);
        pipelineDesc.setLayout(pipelineLayout);
        pipelineDesc.setLabel("studio pipeline");

        WGPUVertexAttribute positionAttribute = wgpu.api.createWGPUVertexAttribute();
        wgpu.defer(positionAttribute::dispose);
        positionAttribute.setShaderLocation(0);
        positionAttribute.setFormat(WGPUVertexFormat.Float32x3);
        positionAttribute.setOffset(0);

        WGPUVertexAttribute normalAttribute = wgpu.api.createWGPUVertexAttribute();
        wgpu.defer(normalAttribute::dispose);
        normalAttribute.setShaderLocation(1);
        normalAttribute.setFormat(WGPUVertexFormat.Float32x3);
        normalAttribute.setOffset(3 * Float.BYTES);

        WGPUVectorVertexAttribute vertexAttributes = wgpu.api.createWGPUVectorVertexAttribute();
        wgpu.defer(vertexAttributes::dispose);
        vertexAttributes.clear();
        vertexAttributes.push_back(positionAttribute);
        vertexAttributes.push_back(normalAttribute);

        WGPUVertexBufferLayout vertexBufferLayout = wgpu.api.createWGPUVertexBufferLayout();
        wgpu.defer(vertexBufferLayout::dispose);
        vertexBufferLayout.setArrayStride(MeshData.VERTEX_STRIDE_BYTES);
        vertexBufferLayout.setStepMode(WGPUVertexStepMode.Vertex);
        vertexBufferLayout.setAttributes(vertexAttributes);

        WGPUVectorVertexBufferLayout vertexBuffers = wgpu.api.createWGPUVectorVertexBufferLayout();
        wgpu.defer(vertexBuffers::dispose);
        vertexBuffers.clear();
        vertexBuffers.push_back(vertexBufferLayout);

        pipelineDesc.getVertex().setBuffers(vertexBuffers);
        pipelineDesc.getVertex().setModule(shaderModule);
        pipelineDesc.getVertex().setEntryPoint("vs_main");

        pipelineDesc.getPrimitive().setTopology(WGPUPrimitiveTopology.TriangleList);
        pipelineDesc.getPrimitive().setFrontFace(WGPUFrontFace.CCW);
        pipelineDesc.getPrimitive().setCullMode(WGPUCullMode.None);

        WGPUFragmentState fragmentState = wgpu.api.createWGPUFragmentState();
        wgpu.defer(fragmentState::dispose);
        fragmentState.setModule(shaderModule);
        fragmentState.setEntryPoint("fs_main");

        WGPUBlendState blendState = wgpu.api.createWGPUBlendState();
        wgpu.defer(blendState::dispose);
        blendState.getColor().setSrcFactor(WGPUBlendFactor.One);
        blendState.getColor().setDstFactor(WGPUBlendFactor.Zero);
        blendState.getColor().setOperation(WGPUBlendOperation.Add);
        blendState.getAlpha().setSrcFactor(WGPUBlendFactor.One);
        blendState.getAlpha().setDstFactor(WGPUBlendFactor.Zero);
        blendState.getAlpha().setOperation(WGPUBlendOperation.Add);

        WGPUColorTargetState colorTarget = wgpu.api.createWGPUColorTargetState();
        wgpu.defer(colorTarget::dispose);
        colorTarget.setFormat(surfaceFormat);
        colorTarget.setBlend(blendState);
        colorTarget.setWriteMask(WGPUColorWriteMask.All);

        WGPUVectorColorTargetState colorTargets = wgpu.api.createWGPUVectorColorTargetState();
        wgpu.defer(colorTargets::dispose);
        colorTargets.clear();
        colorTargets.push_back(colorTarget);
        fragmentState.setTargets(colorTargets);
        pipelineDesc.setFragment(fragmentState);

        WGPUDepthStencilState depthStencilState = depthTextureTarget.createDepthStencilState(wgpu);
        pipelineDesc.setDepthStencil(depthStencilState);
        pipelineDesc.getMultisample().setCount(1);
        pipelineDesc.getMultisample().setMask(-1);
        pipelineDesc.getMultisample().setAlphaToCoverageEnabled(false);

        WGPURenderPipeline pipeline = wgpu.api.createWGPURenderPipeline();
        wgpu.device.createRenderPipeline(pipelineDesc, pipeline);

        shaderModule.release();
        return pipeline;
    }

    private WGPURenderPipeline createShadowPipeline(WGPUApp wgpu) {
        WGPUShaderModule shaderModule = createShaderModule(wgpu, LitMeshShaderSource.studioShadowDepthShader());

        WGPURenderPipelineDescriptor pipelineDesc = wgpu.api.createWGPURenderPipelineDescriptor();
        wgpu.defer(pipelineDesc::dispose);
        pipelineDesc.setLayout(shadowPipelineLayout);
        pipelineDesc.setLabel("studio shadow pipeline");

        WGPUVertexAttribute positionAttribute = wgpu.api.createWGPUVertexAttribute();
        wgpu.defer(positionAttribute::dispose);
        positionAttribute.setShaderLocation(0);
        positionAttribute.setFormat(WGPUVertexFormat.Float32x3);
        positionAttribute.setOffset(0);

        WGPUVertexAttribute normalAttribute = wgpu.api.createWGPUVertexAttribute();
        wgpu.defer(normalAttribute::dispose);
        normalAttribute.setShaderLocation(1);
        normalAttribute.setFormat(WGPUVertexFormat.Float32x3);
        normalAttribute.setOffset(3 * Float.BYTES);

        WGPUVectorVertexAttribute vertexAttributes = wgpu.api.createWGPUVectorVertexAttribute();
        wgpu.defer(vertexAttributes::dispose);
        vertexAttributes.clear();
        vertexAttributes.push_back(positionAttribute);
        vertexAttributes.push_back(normalAttribute);

        WGPUVertexBufferLayout vertexBufferLayout = wgpu.api.createWGPUVertexBufferLayout();
        wgpu.defer(vertexBufferLayout::dispose);
        vertexBufferLayout.setArrayStride(MeshData.VERTEX_STRIDE_BYTES);
        vertexBufferLayout.setStepMode(WGPUVertexStepMode.Vertex);
        vertexBufferLayout.setAttributes(vertexAttributes);

        WGPUVectorVertexBufferLayout vertexBuffers = wgpu.api.createWGPUVectorVertexBufferLayout();
        wgpu.defer(vertexBuffers::dispose);
        vertexBuffers.clear();
        vertexBuffers.push_back(vertexBufferLayout);

        pipelineDesc.getVertex().setBuffers(vertexBuffers);
        pipelineDesc.getVertex().setModule(shaderModule);
        pipelineDesc.getVertex().setEntryPoint("vs_main");

        pipelineDesc.getPrimitive().setTopology(WGPUPrimitiveTopology.TriangleList);
        pipelineDesc.getPrimitive().setFrontFace(WGPUFrontFace.CCW);
        pipelineDesc.getPrimitive().setCullMode(WGPUCullMode.None);

        WGPUDepthStencilState depthStencilState = wgpu.api.createWGPUDepthStencilState();
        wgpu.defer(depthStencilState::dispose);
        depthStencilState.setFormat(WGPUTextureFormat.Depth32Float);
        depthStencilState.setDepthWriteEnabled(WGPUOptionalBool.True);
        depthStencilState.setDepthCompare(WGPUCompareFunction.Less);
        depthStencilState.setDepthBias(1);
        depthStencilState.setDepthBiasClamp(0.0f);
        depthStencilState.setDepthBiasSlopeScale(0.8f);
        depthStencilState.setStencilReadMask(0xFFFFFFFF);
        depthStencilState.setStencilWriteMask(0xFFFFFFFF);
        pipelineDesc.setDepthStencil(depthStencilState);

        pipelineDesc.getMultisample().setCount(1);
        pipelineDesc.getMultisample().setMask(-1);
        pipelineDesc.getMultisample().setAlphaToCoverageEnabled(false);

        WGPURenderPipeline pipeline = wgpu.api.createWGPURenderPipeline();
        wgpu.device.createRenderPipeline(pipelineDesc, pipeline);

        shaderModule.release();
        return pipeline;
    }

    private void createShadowResources(WGPUApp wgpu) {
        WGPUTextureDescriptor shadowTextureDesc = wgpu.api.createWGPUTextureDescriptor();
        wgpu.defer(shadowTextureDesc::dispose);
        shadowTextureDesc.setLabel("studio shadow map");
        shadowTextureDesc.setFormat(WGPUTextureFormat.Depth32Float);
        shadowTextureDesc.setUsage(WGPUTextureUsage.RenderAttachment.or(WGPUTextureUsage.TextureBinding).or(WGPUTextureUsage.CopySrc));
        shadowTextureDesc.setDimension(WGPUTextureDimension._2D);
        shadowTextureDesc.setMipLevelCount(1);
        shadowTextureDesc.setSampleCount(1);

        shadowTextureDesc.getSize().setWidth(SHADOW_MAP_SIZE);
        shadowTextureDesc.getSize().setHeight(SHADOW_MAP_SIZE);
        shadowTextureDesc.getSize().setDepthOrArrayLayers(1);

        shadowTexture = wgpu.api.createWGPUTexture();
        wgpu.device.createTexture(shadowTextureDesc, shadowTexture);

        WGPUTextureViewDescriptor shadowViewDesc = wgpu.api.createWGPUTextureViewDescriptor();
        wgpu.defer(shadowViewDesc::dispose);
        shadowViewDesc.setLabel("studio shadow map view");
        shadowViewDesc.setFormat(WGPUTextureFormat.Depth32Float);
        shadowViewDesc.setDimension(WGPUTextureViewDimension._2D);
        shadowViewDesc.setBaseMipLevel(0);
        shadowViewDesc.setMipLevelCount(1);
        shadowViewDesc.setBaseArrayLayer(0);
        shadowViewDesc.setArrayLayerCount(1);
        shadowViewDesc.setAspect(WGPUTextureAspect.DepthOnly);

        shadowTextureView = wgpu.api.createWGPUTextureView();
        shadowTexture.createView(shadowViewDesc, shadowTextureView);

        WGPUSamplerDescriptor samplerDesc = wgpu.api.createWGPUSamplerDescriptor();
        wgpu.defer(samplerDesc::dispose);
        samplerDesc.setAddressModeU(WGPUAddressMode.ClampToEdge);
        samplerDesc.setAddressModeV(WGPUAddressMode.ClampToEdge);
        samplerDesc.setAddressModeW(WGPUAddressMode.ClampToEdge);
        samplerDesc.setMagFilter(WGPUFilterMode.Linear);
        samplerDesc.setMinFilter(WGPUFilterMode.Linear);
        samplerDesc.setMipmapFilter(WGPUMipmapFilterMode.Nearest);
        samplerDesc.setCompare(WGPUCompareFunction.LessEqual);
        samplerDesc.setLodMinClamp(0.0f);
        samplerDesc.setLodMaxClamp(1.0f);
        samplerDesc.setMaxAnisotropy(1);

        shadowSampler = wgpu.api.createWGPUSampler();
        wgpu.device.createSampler(samplerDesc, shadowSampler);
    }

    private WGPURenderPassDepthStencilAttachment createShadowAttachment(WGPUApp wgpu) {
        WGPURenderPassDepthStencilAttachment attachment = wgpu.api.createWGPURenderPassDepthStencilAttachment();
        wgpu.defer(attachment::dispose);
        attachment.setView(shadowTextureView);
        attachment.setDepthLoadOp(WGPULoadOp.Clear);
        attachment.setDepthStoreOp(WGPUStoreOp.Store);
        attachment.setDepthClearValue(1.0f);
        attachment.setDepthReadOnly(false);
        attachment.setStencilLoadOp(WGPULoadOp.Undefined);
        attachment.setStencilStoreOp(WGPUStoreOp.Undefined);
        attachment.setStencilClearValue(0);
        attachment.setStencilReadOnly(true);
        return attachment;
    }

    private WGPUShaderModule createShaderModule(WGPUApp wgpu, String shaderCode) {
        WGPUShaderSourceWGSL shaderSource = wgpu.api.createWGPUShaderSourceWGSL();
        wgpu.defer(shaderSource::dispose);
        shaderSource.getChain().setSType(WGPUSType.ShaderSourceWGSL);
        shaderSource.setCode(shaderCode);

        WGPUShaderModuleDescriptor shaderDesc = wgpu.api.createWGPUShaderModuleDescriptor();
        wgpu.defer(shaderDesc::dispose);
        shaderDesc.setNextInChain(shaderSource.getChain());

        WGPUShaderModule shaderModule = wgpu.api.createWGPUShaderModule();
        wgpu.defer(shaderModule::dispose);
        wgpu.device.createShaderModule(shaderDesc, shaderModule);
        return shaderModule;
    }

    private void updateFrameState(WGPUApp wgpu) {
        float eyeX = (float)Math.cos(cameraAngle) * 3.9f;
        float eyeZ = (float)Math.sin(cameraAngle) * 3.9f;
        cameraPosition[0] = eyeX;
        cameraPosition[1] = 1.58f;
        cameraPosition[2] = eyeZ;

        Mat4f.lookAt(view, eyeX, cameraPosition[1], eyeZ, 0.0f, -0.18f, 0.1f, 0.0f, 1.0f, 0.0f);
        Mat4f.perspective(projection, (float)Math.toRadians(42.0), (float)wgpu.width / (float)wgpu.height, 0.1f, 25.0f);

        float centerX = 0.0f;
        float centerY = -0.30f;
        float centerZ = 0.10f;

        float lightDirX = -0.10f;
        float lightDirY = 0.58f;
        float lightDirZ = -0.40f;
        float lightDirLen = (float)Math.sqrt(lightDirX * lightDirX + lightDirY * lightDirY + lightDirZ * lightDirZ);
        lightDirX /= lightDirLen;
        lightDirY /= lightDirLen;
        lightDirZ /= lightDirLen;

        float lightDistance = 10.0f;
        float lightPosX = centerX + lightDirX * lightDistance;
        float lightPosY = centerY + lightDirY * lightDistance;
        float lightPosZ = centerZ + lightDirZ * lightDistance;

        Mat4f.lookAt(lightView, lightPosX, lightPosY, lightPosZ, centerX, centerY, centerZ, 0.0f, 1.0f, 0.0f);
        Mat4f.orthographic(lightProjection, -8.0f, 8.0f, -8.0f, 8.0f, 0.5f, 30.0f);
        Mat4f.multiply(lightViewProjection, lightProjection, lightView);

        lightDirection[0] = lightDirX;
        lightDirection[1] = lightDirY;
        lightDirection[2] = lightDirZ;
    }

    private void updateUniforms(RenderItem item, WGPUApp wgpu) {
        float[] translation = new float[16];
        float[] rotationX = new float[16];
        float[] rotationY = new float[16];
        float[] rotationZ = new float[16];
        float[] rotationTmp = new float[16];
        float[] rotation = new float[16];
        float[] model = new float[16];
        float[] lightMvp = new float[16];
        float[] temp = new float[16];
        float[] mvp = new float[16];

        Mat4f.identity(translation);
        translation[12] = item.posX;
        translation[13] = item.posY;
        translation[14] = item.posZ;

        Mat4f.rotateX(rotationX, item.rotX);
        Mat4f.rotateY(rotationY, item.rotY);
        Mat4f.rotateZ(rotationZ, item.rotZ);
        Mat4f.multiply(rotationTmp, rotationY, rotationX);
        Mat4f.multiply(rotation, rotationZ, rotationTmp);
        Mat4f.multiply(model, translation, rotation);

        Mat4f.multiply(temp, view, model);
        Mat4f.multiply(mvp, projection, temp);
        Mat4f.multiply(lightMvp, lightViewProjection, model);

        item.uniformData.copyFrom(mvp, 0, 0, 16);
        item.uniformData.copyFrom(model, 0, 16, 16);
        item.uniformData.copyFrom(lightMvp, 0, 32, 16);
        item.uniformData.copyFrom(cameraPosition, 0, 48, 3);
        item.uniformData.set(51, 0);
        item.uniformData.copyFrom(lightDirection, 0, 52, 3);
        item.uniformData.set(55, 0);
        wgpu.queue.writeBuffer(item.uniformBuffer, 0, item.uniformData.bytes());
    }
}
