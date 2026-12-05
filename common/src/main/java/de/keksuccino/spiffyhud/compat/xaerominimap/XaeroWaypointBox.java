package de.keksuccino.spiffyhud.compat.xaerominimap;

import net.minecraft.client.gui.Font;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

/**
 * Draws a waypoint of Xaero's Minimap the way Xaero's Minimap shows it, in the pixel art style of the SpiffyHUD designs:
 * a box in the waypoint color with the symbol of the waypoint in it, an outline, a highlight in the top-left corner and a darker right and bottom edge.
 * Minimaps and compasses with a design draw their waypoints with it.
 */
public final class XaeroWaypointBox {

    /** The height of a box in pixels, outline included. */
    public static final int HEIGHT = 11;
    private static final int MIN_INNER_WIDTH = 7;
    /** The shade and the highlight match the 'M' and 'H' pixels of the icons of the designs. */
    private static final int SHADE = 0xB4;
    private static final int HIGHLIGHT = 0x99FFFFFF;
    /** Text with less alpha than this would get drawn fully opaque by the font of older Minecraft versions. */
    private static final int MIN_TEXT_ALPHA = 4;

    private XaeroWaypointBox() {
    }

    /**
     * Returns the width of the box of the given symbol in pixels, outline included. Longer symbols make the box wider.
     */
    public static int getWidth(@NotNull Font font, @NotNull String symbol) {
        // Like the direction badges of minimaps, the box leaves one pixel of room around the glyphs inside its outline
        return Math.max(MIN_INNER_WIDTH, getGlyphWidth(font, symbol) + 2) + 2;
    }

    /**
     * Draws the box with its top-left corner at 0, 0 of the current pose, one pixel per unit.
     *
     * @param color The waypoint color, opaque.
     * @param outlineColor The outline color, with the opacity of the element already applied.
     * @param roundCorners If the corners of the outline get left out, for designs with round icons.
     * @param opacity The opacity of the element, from 0 to 1.
     */
    public static void draw(@NotNull GuiGraphics graphics, @NotNull Font font, @NotNull String symbol, int color, int outlineColor, boolean roundCorners, float opacity) {
        int width = getWidth(font, symbol);
        if (roundCorners) {
            graphics.fill(1, 0, width - 1, 1, outlineColor);
            graphics.fill(1, HEIGHT - 1, width - 1, HEIGHT, outlineColor);
            graphics.fill(0, 1, 1, HEIGHT - 1, outlineColor);
            graphics.fill(width - 1, 1, width, HEIGHT - 1, outlineColor);
        } else {
            graphics.fill(0, 0, width, HEIGHT, outlineColor);
        }
        int shade = applyOpacity(multiplyRgb(color, SHADE), opacity);
        graphics.fill(1, 1, width - 1, HEIGHT - 1, applyOpacity(color, opacity));
        graphics.fill(width - 2, 2, width - 1, HEIGHT - 1, shade);
        graphics.fill(1, HEIGHT - 2, width - 2, HEIGHT - 1, shade);
        graphics.fill(1, 1, 2, 2, applyOpacity(HIGHLIGHT, opacity));
        int glyphWidth = getGlyphWidth(font, symbol);
        int symbolColor = applyOpacity(XaeroWaypoint.getSymbolColor(color), opacity);
        if ((glyphWidth > 0) && ((symbolColor >>> 24) >= MIN_TEXT_ALPHA)) {
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(1 + Math.round((width - 2 - glyphWidth) / 2.0F), 2, 0.0F);
            graphics.drawString(font, symbol, 0, 0, symbolColor, false);
            pose.popPose();
        }
    }

    private static int getGlyphWidth(@NotNull Font font, @NotNull String symbol) {
        // Glyphs are 7 pixels high and have one pixel of spacing on their right, which does not count for centering
        return symbol.isEmpty() ? 0 : Math.max(0, font.width(symbol) - 1);
    }

    private static int multiplyRgb(int argb, int factor) {
        int red = ((argb >> 16) & 0xFF) * factor / 0xFF;
        int green = ((argb >> 8) & 0xFF) * factor / 0xFF;
        int blue = (argb & 0xFF) * factor / 0xFF;
        return (argb & 0xFF000000) | (red << 16) | (green << 8) | blue;
    }

    private static int applyOpacity(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round((argb >>> 24) * opacity)));
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }

}
