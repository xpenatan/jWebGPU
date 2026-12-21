package com.github.xpenatan.webgpu.backend.core.graphics;

import com.github.xpenatan.webgpu.JWebGPUBackend;
import com.github.xpenatan.webgpu.JWebGPULoader;
import com.github.xpenatan.webgpu.WGPUCompositeAlphaMode;
import com.github.xpenatan.webgpu.WGPUPlatformType;
import com.github.xpenatan.webgpu.WGPUPresentMode;
import com.github.xpenatan.webgpu.WGPUSurfaceCapabilities;
import com.github.xpenatan.webgpu.WGPUSurfaceConfiguration;
import com.github.xpenatan.webgpu.WGPUSurfaceTexture;
import com.github.xpenatan.webgpu.WGPUSurfaceGetCurrentTextureStatus;
import com.github.xpenatan.webgpu.WGPUTexture;
import com.github.xpenatan.webgpu.WGPUTextureAspect;
import com.github.xpenatan.webgpu.WGPUTextureFormat;
import com.github.xpenatan.webgpu.WGPUTextureUsage;
import com.github.xpenatan.webgpu.WGPUTextureView;
import com.github.xpenatan.webgpu.WGPUTextureViewDescriptor;
import com.github.xpenatan.webgpu.WGPUTextureViewDimension;
import com.github.xpenatan.webgpu.WGPUVectorTextureFormat;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;

public class SurfaceFrameContext {

    private WGPUTexture currentTexture;

    public WGPUTextureFormat configure(WGPUApp wgpu, boolean vsyncEnabled) {
        WGPUSurfaceCapabilities capabilities = wgpu.api.createWGPUSurfaceCapabilities();
        wgpu.defer(capabilities::dispose);
        wgpu.surface.getCapabilities(wgpu.adapter, capabilities);
        WGPUVectorTextureFormat formats = capabilities.getFormats();
        if(formats.size() == 0) throw new IllegalStateException("No surface formats");
        WGPUTextureFormat surfaceFormat = formats.get(0);

        WGPUSurfaceConfiguration config = wgpu.api.createWGPUSurfaceConfiguration();
        wgpu.defer(config::dispose);
        config.setWidth(wgpu.width);
        config.setHeight(wgpu.height);
        config.setFormat(surfaceFormat);
        config.setUsage(wgpu.api.getPlatformType() == WGPUPlatformType.WGPU_Android
                ? WGPUTextureUsage.RenderAttachment
                : WGPUTextureUsage.RenderAttachment.or(WGPUTextureUsage.CopySrc));
        config.setDevice(wgpu.device);
        config.setPresentMode(vsyncEnabled ? WGPUPresentMode.Fifo : WGPUPresentMode.Immediate);
        config.setAlphaMode(WGPUCompositeAlphaMode.Auto);
        wgpu.surface.configure(config);
        return surfaceFormat;
    }

    public WGPUTextureView acquireCurrentView(WGPUApp wgpu) {
        WGPUSurfaceTexture surfaceTexture = wgpu.api.createWGPUSurfaceTexture();
        wgpu.defer(surfaceTexture::dispose);
        wgpu.surface.getCurrentTexture(surfaceTexture);
        var status = surfaceTexture.getStatus();
        if(status != WGPUSurfaceGetCurrentTextureStatus.SuccessOptimal
                && status != WGPUSurfaceGetCurrentTextureStatus.SuccessSuboptimal) {
            throw new IllegalStateException("Cannot acquire surface texture: " + status);
        }

        WGPUTexture texture = wgpu.api.createWGPUTexture();
        wgpu.defer(texture::dispose);
        surfaceTexture.getTexture(texture);
        WGPUTextureFormat textureFormat = texture.getFormat();

        WGPUTextureViewDescriptor viewDescriptor = wgpu.api.createWGPUTextureViewDescriptor();
        wgpu.defer(viewDescriptor::dispose);
        viewDescriptor.setLabel("Surface texture view");
        viewDescriptor.setFormat(textureFormat);
        viewDescriptor.setDimension(WGPUTextureViewDimension._2D);
        viewDescriptor.setBaseMipLevel(0);
        viewDescriptor.setMipLevelCount(1);
        viewDescriptor.setBaseArrayLayer(0);
        viewDescriptor.setArrayLayerCount(1);
        viewDescriptor.setAspect(WGPUTextureAspect.All);

        WGPUTextureView view = wgpu.api.createWGPUTextureView();
        wgpu.defer(view::dispose);
        texture.createView(viewDescriptor, view);

        currentTexture = texture;
        return view;
    }

    public WGPUTexture getCurrentTexture() {
        return currentTexture;
    }

    public void present(WGPUApp wgpu) {
        if(wgpu.api.getPlatformType() != WGPUPlatformType.WGPU_Web) {
            wgpu.surface.present();
        }
        if(currentTexture != null) {
            if(JWebGPULoader.getBackend() == JWebGPUBackend.DAWN) {
                currentTexture.release();
            }
            currentTexture = null;
        }
    }
}
