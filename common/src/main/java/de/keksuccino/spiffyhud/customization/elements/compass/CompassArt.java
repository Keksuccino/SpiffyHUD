package de.keksuccino.spiffyhud.customization.elements.compass;

import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapFrameArt;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapIconAtlas;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapTextures;
import de.keksuccino.spiffyhud.util.rendering.SpiffyRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.NotNull;

/**
 * Draws the pixel art parts of compasses with a {@link CompassDesign} that has art: the framed panel, the needles, icons, distance labels and text.<br>
 * Everything gets drawn on whole pixels of the screen, with scales that cover every pixel of the art with the same number of screen pixels,
 * so the pixel art and the font stay crisp at every GUI scale.
 */
final class CompassArt {

    /** The gap between the bottom of the compass and its distance labels. */
    static final int LABEL_GAP = 2;
    /** The vanilla font draws capital letters and numbers 7 pixels high, plus a descender row that they don't use. */
    static final int GLYPH_HEIGHT = 7;
    /** Text with less alpha than this would get drawn fully opaque by the font of older Minecraft versions. */
    private static final int MIN_TEXT_ALPHA = 4;
    /** Labels get at least this background alpha, so they stay readable over the world when the background of the compass is see-through. */
    private static final int MIN_LABEL_BACKGROUND_ALPHA = 0xB0;
    private static final int[][] OUTLINE_OFFSETS = {{-1, 0}, {0, -1}, {1, 0}, {0, 1}, {-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

    private CompassArt() {
    }

    /**
     * Draws the background layer of the frame art, which fills the inside of the frame.
     */
    static void drawPanelBackground(@NotNull GuiGraphicsExtractor graphics, @NotNull MinimapTextures.FrameTexture frame, int x, int y, int backgroundColor) {
        frame.blitLayer(graphics, MinimapFrameArt.LAYER_BACKGROUND, x, y, backgroundColor);
    }

    static void drawPanelFrame(@NotNull GuiGraphicsExtractor graphics, @NotNull MinimapTextures.FrameTexture frame, int x, int y, int frameColor, int outlineColor, int detailColor, int white) {
        frame.blitLayer(graphics, MinimapFrameArt.LAYER_BODY, x, y, frameColor);
        frame.blitLayer(graphics, MinimapFrameArt.LAYER_SHADE, x, y, white);
        frame.blitLayer(graphics, MinimapFrameArt.LAYER_OUTLINE, x, y, outlineColor);
        frame.blitLayer(graphics, MinimapFrameArt.LAYER_DETAIL, x, y, detailColor);
    }

    /**
     * Draws a needle as two pointers: one that hangs down from the top edge of the compass and one that stands up on its bottom edge.
     * They belong to the frame, so they always have the pixel size of the frame.
     */
    static void drawPointers(@NotNull GuiGraphicsExtractor graphics, @NotNull MinimapTextures.IconTexture icons, float centerX, int top, int bottom, int color, int outlineColor, int white) {
        MinimapIconAtlas atlas = icons.atlas();
        int width = atlas.getIconWidth(MinimapIconAtlas.Icon.POINTER);
        int height = atlas.getIconHeight(MinimapIconAtlas.Icon.POINTER);
        int left = Math.round(centerX - width / 2.0F);
        icons.blitIcon(graphics, MinimapIconAtlas.Icon.POINTER, left, top, color, outlineColor, white);
        icons.blitIcon(graphics, MinimapIconAtlas.Icon.POINTER_UP, left, bottom - height, color, outlineColor, white);
    }

    static void drawIcon(@NotNull GuiGraphicsExtractor graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapIconAtlas.Icon icon, float centerX, float centerY, float scale, int color, int outlineColor, int white) {
        MinimapIconAtlas atlas = icons.atlas();
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(SpiffyRenderUtils.snapToPixel(centerX - atlas.getIconWidth(icon) * scale / 2.0F), SpiffyRenderUtils.snapToPixel(centerY - atlas.getIconHeight(icon) * scale / 2.0F));
        pose.scale(scale, scale);
        icons.blitIcon(graphics, icon, 0, 0, color, outlineColor, white);
        pose.popMatrix();
    }

    /**
     * Draws text with the middle of its visible glyphs at the given position.
     */
    static void drawCenteredText(@NotNull GuiGraphicsExtractor graphics, @NotNull Font font, @NotNull String text, float centerX, float centerY, float scale, int color, boolean outline, boolean shadow) {
        float left = centerX - getGlyphWidth(font, text) * scale / 2.0F;
        float top = centerY - GLYPH_HEIGHT * scale / 2.0F;
        drawText(graphics, font, text, left, top, scale, color, outline, shadow);
    }

    /**
     * Draws a distance label: the text on a small plate with the background color and the outline color of the compass,
     * so it stays readable over the world below the compass.
     *
     * @param top The top edge of the plate.
     * @param roundCorners If the corners of the outline get left out, for designs with round icons.
     */
    static void drawLabel(@NotNull GuiGraphicsExtractor graphics, @NotNull Font font, @NotNull String text, float centerX, float top, float scale, int textColor, int backgroundColor, int outlineColor, boolean roundCorners, boolean textOutline, boolean textShadow, float opacity) {
        int before = getLabelPaddingBefore(textOutline);
        int after = getLabelPaddingAfter(textOutline, textShadow);
        int width = 1 + before + getGlyphWidth(font, text) + after + 1;
        int height = 1 + before + GLYPH_HEIGHT + after + 1;
        int background = (backgroundColor & 0x00FFFFFF) | (Math.max(backgroundColor >>> 24, Math.round(MIN_LABEL_BACKGROUND_ALPHA * opacity)) << 24);
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(SpiffyRenderUtils.snapToPixel(centerX - width * scale / 2.0F), SpiffyRenderUtils.snapToPixel(top));
        pose.scale(scale, scale);
        if (roundCorners) {
            graphics.fill(1, 0, width - 1, 1, outlineColor);
            graphics.fill(1, height - 1, width - 1, height, outlineColor);
            graphics.fill(0, 1, 1, height - 1, outlineColor);
            graphics.fill(width - 1, 1, width, height - 1, outlineColor);
        } else {
            graphics.fill(0, 0, width, 1, outlineColor);
            graphics.fill(0, height - 1, width, height, outlineColor);
            graphics.fill(0, 1, 1, height - 1, outlineColor);
            graphics.fill(width - 1, 1, width, height - 1, outlineColor);
        }
        graphics.fill(1, 1, width - 1, height - 1, background);
        pose.popMatrix();
        drawText(graphics, font, text, SpiffyRenderUtils.snapToPixel(centerX - width * scale / 2.0F) + (1 + before) * scale, SpiffyRenderUtils.snapToPixel(top) + (1 + before) * scale, scale, textColor, textOutline, textShadow);
    }

    static float getLabelWidth(@NotNull Font font, @NotNull String text, float scale, boolean textOutline, boolean textShadow) {
        return (2 + getLabelPaddingBefore(textOutline) + getGlyphWidth(font, text) + getLabelPaddingAfter(textOutline, textShadow)) * scale;
    }

    static float getLabelHeight(float scale, boolean textOutline, boolean textShadow) {
        return (2 + getLabelPaddingBefore(textOutline) + GLYPH_HEIGHT + getLabelPaddingAfter(textOutline, textShadow)) * scale;
    }

    /**
     * Labels leave one pixel of room around their text, plus the pixel of its outline or shadow.
     */
    private static int getLabelPaddingBefore(boolean textOutline) {
        return textOutline ? 2 : 1;
    }

    private static int getLabelPaddingAfter(boolean textOutline, boolean textShadow) {
        return (textOutline || textShadow) ? 2 : 1;
    }

    /**
     * Draws a grade line one pixel wide, with a shadow like the one of the font if the design has shadows.
     */
    static void drawLine(@NotNull GuiGraphicsExtractor graphics, int x, int top, int bottom, int color, boolean shadow) {
        if (shadow) graphics.fill(x + 1, top + 1, x + 2, bottom + 1, getShadowColor(color));
        graphics.fill(x, top, x + 1, bottom, color);
    }

    /**
     * Draws text with the top-left corner of its first glyph at the given position.
     */
    private static void drawText(@NotNull GuiGraphicsExtractor graphics, @NotNull Font font, @NotNull String text, float left, float top, float scale, int color, boolean outline, boolean shadow) {
        if (text.isEmpty() || (scale <= 0.0F) || ((color >>> 24) < MIN_TEXT_ALPHA)) return;
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(SpiffyRenderUtils.snapToPixel(left), SpiffyRenderUtils.snapToPixel(top));
        pose.scale(scale, scale);
        if (outline) {
            int outlineColor = color & 0xFF000000;
            for (int[] offset : OUTLINE_OFFSETS) {
                graphics.text(font, text, offset[0], offset[1], outlineColor, false);
            }
        }
        graphics.text(font, text, 0, 0, color, shadow && !outline);
        pose.popMatrix();
    }

    private static int getGlyphWidth(@NotNull Font font, @NotNull String text) {
        // Glyphs have one pixel of spacing on their right, which is not part of the visible text
        return Math.max(0, font.width(text) - 1);
    }

    /**
     * Rounds the scale of text in the row of the single row layout down, so it never grows out of its row.
     * From the normal size on, the text sticks to whole sizes of the font, so designs whose rows are almost the same height show the same text size.
     */
    static float snapRowTextScale(float scale) {
        return snapRowTextScale(scale, Minecraft.getInstance().getWindow().getGuiScale());
    }

    static float snapRowTextScale(float scale, double guiScale) {
        return (scale >= 1.0F) ? (float) Math.floor(scale) : SpiffyRenderUtils.snapScaleDownToPixels(scale, guiScale);
    }

    /**
     * The color of the shadow of the font for the given color.
     */
    private static int getShadowColor(int argb) {
        return (argb & 0xFF000000) | ((argb & 0x00FCFCFC) >> 2);
    }

}
