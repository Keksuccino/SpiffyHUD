package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.jetbrains.annotations.NotNull;
import java.util.Arrays;

/**
 * The pixel art of the frame of a minimap with a specific size, shape and design, plus the mask of the map area inside the frame.<br><br>
 *
 * The art is split into layers that get tinted with the colors of the element when they get drawn, so changing a color never needs new art:
 * <ul>
 *     <li>{@link #LAYER_BACKGROUND}: Fills the map area. Tinted with the map background color. Visible where the map has no terrain yet.</li>
 *     <li>{@link #LAYER_BODY}: The body of the frame. Tinted with the frame color.</li>
 *     <li>{@link #LAYER_SHADE}: Bevels, highlights and inner shadows as white and black with alpha. Never tinted.</li>
 *     <li>{@link #LAYER_OUTLINE}: The outline of the frame. Tinted with the frame outline color.</li>
 *     <li>{@link #LAYER_DETAIL}: Ornaments and trims of the design. Tinted with the frame detail color.</li>
 * </ul>
 * One pixel of the art is one GUI pixel, like all other HUD textures of Minecraft.
 */
public final class MinimapFrameArt {

    public static final int LAYER_BACKGROUND = 0;
    public static final int LAYER_BODY = 1;
    public static final int LAYER_SHADE = 2;
    public static final int LAYER_OUTLINE = 3;
    public static final int LAYER_DETAIL = 4;
    public static final int LAYER_COUNT = 5;

    /** Light comes from the top and a bit from the left, like on most GUI textures of Minecraft. */
    private static final float LIGHT_X = -0.45F;
    private static final float LIGHT_Y = -0.893F;

    public final int width;
    public final int height;
    @NotNull
    public final MinimapShape shape;
    /** The thickness of the frame in pixels. The map area starts right after it. */
    public final int inset;
    /** The layers, each one ARGB pixel per entry, row by row. */
    public final int @NotNull [] @NotNull [] layers;
    /** The first pixel of the map area per row. Rows without map area have the same start and end. */
    public final int @NotNull [] spanStart;
    /** The pixel after the last pixel of the map area per row. */
    public final int @NotNull [] spanEnd;
    /**
     * The map area as rectangles, 4 numbers each: left, top, right and bottom, relative to the top-left corner of the art.
     * Rows next to each other with the same span share one rectangle, so a rectangular map area is one rectangle and a circle is about one per row.
     */
    public final int @NotNull [] mapRectangles;

    private final int[] depth;
    private final boolean[] mapMask;

