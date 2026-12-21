package com.github.xpenatan.webgpu.demo.app.demos.tutorial;

import com.github.xpenatan.webgpu.*;
import com.github.xpenatan.webgpu.backend.core.ApplicationListener;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;
import com.github.xpenatan.webgpu.backend.core.graphics.SurfaceFrameContext;

public class HelloTriangle implements ApplicationListener {

    private WGPURenderPipeline pipeline;
    private WGPUTextureFormat surfaceFormat;

    private final SurfaceFrameContext surface = new SurfaceFrameContext();

    private float r = 0.0f;
    private float g = 0.0f;
    private float b = 1.0f;

    @Override
    public void create(WGPUApp wgpu) {
        surfaceFormat = surface.configure(wgpu, true);
        initPipeline(wgpu);
    }

    @Override
    public void render(WGPUApp wgpu) {
        WGPUTextureView textureView = surface.acquireCurrentView(wgpu);
        var encoder = wgpu.api.createWGPUCommandEncoder();
        wgpu.defer(encoder::dispose);
        var renderPass = wgpu.api.createWGPURenderPassEncoder();
        wgpu.defer(renderPass::dispose);
        var command = wgpu.api.createWGPUCommandBuffer();
        wgpu.defer(command::dispose);
        WGPUCommandEncoderDescriptor encoderDesc = wgpu.api.createWGPUCommandEncoderDescriptor();
        wgpu.defer(encoderDesc::dispose);
        encoderDesc.setLabel("My command encoder");
        wgpu.device.createCommandEncoder(encoderDesc, encoder);

        WGPURenderPassColorAttachment renderPassColorAttachment = wgpu.api.createWGPURenderPassColorAttachment();
        wgpu.defer(renderPassColorAttachment::dispose);
        renderPassColorAttachment.setView(textureView);
        renderPassColorAttachment.setLoadOp(WGPULoadOp.Clear);
        renderPassColorAttachment.setStoreOp(WGPUStoreOp.Store);
        renderPassColorAttachment.getClearValue().setColor(r, g, b, 1.0f);

        var renderPassDesc = wgpu.api.createWGPURenderPassDescriptor();
        wgpu.defer(renderPassDesc::dispose);
        renderPassDesc.setColorAttachments(renderPassColorAttachment);
        encoder.beginRenderPass(renderPassDesc, renderPass);

        renderPass.setPipeline(pipeline);
        draw(renderPass);

        renderPass.end();
        renderPass.release();

        WGPUCommandBufferDescriptor cmdBufferDescriptor = wgpu.api.createWGPUCommandBufferDescriptor();
        wgpu.defer(cmdBufferDescriptor::dispose);
        cmdBufferDescriptor.setLabel("Command buffer");
        encoder.finish(cmdBufferDescriptor, command);
        encoder.release();

        wgpu.queue.submit(command);
        command.release();
        textureView.release();
        surface.present(wgpu);
    }

    protected void draw(WGPURenderPassEncoder pass) {
        pass.draw(3, 1, 0, 0);
    }

    protected void configureVertexInput(WGPUApp wgpu, WGPUVertexState vertex) {
        // The triangle shader uses the vertex index directly.
    }

    @Override
    public void dispose() {
        if(pipeline != null) {
            if(pipeline.isValid()) pipeline.release();
            pipeline.dispose();
            pipeline = null;
        }
    }

