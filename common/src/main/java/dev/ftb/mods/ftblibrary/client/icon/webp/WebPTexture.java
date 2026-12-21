package dev.ftb.mods.ftblibrary.client.icon.webp;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.TextureResources;

/**
 * A GPU texture holding one WebP frame at a time. Must be created, uploaded to and closed on the render thread.
 */
public class WebPTexture implements AutoCloseable {
    private final int width;
    private final int height;
    private final NativeImage image;
    private final TextureResources resources;

    public WebPTexture(int width, int height) {
        this.image = new NativeImage(width, height, false);
        this.resources = TextureResources.from2dImage(() -> "ftblibrary_webp", image);
        this.width = width;
        this.height = height;
    }

    /**
     * Upload a frame into this texture.
     *
     * @param argb canvas-sized pixels as 0xAARRGGBB
     */
    public void uploadFrame(int[] argb) {
        if (image.isClosed() || argb.length < width * height) {
            return;
        }
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int p = argb[row + x];
                // swap R and B to get 0xAABBGGRR
                image.setPixelABGR(x, y, (p & 0xFF00FF00) | ((p >> 16) & 0xFF) | ((p & 0xFF) << 16));
            }
        }
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        image.writeToGpuTexture(encoder, resources.texture());
        encoder.submit();
    }

    public com.mojang.renderpearl.api.textures.GpuTextureView textureView() {
        return resources.textureView();
    }

    public com.mojang.renderpearl.api.textures.GpuSampler sampler() {
        return resources.sampler();
    }

    @Override
    public void close() {
        resources.close();
        image.close();
    }
}
