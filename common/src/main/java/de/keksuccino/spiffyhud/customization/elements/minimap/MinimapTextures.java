package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Turns the painted art of the minimap into textures and keeps them, so the art only gets painted when the size, shape or design of a minimap changes.<br>
 * Frame textures of sizes that are not in use anymore get released when too many of them pile up, like while somebody resizes a minimap in the editor.
 */
final class MinimapTextures {

    private static final int MAX_FRAME_TEXTURES = 16;
    private static final Map<FrameKey, FrameTexture> FRAMES = new LinkedHashMap<>(MAX_FRAME_TEXTURES, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<FrameKey, FrameTexture> eldest) {
            if (this.size() > MAX_FRAME_TEXTURES) {
                Minecraft.getInstance().getTextureManager().release(eldest.getValue().location());
                return true;
            }
            return false;
        }
    };
    private static final Map<MinimapDesign, IconTexture> ICONS = new EnumMap<>(MinimapDesign.class);
    private static int nextFrameId = 0;

    private MinimapTextures() {
    }

    @NotNull
    static FrameTexture getFrame(int width, int height, @NotNull MinimapShape shape, @NotNull MinimapDesign design, int inset, boolean paintFrame) {
        FrameKey key = new FrameKey(width, height, shape, design, inset, paintFrame);
        FrameTexture frame = FRAMES.get(key);
        if (frame == null) {
            MinimapFrameArt art = MinimapFrameArt.paint(width, height, shape, design, inset, paintFrame);
            int[] stacked = new int[art.width * art.height * MinimapFrameArt.LAYER_COUNT];
            for (int layer = 0; layer < MinimapFrameArt.LAYER_COUNT; layer++) {
                System.arraycopy(art.layers[layer], 0, stacked, layer * art.width * art.height, art.width * art.height);
            }
            ResourceLocation location = upload("minimap/frame_" + (nextFrameId++), stacked, art.width, art.height * MinimapFrameArt.LAYER_COUNT);
            frame = new FrameTexture(art, location);
            FRAMES.put(key, frame);
        }
        return frame;
    }

    @NotNull
    static IconTexture getIcons(@NotNull MinimapDesign design) {
        IconTexture icons = ICONS.get(design);
        if (icons == null) {
            MinimapIconAtlas atlas = MinimapIconAtlas.paint(design);
            ResourceLocation location = upload("minimap/icons_" + design.name().toLowerCase(Locale.ROOT), atlas.getPixels(), MinimapIconAtlas.WIDTH, MinimapIconAtlas.HEIGHT);
            icons = new IconTexture(atlas, location);
            ICONS.put(design, icons);
        }
        return icons;
    }

    @NotNull
    private static ResourceLocation upload(@NotNull String path, int @NotNull [] pixels, int width, int height) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, MinimapTerrainTexture.toAbgr(pixels[y * width + x]));
            }
        }
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath("spiffyhud", path);
        Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
        return location;
    }

    private record FrameKey(int width, int height, @NotNull MinimapShape shape, @NotNull MinimapDesign design, int inset, boolean paintFrame) {
    }

    /**
     * The art of a frame and its texture, which has the layers of the art stacked from top to bottom.
     */
    record FrameTexture(@NotNull MinimapFrameArt art, @NotNull ResourceLocation location) {
    }

    record IconTexture(@NotNull MinimapIconAtlas atlas, @NotNull ResourceLocation location) {
    }

}
