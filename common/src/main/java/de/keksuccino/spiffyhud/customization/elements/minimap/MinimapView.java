package de.keksuccino.spiffyhud.customization.elements.minimap;

import java.util.Arrays;

/**
 * Converts between world positions and GUI positions on the minimap for one frame.<br><br>
 *
 * The map turns by {@link #rotationDegrees}: 0 means north is at the top. Turned maps keep the direction the player looks at the top,
 * which is a rotation of the player's yaw plus 180 degrees (Minecraft's yaw is 0 when looking south).
 * Screen Y grows downwards like world Z, so north-up maps need no flipping.
 */
public final class MinimapView {

    public final float centerX;
    public final float centerY;
    public final double worldX;
    public final double worldZ;
    public final float pixelsPerBlock;
    public final float rotationDegrees;
    private final double sin;
    private final double cos;

    public MinimapView(float centerX, float centerY, double worldX, double worldZ, float pixelsPerBlock, float rotationDegrees) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.worldX = worldX;
        this.worldZ = worldZ;
        this.pixelsPerBlock = Math.max(1.0E-4F, pixelsPerBlock);
        this.rotationDegrees = rotationDegrees;
        double radians = Math.toRadians(rotationDegrees);
        this.sin = Math.sin(radians);
        this.cos = Math.cos(radians);
    }

    /**
     * Returns the rotation of the map for the given yaw of the player.
     */
    public static float mapRotationDegrees(float playerYaw, boolean rotateWithPlayer) {
        if (!rotateWithPlayer) return 0.0F;
        return wrapDegrees(playerYaw + 180.0F);
    }

    /**
     * Returns how far the player arrow, which points up in its texture, has to turn clockwise on the screen to point where the player looks.
     */
    public static float arrowRotationDegrees(float playerYaw, float mapRotationDegrees) {
        return wrapDegrees(playerYaw + 180.0F - mapRotationDegrees);
    }

    /**
     * Returns the zoom that keeps the farthest pixel of the map within the given distance in blocks to the player.<br>
     * The terrain texture repeats itself, so the map must never show more blocks than the texture holds.
     *
     * @param pixelsPerBlock The zoom the user wants.
     * @param maxMapRadiusPixels The largest distance between the center of the map and a pixel of the map.
     * @param maxRadiusBlocks The largest distance in blocks the map may show.
     */
    public static float limitZoom(float pixelsPerBlock, float maxMapRadiusPixels, float maxRadiusBlocks) {
        if (!Float.isFinite(pixelsPerBlock) || (pixelsPerBlock <= 0.0F)) pixelsPerBlock = 1.0F;
        if (maxRadiusBlocks <= 0.0F) return pixelsPerBlock;
        return Math.max(pixelsPerBlock, maxMapRadiusPixels / maxRadiusBlocks);
    }

    public float toScreenX(double worldX, double worldZ) {
        double dx = worldX - this.worldX;
        double dz = worldZ - this.worldZ;
        return this.centerX + (float) ((dx * this.cos + dz * this.sin) * this.pixelsPerBlock);
    }

    public float toScreenY(double worldX, double worldZ) {
        double dx = worldX - this.worldX;
        double dz = worldZ - this.worldZ;
        return this.centerY + (float) ((-dx * this.sin + dz * this.cos) * this.pixelsPerBlock);
    }

    public double toWorldX(float screenX, float screenY) {
        return this.worldX + this.toWorldOffsetX(screenX, screenY);
    }

    public double toWorldZ(float screenX, float screenY) {
        return this.worldZ + this.toWorldOffsetZ(screenX, screenY);
    }

    /**
     * Returns how far the block at the given screen position is from the player on the X axis of the world.
     */
    public double toWorldOffsetX(float screenX, float screenY) {
        double dx = (screenX - this.centerX) / this.pixelsPerBlock;
        double dy = (screenY - this.centerY) / this.pixelsPerBlock;
        return dx * this.cos - dy * this.sin;
    }

    /**
     * Returns how far the block at the given screen position is from the player on the Z axis of the world.
     */
    public double toWorldOffsetZ(float screenX, float screenY) {
        double dx = (screenX - this.centerX) / this.pixelsPerBlock;
        double dy = (screenY - this.centerY) / this.pixelsPerBlock;
        return dx * this.sin + dy * this.cos;
    }

    /**
     * Builds the quads that cover the map area of the frame art, with the texture coordinates of the terrain texture at their corners.<br>
     * Rows of the map area that have the same span share one quad, so a rectangle is one quad and a circle needs about one quad per row.
     * The map turns, so every corner gets its own texture coordinate. They are exact, because turning and moving the map is linear.
     *
     * @param art The frame art with the map area.
     * @param originX The GUI position of the left edge of the art.
     * @param originY The GUI position of the top edge of the art.
     * @param textureSize The size of the repeating terrain texture in blocks.
     * @param baseU The texture coordinate of the player on the X axis, see {@link #toTextureCoordinate(double, int)}.
     * @param baseV The texture coordinate of the player on the Z axis.
     * @return 12 numbers per quad: the left, top, right and bottom edge, followed by U and V of the corners top-left, bottom-left, bottom-right and top-right.
     */
    public float[] buildTerrainQuads(MinimapFrameArt art, float originX, float originY, int textureSize, double baseU, double baseV) {
        float[] quads = new float[12 * Math.max(1, art.height)];
        int count = 0;
        int y = 0;
        while (y < art.height) {
            int start = art.spanStart[y];
            int end = art.spanEnd[y];
            if (end <= start) {
                y++;
                continue;
            }
            int rowEnd = y + 1;
            while ((rowEnd < art.height) && (art.spanStart[rowEnd] == start) && (art.spanEnd[rowEnd] == end)) rowEnd++;
            float left = originX + start;
            float right = originX + end;
            float top = originY + y;
            float bottom = originY + rowEnd;
            int o = count * 12;
            quads[o] = left;
            quads[o + 1] = top;
            quads[o + 2] = right;
            quads[o + 3] = bottom;
            this.putTextureCoordinates(quads, o + 4, left, top, textureSize, baseU, baseV);
            this.putTextureCoordinates(quads, o + 6, left, bottom, textureSize, baseU, baseV);
            this.putTextureCoordinates(quads, o + 8, right, bottom, textureSize, baseU, baseV);
            this.putTextureCoordinates(quads, o + 10, right, top, textureSize, baseU, baseV);
            count++;
            y = rowEnd;
        }
        return Arrays.copyOf(quads, count * 12);
    }

    /**
     * Returns the texture coordinate of a world coordinate in a texture that repeats itself every {@code textureSize} blocks.
     * Only the position within one repetition matters, which keeps the value small enough for float precision even far away from the world center.
     */
    public static double toTextureCoordinate(double worldCoordinate, int textureSize) {
        double floor = Math.floor(worldCoordinate);
        return (Math.floorMod((long) floor, (long) textureSize) + (worldCoordinate - floor)) / textureSize;
    }

    private void putTextureCoordinates(float[] target, int offset, float screenX, float screenY, int textureSize, double baseU, double baseV) {
        target[offset] = (float) (baseU + this.toWorldOffsetX(screenX, screenY) / textureSize);
        target[offset + 1] = (float) (baseV + this.toWorldOffsetZ(screenX, screenY) / textureSize);
    }

    /**
     * Returns the screen direction of a direction in the world, like north {@code (0, -1)}, as {@code [x, y]}.
     */
    public float[] toScreenDirection(double worldDirectionX, double worldDirectionZ) {
        return new float[]{(float) (worldDirectionX * this.cos + worldDirectionZ * this.sin), (float) (-worldDirectionX * this.sin + worldDirectionZ * this.cos)};
    }

    private static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0F;
        if (wrapped >= 180.0F) wrapped -= 360.0F;
        if (wrapped < -180.0F) wrapped += 360.0F;
        return wrapped;
    }

}
