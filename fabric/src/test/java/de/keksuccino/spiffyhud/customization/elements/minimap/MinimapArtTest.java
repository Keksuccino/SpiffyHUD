package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinimapArtTest {

    private static final int[][] SIZES = {{96, 96}, {64, 40}, {33, 57}, {20, 20}};

    @Test
    void depthCountsStepsToTheOutside() {
        boolean[] mask = MinimapShape.RECTANGLE.buildOuterMask(7, 5, 0);
        int[] depth = MinimapShape.computeDepth(mask, 7, 5);
        assertEquals(1, depth[0]);
        assertEquals(2, depth[7 + 1]);
        assertEquals(3, depth[2 * 7 + 3]);
        assertEquals(2, depth[2 * 7 + 1]);
    }

    @Test
    void circlesAreSymmetricAndFitTheirArea() {
        boolean[] mask = MinimapShape.CIRCLE.buildOuterMask(31, 31, 0);
        for (int y = 0; y < 31; y++) {
            for (int x = 0; x < 31; x++) {
                boolean inside = mask[y * 31 + x];
                assertEquals(inside, mask[y * 31 + (30 - x)], "mirrored on X: " + x + ", " + y);
                assertEquals(inside, mask[(30 - y) * 31 + x], "mirrored on Y: " + x + ", " + y);
                assertEquals(inside, mask[x * 31 + y], "mirrored on the diagonal: " + x + ", " + y);
            }
        }
        assertTrue(mask[15]);
        assertFalse(mask[0]);
    }

    /**
     * The frame has to close around the map without gaps, or the game would shine through between them.
     */
    @Test
    void framesCloseAroundTheMapWithoutGaps() {
        for (MinimapDesign design : MinimapDesign.values()) {
            for (MinimapShape shape : MinimapShape.values()) {
                for (int[] size : SIZES) {
                    MinimapFrameArt art = MinimapFrameArt.paint(size[0], size[1], shape, design, design.frameThickness, true);
                    String name = design + " " + shape + " " + size[0] + "x" + size[1];
                    for (int y = 0; y < art.height; y++) {
                        for (int x = 0; x < art.width; x++) {
                            if (!art.isInsideMap(x, y)) continue;
                            int[][] neighbors = {{x - 1, y}, {x + 1, y}, {x, y - 1}, {x, y + 1}};
                            for (int[] neighbor : neighbors) {
                                if (art.isInsideMap(neighbor[0], neighbor[1])) continue;
                                assertTrue(isOpaqueFrame(art, neighbor[0], neighbor[1]), name + ": gap next to map pixel " + x + ", " + y);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    void theBackgroundCoversExactlyTheMapArea() {
        for (MinimapDesign design : MinimapDesign.values()) {
            for (MinimapShape shape : MinimapShape.values()) {
                MinimapFrameArt art = MinimapFrameArt.paint(48, 36, shape, design, design.frameThickness, true);
                for (int y = 0; y < art.height; y++) {
                    for (int x = 0; x < art.width; x++) {
                        boolean background = (art.layers[MinimapFrameArt.LAYER_BACKGROUND][y * art.width + x] >>> 24) > 0;
                        assertEquals(art.isInsideMap(x, y), background, design + " " + shape + " pixel " + x + ", " + y);
                    }
                }
            }
        }
    }

    @Test
    void customFrameTexturesOnlyGetTheBackground() {
        MinimapFrameArt art = MinimapFrameArt.paint(40, 40, MinimapShape.CIRCLE, MinimapDesign.COZY, 6, false);
        for (int layer = 1; layer < MinimapFrameArt.LAYER_COUNT; layer++) {
            for (int pixel : art.layers[layer]) {
                assertEquals(0, pixel >>> 24, "layer " + layer);
            }
        }
        assertFalse(art.isInsideMap(20, 5));
        assertTrue(art.isInsideMap(20, 7));
    }

    @Test
    void backgroundQuadsCoverExactlyTheMapAreaAndStretchTheTextureOverTheArt() {
        for (MinimapShape shape : MinimapShape.values()) {
            MinimapFrameArt art = MinimapFrameArt.paint(50, 40, shape, MinimapDesign.MODERN, MinimapDesign.MODERN.frameThickness, true);
            float[] quads = art.buildBackgroundQuads(10.0F, 20.0F);
            boolean[] covered = new boolean[art.width * art.height];
            for (int o = 0; o < quads.length; o += 12) {
                // The texture coordinates are the position in the art, so the texture gets stretched over all of it
                assertEquals((quads[o] - 10.0F) / art.width, quads[o + 4], 1.0E-6F);
                assertEquals((quads[o + 1] - 20.0F) / art.height, quads[o + 5], 1.0E-6F);
                assertEquals((quads[o + 2] - 10.0F) / art.width, quads[o + 8], 1.0E-6F);
                assertEquals((quads[o + 3] - 20.0F) / art.height, quads[o + 9], 1.0E-6F);
                for (int y = (int) quads[o + 1] - 20; y < (int) quads[o + 3] - 20; y++) {
                    for (int x = (int) quads[o] - 10; x < (int) quads[o + 2] - 10; x++) {
                        assertFalse(covered[y * art.width + x], shape + ": pixel covered twice: " + x + ", " + y);
                        covered[y * art.width + x] = true;
                    }
                }
            }
            for (int y = 0; y < art.height; y++) {
                for (int x = 0; x < art.width; x++) {
                    assertEquals(art.isInsideMap(x, y), covered[y * art.width + x], shape + " pixel " + x + ", " + y);
                }
            }
        }
    }

    @Test
    void pointsOutsideTheMapGetClampedToItsEdge() {
        MinimapFrameArt circle = MinimapFrameArt.paint(40, 40, MinimapShape.CIRCLE, MinimapDesign.VANILLA, 3, true);
        float[] clamped = circle.clampToMapEdge(100.0F, 0.0F, 2.0F);
        assertEquals(15.0F, clamped[0], 1.0E-4F);
        assertEquals(0.0F, clamped[1], 1.0E-4F);
        float[] inside = circle.clampToMapEdge(3.0F, -4.0F, 2.0F);
        assertEquals(3.0F, inside[0], 1.0E-4F);
        assertEquals(-4.0F, inside[1], 1.0E-4F);
        MinimapFrameArt rectangle = MinimapFrameArt.paint(60, 40, MinimapShape.RECTANGLE, MinimapDesign.VANILLA, 3, true);
        float[] corner = rectangle.clampToMapEdge(300.0F, 300.0F, 2.0F);
        assertEquals(15.0F, corner[0], 1.0E-4F);
        assertEquals(15.0F, corner[1], 1.0E-4F);
    }

    @Test
    void cardinalBadgesSitOnTheMiddleOfTheFrame() {
        MinimapFrameArt rectangle = MinimapFrameArt.paint(60, 40, MinimapShape.RECTANGLE, MinimapDesign.COZY, 5, true);
        float[] north = rectangle.pointOnFrame(0.0F, -1.0F);
        assertEquals(0.0F, north[0], 1.0E-4F);
        assertEquals(-17.5F, north[1], 1.0E-4F);
        float[] east = rectangle.pointOnFrame(1.0F, 0.0F);
        assertEquals(27.5F, east[0], 1.0E-4F);
        MinimapFrameArt circle = MinimapFrameArt.paint(40, 40, MinimapShape.CIRCLE, MinimapDesign.MODERN, 2, true);
        float[] diagonal = circle.pointOnFrame(1.0F, 1.0F);
        assertEquals(19.0F, (float) Math.sqrt(diagonal[0] * diagonal[0] + diagonal[1] * diagonal[1]), 1.0E-4F);
    }

    @Test
    void iconSpritesHaveEvenRowsAndFitTheirCells() {
        for (MinimapDesign design : MinimapDesign.values()) {
            MinimapIconAtlas atlas = MinimapIconAtlas.paint(design);
            for (MinimapIconAtlas.Icon icon : MinimapIconAtlas.Icon.values()) {
                int width = atlas.getIconWidth(icon);
                int height = atlas.getIconHeight(icon);
                assertTrue((width > 0) && (width <= MinimapIconAtlas.CELL_SIZE), design + " " + icon + " width");
                assertTrue((height > 0) && (height <= MinimapIconAtlas.CELL_SIZE), design + " " + icon + " height");
                // Every icon needs an outline, so it stays readable on any terrain
                assertTrue(hasPixels(atlas, icon, MinimapIconAtlas.LAYER_OUTLINE), design + " " + icon + " outline");
            }
        }
    }

    @Test
    void terrainColorsStayInRange() {
        assertEquals(0xFFFFFFFF, MinimapTerrainColors.shade(0xF0F0F0, 2.0F));
        assertEquals(0xFF000000, MinimapTerrainColors.shade(0x123456, 0.0F));
        assertTrue(MinimapTerrainColors.reliefFactor(70, 64, 64) > MinimapTerrainColors.reliefFactor(64, 64, 64));
        assertTrue(MinimapTerrainColors.reliefFactor(60, 64, 64) < MinimapTerrainColors.reliefFactor(64, 64, 64));
        assertTrue(MinimapTerrainColors.waterDepthFactor(20) < MinimapTerrainColors.waterDepthFactor(1));
        for (int x = -300; x <= 300; x += 37) {
            for (int z = -300; z <= 300; z += 41) {
                assertEquals(0xFF, MinimapTerrainColors.demoColor(x, z) >>> 24);
            }
        }
    }

    private static boolean isOpaqueFrame(MinimapFrameArt art, int x, int y) {
        if ((x < 0) || (y < 0) || (x >= art.width) || (y >= art.height)) return false;
        int i = y * art.width + x;
        return ((art.layers[MinimapFrameArt.LAYER_BODY][i] >>> 24) == 0xFF)
                || ((art.layers[MinimapFrameArt.LAYER_OUTLINE][i] >>> 24) == 0xFF)
                || ((art.layers[MinimapFrameArt.LAYER_DETAIL][i] >>> 24) == 0xFF);
    }

    private static boolean hasPixels(MinimapIconAtlas atlas, MinimapIconAtlas.Icon icon, int layer) {
        int[] pixels = atlas.getPixels();
        for (int y = 0; y < atlas.getIconHeight(icon); y++) {
            for (int x = 0; x < atlas.getIconWidth(icon); x++) {
                if ((pixels[(MinimapIconAtlas.getV(icon) + y) * MinimapIconAtlas.WIDTH + MinimapIconAtlas.getU(layer) + x] >>> 24) > 0) return true;
            }
        }
        return false;
    }

}