    private MinimapFrameArt(int width, int height, @NotNull MinimapShape shape, int inset, int @NotNull [] depth) {
        this.width = width;
        this.height = height;
        this.shape = shape;
        this.inset = inset;
        this.depth = depth;
        this.layers = new int[LAYER_COUNT][width * height];
        this.mapMask = new boolean[width * height];
        this.spanStart = new int[height];
        this.spanEnd = new int[height];
        for (int y = 0; y < height; y++) {
            int start = -1;
            int end = -1;
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                if (depth[i] > inset) {
                    this.mapMask[i] = true;
                    if (start < 0) start = x;
                    end = x + 1;
                }
            }
            this.spanStart[y] = Math.max(0, start);
            this.spanEnd[y] = Math.max(0, end);
        }
        this.mapRectangles = this.mergeSpans();
    }

    private int @NotNull [] mergeSpans() {
        int[] rectangles = new int[4 * Math.max(1, this.height)];
        int count = 0;
        int y = 0;
        while (y < this.height) {
            int start = this.spanStart[y];
            int end = this.spanEnd[y];
            if (end <= start) {
                y++;
                continue;
            }
            int rowEnd = y + 1;
            while ((rowEnd < this.height) && (this.spanStart[rowEnd] == start) && (this.spanEnd[rowEnd] == end)) rowEnd++;
            rectangles[count * 4] = start;
            rectangles[count * 4 + 1] = y;
            rectangles[count * 4 + 2] = end;
            rectangles[count * 4 + 3] = rowEnd;
            count++;
            y = rowEnd;
        }
        return Arrays.copyOf(rectangles, count * 4);
    }

    /**
     * Builds quads that cover exactly the map area, with texture coordinates that stretch a texture over the whole art.
     * They draw custom map background textures in the shape of the map.
     *
     * @param originX The GUI position of the left edge of the art.
     * @param originY The GUI position of the top edge of the art.
     * @return 12 numbers per quad: the left, top, right and bottom edge, followed by U and V of the corners top-left, bottom-left, bottom-right and top-right.
     */
    public float @NotNull [] buildBackgroundQuads(float originX, float originY) {
        float[] quads = new float[this.mapRectangles.length * 3];
        for (int r = 0, o = 0; r < this.mapRectangles.length; r += 4, o += 12) {
            float u0 = this.mapRectangles[r] / (float) this.width;
            float v0 = this.mapRectangles[r + 1] / (float) this.height;
            float u1 = this.mapRectangles[r + 2] / (float) this.width;
            float v1 = this.mapRectangles[r + 3] / (float) this.height;
            quads[o] = originX + this.mapRectangles[r];
            quads[o + 1] = originY + this.mapRectangles[r + 1];
            quads[o + 2] = originX + this.mapRectangles[r + 2];
            quads[o + 3] = originY + this.mapRectangles[r + 3];
            quads[o + 4] = u0;
            quads[o + 5] = v0;
            quads[o + 6] = u0;
            quads[o + 7] = v1;
            quads[o + 8] = u1;
            quads[o + 9] = v1;
            quads[o + 10] = u1;
            quads[o + 11] = v0;
        }
        return quads;
    }

    /**
     * Paints the frame art.
     *
     * @param inset The thickness of the frame. Designs paint their frames for {@link MinimapDesign#frameThickness}, other values are for custom frame textures.
     * @param paintFrame If the frame of the design gets painted. Without it, only the background layer has pixels, for custom frame textures.
     */
    @NotNull
    public static MinimapFrameArt paint(int width, int height, @NotNull MinimapShape shape, @NotNull MinimapDesign design, int inset, boolean paintFrame) {
        width = Math.max(1, width);
        height = Math.max(1, height);
        inset = Math.max(0, inset);
        int cornerRadius = ((shape == MinimapShape.RECTANGLE) && paintFrame) ? design.cornerRadius : 0;
        boolean[] outerMask = shape.buildOuterMask(width, height, cornerRadius);
        int[] depth = MinimapShape.computeDepth(outerMask, width, height);
        MinimapFrameArt art = new MinimapFrameArt(width, height, shape, inset, depth);
        art.paintBackground(design);
        if (paintFrame) {
            switch (design) {
                case VANILLA -> art.paintVanillaFrame();
                case MODERN -> art.paintModernFrame();
                case COZY -> art.paintCozyFrame();
            }
        }
        return art;
    }

    /**
     * Returns if the pixel at the given position (relative to the top-left corner of the art) belongs to the map area.
     */
    public boolean isInsideMap(int x, int y) {
        if ((x < 0) || (y < 0) || (x >= this.width) || (y >= this.height)) return false;
        return this.mapMask[y * this.width + x];
    }

    public float getMapCenterX() {
        return this.width / 2.0F;
    }

    public float getMapCenterY() {
        return this.height / 2.0F;
    }

    /**
     * Returns the largest distance in pixels between the center of the map and a pixel of the map area.
     */
    public float getMaxMapRadius() {
        if (this.shape == MinimapShape.CIRCLE) {
            return Math.max(0.0F, MinimapShape.circleDiameter(this.width, this.height) / 2.0F - this.inset);
        }
        float halfWidth = Math.max(0.0F, this.width / 2.0F - this.inset);
        float halfHeight = Math.max(0.0F, this.height / 2.0F - this.inset);
        return (float) Math.sqrt(halfWidth * halfWidth + halfHeight * halfHeight);
    }

    /**
     * Moves a point that is outside the map area to the closest spot at its edge, keeping the direction from the center of the map.
     *
     * @param offsetX The horizontal distance of the point to the center of the map.
     * @param offsetY The vertical distance of the point to the center of the map.
     * @param margin How far the point has to stay away from the edge, like the radius of an icon.
     * @return The offset of the clamped point, {@code [x, y]}, which is the given offset when the point is inside the area already.
     */
    public float @NotNull [] clampToMapEdge(float offsetX, float offsetY, float margin) {
        if (this.shape == MinimapShape.CIRCLE) {
            float radius = Math.max(0.0F, MinimapShape.circleDiameter(this.width, this.height) / 2.0F - this.inset - margin);
            float distance = (float) Math.sqrt(offsetX * offsetX + offsetY * offsetY);
            if (distance <= radius || distance <= 0.0F) return new float[]{offsetX, offsetY};
            float scale = radius / distance;
            return new float[]{offsetX * scale, offsetY * scale};
        }
        float halfWidth = Math.max(0.0F, this.width / 2.0F - this.inset - margin);
        float halfHeight = Math.max(0.0F, this.height / 2.0F - this.inset - margin);
        float scale = 1.0F;
        if (Math.abs(offsetX) > halfWidth) scale = Math.min(scale, halfWidth / Math.abs(offsetX));
        if (Math.abs(offsetY) > halfHeight) scale = Math.min(scale, halfHeight / Math.abs(offsetY));
        return new float[]{offsetX * scale, offsetY * scale};
    }

    /**
     * Returns where a line from the center of the minimap in the given direction crosses the middle of the frame, as offset from the center.
     * This is where the badges of the cardinal directions sit.
     */
    public float @NotNull [] pointOnFrame(float directionX, float directionY) {
        float length = (float) Math.sqrt(directionX * directionX + directionY * directionY);
        if (length <= 0.0F) return new float[]{0.0F, 0.0F};
        float dx = directionX / length;
        float dy = directionY / length;
        float bandMiddle = Math.max(0.5F, this.inset / 2.0F);
        if (this.shape == MinimapShape.CIRCLE) {
            float radius = MinimapShape.circleDiameter(this.width, this.height) / 2.0F - bandMiddle;
            return new float[]{dx * radius, dy * radius};
        }
        float halfWidth = Math.max(0.0F, this.width / 2.0F - bandMiddle);
        float halfHeight = Math.max(0.0F, this.height / 2.0F - bandMiddle);
        float scale = Float.MAX_VALUE;
        if (Math.abs(dx) > 1.0E-6F) scale = Math.min(scale, halfWidth / Math.abs(dx));
        if (Math.abs(dy) > 1.0E-6F) scale = Math.min(scale, halfHeight / Math.abs(dy));
        return new float[]{dx * scale, dy * scale};
    }

    // ------------------------------------------------------------------------------------------------
    // Painting
    // ------------------------------------------------------------------------------------------------

    private void paintBackground(@NotNull MinimapDesign design) {
        int[] background = this.layers[LAYER_BACKGROUND];
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                int i = y * this.width + x;
                if (!this.mapMask[i]) continue;
                switch (design) {
                    // The slots of the hotbar have a fine, dark noise
                    case VANILLA -> background[i] = gray(0xE6 + (int) (noise(x, y, 11) * 0x19));
                    case MODERN -> background[i] = gray(0xFF);
                    // Parchment with a few darker fibers
                    case COZY -> background[i] = (noise(x, y, 23) < 0.035F) ? gray(0xDC) : gray(0xF0 + (int) (noise(x, y, 29) * 0x0F));
                }
            }
        }
    }

    /**
     * The stone frame of the hotbar: black outline, a light stone line that is lit from the top, a dark stone line, and a dark line inside.
     */
    private void paintVanillaFrame() {
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                int i = y * this.width + x;
                int d = this.depth[i];
                if (d == 0) continue;
                if (d == 1) {
                    this.layers[LAYER_OUTLINE][i] = 0xFFFFFFFF;
                } else if (d <= this.inset - 1) {
                    this.layers[LAYER_BODY][i] = 0xFFFFFFFF;
                    float lit = this.lighting(x, y);
                    float jitter = (noise(x, y, 3) - 0.5F) * 0.08F;
                    this.layers[LAYER_SHADE][i] = (lit > 0.0F) ? white(0.55F * lit + jitter) : black(0.18F * -lit + jitter);
                } else if (d <= this.inset) {
                    this.layers[LAYER_DETAIL][i] = gray(0xE2 + (int) (noise(x, y, 5) * 0x1D));
                } else if (d == this.inset + 1) {
                    this.layers[LAYER_SHADE][i] = black(0.6F);
                }
            }
        }
    }

    /**
     * A slim dark glass frame: outline, a body line with a rim light at the top, accent brackets at the corners (rectangles) and
     * accent ticks at the four sides, and a soft shadow that falls on the map.
     */
    private void paintModernFrame() {
        boolean circle = (this.shape == MinimapShape.CIRCLE);
        int centerLowX = (this.width - 1) / 2;
        int centerHighX = this.width / 2;
        int centerLowY = (this.height - 1) / 2;
        int centerHighY = this.height / 2;
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                int i = y * this.width + x;
                int d = this.depth[i];
                if (d == 0) continue;
                if (d == 1) {
                    this.layers[LAYER_OUTLINE][i] = 0xFFFFFFFF;
                } else if (d <= this.inset) {
                    this.layers[LAYER_BODY][i] = 0xFFFFFFFF;
                    float lit = this.lighting(x, y);
                    this.layers[LAYER_SHADE][i] = (lit > 0.0F) ? white(0.26F * lit) : black(0.3F * -lit);
                    if (!circle && this.isNearCorner(x, y, 8)) {
                        this.layers[LAYER_DETAIL][i] = 0xFFFFFFFF;
                    }
                } else {
                    int insideDepth = d - this.inset;
                    if (insideDepth == 1) this.layers[LAYER_SHADE][i] = black(0.42F);
                    if (insideDepth == 2) this.layers[LAYER_SHADE][i] = black(0.22F);
                    if (insideDepth == 3) this.layers[LAYER_SHADE][i] = black(0.09F);
                }
                // Ticks at the middle of the four sides, reaching one pixel into the map
                if ((d >= this.inset) && (d <= this.inset + 1)) {
                    boolean onVerticalAxis = (x == centerLowX) || (x == centerHighX);
                    boolean onHorizontalAxis = (y == centerLowY) || (y == centerHighY);
                    boolean nearVerticalEdge = (y < this.height / 4) || (y >= this.height - this.height / 4);
                    boolean nearHorizontalEdge = (x < this.width / 4) || (x >= this.width - this.width / 4);
                    if ((onVerticalAxis && nearVerticalEdge) || (onHorizontalAxis && nearHorizontalEdge)) {
                        this.layers[LAYER_DETAIL][i] = 0xFFFFFFFF;
                        this.layers[LAYER_SHADE][i] = 0;
                    }
                }
            }
        }
    }

    /**
     * A wooden picture frame: outline, three lines of wood with grain that runs along the frame, mitered joints at the corners
     * (rectangles) or joints between eight segments (circles), brass rivets, a brass trim inside, and a shadow that falls on the map.
     */
    private void paintCozyFrame() {
        boolean circle = (this.shape == MinimapShape.CIRCLE);
        int woodEnd = this.inset - 1;
        float centerX = this.width / 2.0F;
        float centerY = this.height / 2.0F;
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                int i = y * this.width + x;
                int d = this.depth[i];
                if (d == 0) continue;
                float lit = this.lighting(x, y);
                if (d == 1) {
                    this.layers[LAYER_OUTLINE][i] = 0xFFFFFFFF;
                } else if (d <= woodEnd) {
                    float along;
                    boolean joint;
                    if (circle) {
                        float dx = (x + 0.5F) - centerX;
                        float dy = (y + 0.5F) - centerY;
                        float radius = (float) Math.sqrt(dx * dx + dy * dy);
                        double angle = Math.atan2(dy, dx);
                        along = (float) (angle * radius);
                        // Joints between eight segments, turned by half a segment so they never hide under a badge or rivet
                        double segment = Math.PI / 4.0D;
                        double fromJoint = Math.abs(Math.IEEEremainder(angle - segment / 2.0D, segment));
                        joint = (fromJoint * radius) < 0.55D;
                    } else {
                        float left = x;
                        float right = this.width - 1 - x;
                        float top = y;
                        float bottom = this.height - 1 - y;
                        float horizontal = Math.min(left, right);
                        float vertical = Math.min(top, bottom);
                        joint = (horizontal == vertical);
                        along = (vertical < horizontal) ? x : y;
                    }
                    int value = (d == 2) ? 0xFF : (d == 3) ? 0xEA : 0xD6;
                    int grainSegment = (int) Math.floor((along + d * 7.0F) / 4.0F);
                    float grain = hash01(grainSegment, d, 41);
                    if (grain < 0.06F) {
                        value -= 0x34;
                    } else if (grain < 0.38F) {
                        value -= 0x18;
                    }
                    if (joint) value = 0x9C;
                    this.layers[LAYER_BODY][i] = gray(value);
                    this.layers[LAYER_SHADE][i] = (lit > 0.0F) ? white(0.2F * lit) : black(0.26F * -lit);
                } else if (d <= this.inset) {
                    int value = (lit > 0.25F) ? 0xFF : (lit < -0.25F) ? 0xA6 : 0xD2;
                    this.layers[LAYER_DETAIL][i] = gray(value);
                } else {
                    int insideDepth = d - this.inset;
                    if (insideDepth == 1) this.layers[LAYER_SHADE][i] = black(0.45F);
                    if (insideDepth == 2) this.layers[LAYER_SHADE][i] = black(0.18F);
                }
            }
        }
        this.paintCozyRivets(circle);
    }

    private void paintCozyRivets(boolean circle) {
        int woodMiddle = Math.max(2, (this.inset + 1) / 2);
        if (circle) {
            float centerX = this.width / 2.0F;
            float centerY = this.height / 2.0F;
            float radius = MinimapShape.circleDiameter(this.width, this.height) / 2.0F - woodMiddle - 0.5F;
            for (int k = 0; k < 4; k++) {
                double angle = Math.PI / 4.0D + k * Math.PI / 2.0D;
                int rivetX = Math.round(centerX + (float) (Math.cos(angle) * radius) - 1.0F);
                int rivetY = Math.round(centerY + (float) (Math.sin(angle) * radius) - 1.0F);
                this.paintRivet(rivetX, rivetY);
            }
            return;
        }
        int near = woodMiddle - 1;
        this.paintRivet(near, near);
        this.paintRivet(this.width - near - 2, near);
        this.paintRivet(near, this.height - near - 2);
        this.paintRivet(this.width - near - 2, this.height - near - 2);
    }

    private void paintRivet(int x, int y) {
        this.setDetail(x, y, 0xFF);
        this.setDetail(x + 1, y, 0xCC);
        this.setDetail(x, y + 1, 0xCC);
        this.setDetail(x + 1, y + 1, 0x8A);
    }

    private void setDetail(int x, int y, int value) {
        if ((x < 0) || (y < 0) || (x >= this.width) || (y >= this.height)) return;
        int i = y * this.width + x;
        if (this.depth[i] == 0) return;
        this.layers[LAYER_DETAIL][i] = gray(value);
        this.layers[LAYER_SHADE][i] = 0;
    }

    private boolean isNearCorner(int x, int y, int distance) {
        boolean nearSide = (x < distance) || (x >= this.width - distance);
        boolean nearTopOrBottom = (y < distance) || (y >= this.height - distance);
        return nearSide && nearTopOrBottom;
    }

    /**
     * Returns how much the pixel faces the light, from -1 (away from it) to 1 (right at it), based on the direction the frame faces at the pixel.
     */
    private float lighting(int x, int y) {
        float normalX;
        float normalY;
        if (this.shape == MinimapShape.CIRCLE) {
            normalX = (x + 0.5F) - this.width / 2.0F;
            normalY = (y + 0.5F) - this.height / 2.0F;
        } else {
            float reach = this.inset + 1.0F;
            float left = x + 0.5F;
            float right = this.width - x - 0.5F;
            float top = y + 0.5F;
            float bottom = this.height - y - 0.5F;
            normalX = (left < right) ? -Math.max(0.0F, reach - left) : Math.max(0.0F, reach - right);
            normalY = (top < bottom) ? -Math.max(0.0F, reach - top) : Math.max(0.0F, reach - bottom);
        }
        float length = (float) Math.sqrt(normalX * normalX + normalY * normalY);
        if (length <= 0.0F) return 0.0F;
        return (normalX * LIGHT_X + normalY * LIGHT_Y) / length;
    }

    private static int gray(int value) {
        int v = Math.max(0, Math.min(255, value));
        return 0xFF000000 | (v << 16) | (v << 8) | v;
    }

    private static int white(float alpha) {
        return (alphaByte(alpha) << 24) | 0x00FFFFFF;
    }

    private static int black(float alpha) {
        return alphaByte(alpha) << 24;
    }

    private static int alphaByte(float alpha) {
        return Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
    }

    private static float noise(int x, int y, int seed) {
        return hash01(x, y, seed);
    }

    /**
     * A stable pseudo random number from 0 to 1 for the given values, so the art looks the same every time it gets painted.
     */
    static float hash01(int a, int b, int seed) {
        int h = a * 374761393 + b * 668265263 + seed * 1274126177;
        h = (h ^ (h >>> 13)) * 1103515245;
        h ^= (h >>> 16);
        return (h & 0xFFFF) / 65535.0F;
    }

}
