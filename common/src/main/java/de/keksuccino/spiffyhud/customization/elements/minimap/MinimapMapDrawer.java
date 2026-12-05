package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import com.mojang.math.Matrix4f;

/**
 * Draws the terrain and the custom background of the minimap as textured quads that cover exactly the map area of the frame art.
 * This is the only part of the minimap that needs its own geometry, which works differently in every Minecraft version.
 */
final class MinimapMapDrawer {

    private MinimapMapDrawer() {
    }

    /**
     * @param quads The quads of {@link MinimapView#buildTerrainQuads(MinimapFrameArt, float, float, int, double, double)}.
     * @param color The tint of the terrain as ARGB color.
     */
    static void drawTerrain(@NotNull GuiGraphics graphics, float @NotNull [] quads, int x, int y, int width, int height, int color) {
        MinimapTerrainTexture texture = MinimapTerrainCache.INSTANCE.getTexture();
        if ((texture == null) || (quads.length == 0) || ((color >>> 24) == 0)) return;
        // The GUI batches some of its drawing, which has to happen first, or it would end up on top of the terrain
        graphics.flush();
        RenderSystem.setShaderTexture(0, texture.getId());
        drawQuads(graphics, quads, color);
    }

    /**
     * Draws quads with a texture, like the custom map background, which gets cut to the shape of the map this way.
     *
     * @param quads Quads in the format of {@link MinimapFrameArt#buildBackgroundQuads(float, float)}.
     * @param color The tint of the texture as ARGB color.
     */
    static void drawTexture(@NotNull GuiGraphics graphics, @NotNull ResourceLocation location, float @NotNull [] quads, int x, int y, int width, int height, int color) {
        if ((quads.length == 0) || ((color >>> 24) == 0)) return;
        graphics.flush();
        RenderSystem.setShaderTexture(0, location);
        drawQuads(graphics, quads, color);
    }

    /**
     * Draws the quads with the texture that is set as shader texture 0.
     */
    private static void drawQuads(@NotNull GuiGraphics graphics, float @NotNull [] quads, int color) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.enableBlend();
        Matrix4f matrix = graphics.pose().last().pose();
        int alpha = color >>> 24;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int o = 0; o < quads.length; o += 12) {
            builder.vertex(matrix, quads[o], quads[o + 1], 0.0F).uv(quads[o + 4], quads[o + 5]).color(red, green, blue, alpha).endVertex();
            builder.vertex(matrix, quads[o], quads[o + 3], 0.0F).uv(quads[o + 6], quads[o + 7]).color(red, green, blue, alpha).endVertex();
            builder.vertex(matrix, quads[o + 2], quads[o + 3], 0.0F).uv(quads[o + 8], quads[o + 9]).color(red, green, blue, alpha).endVertex();
            builder.vertex(matrix, quads[o + 2], quads[o + 1], 0.0F).uv(quads[o + 10], quads[o + 11]).color(red, green, blue, alpha).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
    }

}
