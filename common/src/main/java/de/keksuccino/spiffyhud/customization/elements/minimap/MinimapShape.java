package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.jetbrains.annotations.NotNull;
import java.util.Locale;

/**
 * The outline of the minimap. All shapes work with pixel masks in GUI pixels, so the frame art and the visible part of the map always line up pixel by pixel.
 */
public enum MinimapShape {

    RECTANGLE,
    CIRCLE;

    @NotNull
    public String getLocalizationKey() {
        return "spiffyhud.elements.minimap.shape." + this.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Returns the diameter of the circle of {@link #CIRCLE} in an area of the given size. The circle is always centered in the area.
     */
    public static int circleDiameter(int width, int height) {
        return Math.max(1, Math.min(width, height));
    }

    /**
     * Builds the mask of the whole minimap (frame included) for an area of the given size.
     *
     * @param cornerRadius The radius of rounded corners of {@link #RECTANGLE} in pixels. Circles ignore it.
     * @return One entry per pixel (row by row), {@code true} for pixels that belong to the minimap.
     */
    public boolean @NotNull [] buildOuterMask(int width, int height, int cornerRadius) {
        boolean[] mask = new boolean[width * height];
        if (this == CIRCLE) {
            int diameter = circleDiameter(width, height);
            float radius = diameter / 2.0F;
            float centerX = width / 2.0F;
            float centerY = height / 2.0F;
            // The small reduction keeps single pixels from sticking out at the four tips of the circle
            float radiusSq = (radius - 0.05F) * (radius - 0.05F);
            for (int y = 0; y < height; y++) {
                float dy = (y + 0.5F) - centerY;
                for (int x = 0; x < width; x++) {
                    float dx = (x + 0.5F) - centerX;
                    mask[y * width + x] = (dx * dx + dy * dy) <= radiusSq;
                }
            }
            return mask;
        }
        int radius = Math.max(0, Math.min(cornerRadius, Math.min(width, height) / 2));
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mask[y * width + x] = isInsideRoundedRectangle(x, y, width, height, radius);
            }
        }
        return mask;
    }

    private static boolean isInsideRoundedRectangle(int x, int y, int width, int height, int radius) {
        if (radius <= 0) return true;
        float cornerCenterX;
        float cornerCenterY;
        if (x < radius) {
            cornerCenterX = radius;
        } else if (x >= width - radius) {
            cornerCenterX = width - radius;
        } else {
            return true;
        }
        if (y < radius) {
            cornerCenterY = radius;
        } else if (y >= height - radius) {
            cornerCenterY = height - radius;
        } else {
            return true;
        }
        float dx = (x + 0.5F) - cornerCenterX;
        float dy = (y + 0.5F) - cornerCenterY;
        return (dx * dx + dy * dy) <= (radius * radius);
    }

    /**
     * Gives every pixel of the mask its distance to the outside of the mask, counted in steps between direct neighbors.<br>
     * Pixels at the border of the mask get 1, the pixels right inside of them get 2, and so on. Pixels outside the mask get 0.
     * Bands of the same distance are clean 1-pixel lines, which is what pixel art frames are made of.
     */
    public static int @NotNull [] computeDepth(boolean @NotNull [] mask, int width, int height) {
        int[] depth = new int[width * height];
        int[] queue = new int[width * height];
        int head = 0;
        int tail = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                if (!mask[i]) continue;
                boolean border = (x == 0) || (y == 0) || (x == width - 1) || (y == height - 1)
                        || !mask[i - 1] || !mask[i + 1] || !mask[i - width] || !mask[i + width];
                if (border) {
                    depth[i] = 1;
                    queue[tail++] = i;
                }
            }
        }
        while (head < tail) {
            int i = queue[head++];
            int x = i % width;
            int y = i / width;
            int next = depth[i] + 1;
            if ((x > 0) && mask[i - 1] && (depth[i - 1] == 0)) {
                depth[i - 1] = next;
                queue[tail++] = i - 1;
            }
            if ((x < width - 1) && mask[i + 1] && (depth[i + 1] == 0)) {
                depth[i + 1] = next;
                queue[tail++] = i + 1;
            }
            if ((y > 0) && mask[i - width] && (depth[i - width] == 0)) {
                depth[i - width] = next;
                queue[tail++] = i - width;
            }
            if ((y < height - 1) && mask[i + width] && (depth[i + width] == 0)) {
                depth[i + width] = next;
                queue[tail++] = i + width;
            }
        }
        return depth;
    }

}
