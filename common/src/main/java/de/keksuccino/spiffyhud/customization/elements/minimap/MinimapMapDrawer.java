package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import de.keksuccino.fancymenu.util.rendering.GuiScissorUtil;
import de.keksuccino.spiffyhud.mixin.mixins.common.client.IMixinGuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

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
    static void drawTerrain(@NotNull GuiGraphicsExtractor graphics, float @NotNull [] quads, int x, int y, int width, int height, int color) {
        MinimapTerrainTexture texture = MinimapTerrainCache.INSTANCE.getTexture();
        if (texture == null) return;
        drawQuads(graphics, texture.getTextureView(), texture.getSampler(), quads, x, y, width, height, color);
    }

    /**
     * Draws quads with a texture, like the custom map background, which gets cut to the shape of the map this way.
     *
     * @param quads Quads in the format of {@link MinimapFrameArt#buildBackgroundQuads(float, float)}.
     * @param color The tint of the texture as ARGB color.
     */
    static void drawTexture(@NotNull GuiGraphicsExtractor graphics, @NotNull Identifier location, float @NotNull [] quads, int x, int y, int width, int height, int color) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(location);
        drawQuads(graphics, texture.getTextureView(), texture.getSampler(), quads, x, y, width, height, color);
    }

    private static void drawQuads(@NotNull GuiGraphicsExtractor graphics, @NotNull GpuTextureView textureView, @NotNull GpuSampler sampler, float @NotNull [] quads, int x, int y, int width, int height, int color) {
        if ((quads.length == 0) || ((color >>> 24) == 0)) return;
        Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        ScreenRectangle scissor = GuiScissorUtil.getActiveScissor(graphics);
        ScreenRectangle bounds = new ScreenRectangle(x, y, width, height).transformMaxBounds(pose);
        if (scissor != null) bounds = scissor.intersection(bounds);
        if (bounds == null) return;
        ((IMixinGuiGraphics) graphics).get_guiRenderState_Spiffy().addGuiElement(new TexturedQuadsRenderState(TextureSetup.singleTexture(textureView, sampler), pose, quads, color, scissor, bounds));
    }

    private record TexturedQuadsRenderState(@NotNull TextureSetup textureSetup, @NotNull Matrix3x2f pose, float @NotNull [] quads, int color, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

        @Override
        public void buildVertices(@NotNull VertexConsumer consumer) {
            for (int o = 0; o < this.quads.length; o += 12) {
                float left = this.quads[o];
                float top = this.quads[o + 1];
                float right = this.quads[o + 2];
                float bottom = this.quads[o + 3];
                consumer.addVertexWith2DPose(this.pose, left, top).setUv(this.quads[o + 4], this.quads[o + 5]).setColor(this.color);
                consumer.addVertexWith2DPose(this.pose, left, bottom).setUv(this.quads[o + 6], this.quads[o + 7]).setColor(this.color);
                consumer.addVertexWith2DPose(this.pose, right, bottom).setUv(this.quads[o + 8], this.quads[o + 9]).setColor(this.color);
                consumer.addVertexWith2DPose(this.pose, right, top).setUv(this.quads[o + 10], this.quads[o + 11]).setColor(this.color);
            }
        }

        @Override
        public @NotNull RenderPipeline pipeline() {
            return RenderPipelines.GUI_TEXTURED;
        }

    }

}
