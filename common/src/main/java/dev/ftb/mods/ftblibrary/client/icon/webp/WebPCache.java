package dev.ftb.mods.ftblibrary.client.icon.webp;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.icon.webp.WebPAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads and caches parsed WebP images (from resource packs, files or URLs) off the render thread.
 */
public final class WebPCache {
    private static final int MAX_BYTES = 16 * 1024 * 1024;
    private static final int TIMEOUT_MS = 10_000;

    private static final ExecutorService LOADER = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "FTBLibrary WebP loader");
        t.setDaemon(true);
        return t;
    });
    private static final Map<String, Entry> ENTRIES = new ConcurrentHashMap<>();

    private WebPCache() {
    }

    /**
     * Get (starting a load if necessary) the cache entry for a resource id or URI.
     */
    public static Entry get(Identifier id, @Nullable URI uri) {
        String key = uri != null ? uri.toString() : id.toString();
        return ENTRIES.computeIfAbsent(key, k -> {
            Entry entry = new Entry();
            LOADER.execute(() -> entry.load(id, uri));
            return entry;
        });
    }

    /**
     * Forget everything, e.g. on resource reload. Existing entries' textures are the owners' responsibility.
     */
    public static void clear() {
        ENTRIES.clear();
    }

    private static byte[] readAll(InputStream in) throws IOException {
        try (in) {
            byte[] data = in.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) {
                throw new IOException("WebP file too large");
            }
            return data;
        }
    }

    public static class Entry {
        private volatile @Nullable WebPAnimation animation;
        private volatile boolean failed;
        private @Nullable Identifier firstFrameId;

        private void load(Identifier id, @Nullable URI uri) {
            try {
                byte[] data;
                if (uri != null) {
                    URLConnection conn = uri.toURL().openConnection(Minecraft.getInstance().getProxy());
                    conn.setConnectTimeout(TIMEOUT_MS);
                    conn.setReadTimeout(TIMEOUT_MS);
                    data = readAll(conn.getInputStream());
                } else {
                    data = readAll(Minecraft.getInstance().getResourceManager().getResource(id).orElseThrow().open());
                }
                animation = WebPAnimation.parse(data);
            } catch (Exception e) {
                FTBLibrary.LOGGER.warn("Failed to load WebP image {}: {}", uri != null ? uri : id, e.toString());
                failed = true;
            }
        }

        public @Nullable WebPAnimation getAnimation() {
            return animation;
        }

        public boolean isFailed() {
            return failed;
        }

        /**
         * @return the registered texture id of the (static) first frame, or null if not available (yet). Render thread only.
         */
        public @Nullable Identifier getFirstFrameTexture(Identifier id) {
            if (firstFrameId == null) {
                WebPAnimation anim = animation;
                if (anim == null) {
                    return null;
                }
                try {
                    int[] firstFrame = anim.decodeFirstFrame();
                    firstFrameId = id;
                    Minecraft.getInstance().getTextureManager().registerProvider(id,
                            new FirstFrameProvider(anim.getWidth(), anim.getHeight(), firstFrame));
                } catch (Exception e) {
                    FTBLibrary.LOGGER.warn("Failed to decode WebP image {}: {}", id, e.toString());
                    failed = true;
                    animation = null;
                    return null;
                }
            }
            return firstFrameId;
        }
    }

    private static final class FirstFrameProvider implements TextureProvider<FirstFrameResources, TextureResources> {
        private final int width;
        private final int height;
        private final int[] argb;

        private FirstFrameProvider(int width, int height, int[] argb) {
            this.width = width;
            this.height = height;
            this.argb = argb;
        }

        @Override
        public FirstFrameResources prepareState(net.minecraft.server.packs.resources.ResourceManager manager, Identifier id) {
            return createResources();
        }

        @Override
        public FirstFrameResources missingState() {
            return createResources();
        }

        private FirstFrameResources createResources() {
            NativeImage image = new NativeImage(width, height, false);
            for (int y = 0; y < height; y++) {
                int row = y * width;
                for (int x = 0; x < width; x++) {
                    int pixel = argb[row + x];
                    image.setPixelABGR(x, y, (pixel & 0xFF00FF00) | ((pixel >> 16) & 0xFF) | ((pixel & 0xFF) << 16));
                }
            }
            return new FirstFrameResources(image);
        }

        @Override
        public TextureResources createTexture(FirstFrameResources resources, Identifier id) {
            return TextureResources.from2dImage(() -> id.toString(), resources.image);
        }

        @Override
        public void dumpContents(Identifier id, java.nio.file.Path path, TextureResources handle) {
            handle.dumpContents(id, path);
        }

        @Override
        public void releaseTexture(TextureResources handle) {
            handle.close();
        }
    }

    private record FirstFrameResources(NativeImage image) implements TextureProvider.IntermediaryResources {
        @Override
        public void close() {
            image.close();
        }
    }
}
