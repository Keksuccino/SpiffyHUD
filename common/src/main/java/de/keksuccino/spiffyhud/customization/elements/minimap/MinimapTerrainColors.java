package de.keksuccino.spiffyhud.customization.elements.minimap;

/**
 * The color math of the terrain of the minimap. Holds no Minecraft classes, so the colors can get tested and previewed without the game.<br><br>
 *
 * Blocks get the colors of maps of Minecraft, except plants and water, which get the color of their biome, so swamps, jungles and oceans look different.
 * Height differences to the neighbors to the north and west shade the terrain like a relief that gets light from the north-west.
 */
public final class MinimapTerrainColors {

    /** Biome colors are made for textures, which are darker than the biome color, so the minimap darkens them a bit to match the map colors. */
    public static final float GRASS_FACTOR = 0.8F;
    public static final float FOLIAGE_FACTOR = 0.72F;
    public static final float WATER_FACTOR = 0.86F;
    /** Columns of walls in cave maps (like in the Nether) get this dark, so open ground stands out. */
    public static final float WALL_FACTOR = 0.42F;

    private static final int DEMO_WATER = 0x3F76E4;
    private static final int DEMO_GRASS = 0x91BD59;
    private static final int DEMO_FOLIAGE = 0x77AB2F;
    private static final int DEMO_SAND = 0xE3D6A0;
    private static final int DEMO_STONE = 0x707070;
    private static final int DEMO_SNOW = 0xF4F8FF;
    private static final int DEMO_PATH = 0x94784A;
    private static final int DEMO_SEA_LEVEL = 62;

    private MinimapTerrainColors() {
    }

    /**
     * Multiplies the color channels of an RGB color with the factor and returns it as opaque ARGB color.
     */
    public static int shade(int rgb, float factor) {
        int r = clampChannel(((rgb >> 16) & 0xFF) * factor);
        int g = clampChannel(((rgb >> 8) & 0xFF) * factor);
        int b = clampChannel((rgb & 0xFF) * factor);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /**
     * Returns the brightness factor of a column from the height differences to its neighbors to the north and west.
     * Slopes that face the light get brighter, slopes that face away get darker, and flat ground stays a bit below full brightness.
     */
    public static float reliefFactor(int height, int northHeight, int westHeight) {
        float slope = (height - northHeight) + (height - westHeight) * 0.5F;
        return clamp(0.9F + slope * 0.07F, 0.62F, 1.1F);
    }

    /**
     * Returns the brightness factor of water that is the given number of blocks deep.
     */
    public static float waterDepthFactor(int depth) {
        return clamp(1.04F - depth * 0.045F, 0.58F, 1.04F);
    }

    /**
     * A tiny, stable brightness variation per block, so large flat areas look like ground and not like a flat fill.
     */
    public static float grain(int blockX, int blockZ) {
        return 0.975F + MinimapFrameArt.hash01(blockX, blockZ, 97) * 0.05F;
    }

    /**
     * Returns the color of the demo terrain that the minimap shows when there is no world, like in the layout editor of the title screen.
     * It is a small landscape made from noise: meadows with woods and a path, a lake and a river with beaches, and a snowy mountain.
     */
    public static int demoColor(int blockX, int blockZ) {
        int height = Math.round(demoHeight(blockX, blockZ));
        if (height < DEMO_SEA_LEVEL) {
            int depth = DEMO_SEA_LEVEL - height;
            return shade(DEMO_WATER, WATER_FACTOR * waterDepthFactor(depth) * ((((blockX + blockZ) & 1) == 0) ? 1.0F : 0.97F));
        }
        float relief = reliefFactor(height, Math.round(demoHeight(blockX, blockZ - 1)), Math.round(demoHeight(blockX - 1, blockZ))) * grain(blockX, blockZ);
        if (height <= DEMO_SEA_LEVEL + 1) return shade(DEMO_SAND, relief);
        if (height >= 88) return shade(DEMO_SNOW, relief);
        if (height >= 78) return shade(DEMO_STONE, relief);
        float pathCenter = 6.0F * (float) Math.sin(blockX * 0.07F) + 4.0F;
        if ((blockX > -8) && (Math.abs(blockZ - pathCenter) < 1.1F)) return shade(DEMO_PATH, relief);
        float forest = valueNoise(blockX * 0.08F + 100.0F, blockZ * 0.08F + 100.0F);
        if (forest > 0.6F) {
            float canopy = 0.8F + valueNoise(blockX * 0.6F, blockZ * 0.6F) * 0.3F;
            return shade(DEMO_FOLIAGE, FOLIAGE_FACTOR * canopy * relief);
        }
        return shade(DEMO_GRASS, GRASS_FACTOR * relief);
    }

    private static float demoHeight(int blockX, int blockZ) {
        float height = 66.0F + valueNoise(blockX * 0.04F, blockZ * 0.04F) * 6.0F + valueNoise(blockX * 0.13F, blockZ * 0.13F) * 2.0F;
        float lakeX = blockX + 24.0F;
        float lakeZ = blockZ + 16.0F;
        float lake = 1.0F - ((float) Math.sqrt(lakeX * lakeX + lakeZ * lakeZ) + valueNoise(blockX * 0.15F, blockZ * 0.15F) * 7.0F) / 20.0F;
        if (lake > 0.0F) height -= Math.min(1.0F, lake * 2.5F) * 9.0F + lake * 4.0F;
        float riverCenter = 30.0F + 7.0F * (float) Math.sin(blockX * 0.06F) + valueNoise(blockX * 0.1F, 50.0F) * 4.0F;
        float river = Math.abs(blockZ - riverCenter);
        if (river < 4.0F) height = Math.min(height, DEMO_SEA_LEVEL - 1.5F - (4.0F - river) * 0.8F);
        float mountainX = blockX - 34.0F;
        float mountainZ = blockZ + 24.0F;
        float mountain = Math.max(0.0F, 1.0F - (float) Math.sqrt(mountainX * mountainX + mountainZ * mountainZ) / 24.0F);
        return height + mountain * mountain * 30.0F + mountain * valueNoise(blockX * 0.3F, blockZ * 0.3F) * 4.0F;
    }

    /**
     * Smooth 2D value noise from 0 to 1.
     */
    private static float valueNoise(float x, float z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        float fx = x - x0;
        float fz = z - z0;
        float sx = fx * fx * (3.0F - 2.0F * fx);
        float sz = fz * fz * (3.0F - 2.0F * fz);
        float a = MinimapFrameArt.hash01(x0, z0, 7);
        float b = MinimapFrameArt.hash01(x0 + 1, z0, 7);
        float c = MinimapFrameArt.hash01(x0, z0 + 1, 7);
        float d = MinimapFrameArt.hash01(x0 + 1, z0 + 1, 7);
        float top = a + (b - a) * sx;
        float bottom = c + (d - c) * sx;
        return top + (bottom - top) * sz;
    }

    private static int clampChannel(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

}