    public void setColor(float r, float g, float b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public void initPipeline(WGPUApp wgpu) {
        WGPUShaderModule shaderModule = makeShaderModule(wgpu);

        WGPURenderPipelineDescriptor pipelineDesc = wgpu.api.createWGPURenderPipelineDescriptor();
        wgpu.defer(pipelineDesc::dispose);
        pipelineDesc.setLabel("my pipeline");

        configureVertexInput(wgpu, pipelineDesc.getVertex());
        pipelineDesc.getVertex().setModule(shaderModule);
        pipelineDesc.getVertex().setEntryPoint("vs_main");

        pipelineDesc.getPrimitive().setTopology(WGPUPrimitiveTopology.TriangleList);
        pipelineDesc.getPrimitive().setStripIndexFormat(WGPUIndexFormat.Undefined);
        pipelineDesc.getPrimitive().setFrontFace(WGPUFrontFace.CCW);
        pipelineDesc.getPrimitive().setCullMode(WGPUCullMode.None);

        WGPUFragmentState fragmentState = wgpu.api.createWGPUFragmentState();
        wgpu.defer(fragmentState::dispose);
        fragmentState.setModule(shaderModule);
        fragmentState.setEntryPoint("fs_main");

        // blending
        WGPUBlendState blendState = wgpu.api.createWGPUBlendState();
        wgpu.defer(blendState::dispose);
        blendState.getColor().setSrcFactor(WGPUBlendFactor.SrcAlpha);
        blendState.getColor().setDstFactor(WGPUBlendFactor.OneMinusSrcAlpha);
        blendState.getColor().setOperation(WGPUBlendOperation.Add);
        blendState.getAlpha().setSrcFactor(WGPUBlendFactor.One);
        blendState.getAlpha().setDstFactor(WGPUBlendFactor.Zero);
        blendState.getAlpha().setOperation(WGPUBlendOperation.Add);

        WGPUColorTargetState colorTarget = wgpu.api.createWGPUColorTargetState();
        wgpu.defer(colorTarget::dispose);
        colorTarget.setFormat(surfaceFormat); // match output surface
        colorTarget.setBlend(blendState);
        colorTarget.setWriteMask(WGPUColorWriteMask.All);

        fragmentState.setTargets(colorTarget);
        pipelineDesc.setFragment(fragmentState);
        pipelineDesc.getMultisample().setCount(1);
        pipelineDesc.getMultisample().setMask(-1);
        pipelineDesc.getMultisample().setAlphaToCoverageEnabled(false);

        pipeline = wgpu.api.createWGPURenderPipeline();
        wgpu.device.createRenderPipeline(pipelineDesc, pipeline);

        shaderModule.release();

        System.out.println("RenderPipeline created");
    }

    public WGPUShaderModule makeShaderModule(WGPUApp wgpu) {
        String shaderSource = readShaderSource();

        WGPUShaderModuleDescriptor shaderDesc = wgpu.api.createWGPUShaderModuleDescriptor();
        wgpu.defer(shaderDesc::dispose);
        shaderDesc.setLabel("triangle shader");

        WGPUShaderSourceWGSL shaderCodeDesc = wgpu.api.createWGPUShaderSourceWGSL();
        wgpu.defer(shaderCodeDesc::dispose);
        shaderCodeDesc.getChain().setSType(WGPUSType.ShaderSourceWGSL);
        shaderCodeDesc.setCode(shaderSource);

        shaderDesc.setNextInChain(shaderCodeDesc.getChain());
        WGPUShaderModule shaderModule = wgpu.api.createWGPUShaderModule();
        wgpu.defer(shaderModule::dispose);
        wgpu.device.createShaderModule(shaderDesc, shaderModule);
        return shaderModule;
    }

    protected String readShaderSource() {
        String triangleShader =
                "// triangleShader.wgsl\n" +
                "\n" +
                "@vertex\n" +
                "fn vs_main(@builtin(vertex_index) in_vertex_index: u32) -> @builtin(position) vec4f {\n" +
                "    var p = vec2f(0.0, 0.0);\n" +
                "    if (in_vertex_index == 0u) {\n" +
                "        p = vec2f(-0.5, -0.5);\n" +
                "    } else if (in_vertex_index == 1u) {\n" +
                "        p = vec2f(0.5, -0.5);\n" +
                "    } else {\n" +
                "        p = vec2f(0.0, 0.5);\n" +
                "    }\n" +
                "    return vec4f(p, 0.0, 1.0);\n" +
                "}\n" +
                "\n" +
                "@fragment\n" +
                "fn fs_main() -> @location(0) vec4f {\n" +
                "    return vec4f(0.0, 0.4, 1.0, 1.0);\n" +
                "}";
        return triangleShader;
    }
}
