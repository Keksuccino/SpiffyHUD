package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Turns the painted art of the designs into textures and keeps them, so the art only gets painted when the size, shape or design of an element changes.
 * Minimaps and compasses share the art.<br>
 * Frame textures of sizes that are not in use anymore get released when too many of them pile up, like while somebody resizes an element in the editor.
 */
public final class MinimapTextures {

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
    public static FrameTexture getFrame(int width, int height, @NotNull MinimapShape shape, @NotNull MinimapDesign design, int inset, boolean paintFrame) {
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
    public static IconTexture getIcons(@NotNull MinimapDesign design) {
        IconTexture icons = ICONS.get(design);
        if (icons == null) {
            MinimapIconAtlas atlas = MinimapIconAtlas.paint(design);
            ResourceLocation location = upload("minimap/icons_" + design.name().toLowerCase(Locale.ROOT), atlas.getPixels(), MinimapIconAtlas.WIDTH, MinimapIconAtlas.HEIGHT);
            icons = new IconTexture(atlas, location);
            ICONS.put(design, icons);
        }
        return icons;
    }

    /**
     * Draws a part of a texture, tinted with the given ARGB color.
     */
    public static void blit(@NotNull GuiGraphics graphics, @NotNull ResourceLocation location, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color) {
        // Older versions tint textures with the shader color, which needs blending for the alpha of the color
        RenderSystem.enableBlend();
        graphics.setColor(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F);
        graphics.blit(location, x, y, u, v, width, height, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @NotNull
    private static ResourceLocation upload(@NotNull String path, int @NotNull [] pixels, int width, int height) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, MinimapTerrainTexture.toAbgr(pixels[y * width + x]));
            }
        }
        ResourceLocation location = new ResourceLocation("spiffyhud", path);
        Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
        return location;
    }

    private record FrameKey(int width, int height, @NotNull MinimapShape shape, @NotNull MinimapDesign design, int inset, boolean paintFrame) {
    }

    /**
     * The art of a frame and its texture, which has the layers of the art stacked from top to bottom.
     */
    public record FrameTexture(@NotNull MinimapFrameArt art, @NotNull ResourceLocation location) {

        /**
         * Draws one layer of the art with its top-left corner at the given position, tinted with the given ARGB color.
         */
        public void blitLayer(@NotNull GuiGraphics graphics, int layer, int x, int y, int color) {
            if ((color >>> 24) == 0) return;
            blit(graphics, this.location, x, y, 0.0F, (float) (layer * this.art.height), this.art.width, this.art.height, this.art.width, this.art.height * MinimapFrameArt.LAYER_COUNT, color);
        }

    }

    public record IconTexture(@NotNull MinimapIconAtlas atlas, @NotNull ResourceLocation location) {

        /**
         * Draws one layer of an icon with its top-left corner at the given position, tinted with the given ARGB color.
         */
        public void blitLayer(@NotNull GuiGraphics graphics, @NotNull MinimapIconAtlas.Icon icon, int layer, int x, int y, int color) {
            if ((color >>> 24) == 0) return;
            blit(graphics, this.location, x, y, MinimapIconAtlas.getU(layer), MinimapIconAtlas.getV(icon), this.atlas.getIconWidth(icon), this.atlas.getIconHeight(icon), MinimapIconAtlas.WIDTH, MinimapIconAtlas.HEIGHT, color);
        }

        /**
         * Draws an icon with its top-left corner at the given position: its body in the given color, its highlights and its outline.
         *
         * @param white White with the opacity of the element, for the highlights.
         */
        public void blitIcon(@NotNull GuiGraphics graphics, @NotNull MinimapIconAtlas.Icon icon, int x, int y, int color, int outlineColor, int white) {
            this.blitLayer(graphics, icon, MinimapIconAtlas.LAYER_FILL, x, y, color);
            this.blitLayer(graphics, icon, MinimapIconAtlas.LAYER_SHADE, x, y, white);
            this.blitLayer(graphics, icon, MinimapIconAtlas.LAYER_OUTLINE, x, y, outlineColor);
        }

    }

}
