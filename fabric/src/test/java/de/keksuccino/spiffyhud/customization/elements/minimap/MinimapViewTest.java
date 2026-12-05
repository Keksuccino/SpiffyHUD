package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinimapViewTest {

    private static final float DELTA = 1.0E-3F;

    @Test
    void northUpMapsShowNorthAtTheTopAndEastAtTheRight() {
        MinimapView view = new MinimapView(50.0F, 40.0F, 100.0D, 200.0D, 2.0F, MinimapView.mapRotationDegrees(37.0F, false));
        assertEquals(50.0F, view.toScreenX(100.0D, 190.0D), DELTA);
        assertEquals(20.0F, view.toScreenY(100.0D, 190.0D), DELTA);
        assertEquals(70.0F, view.toScreenX(110.0D, 200.0D), DELTA);
        assertEquals(40.0F, view.toScreenY(110.0D, 200.0D), DELTA);
    }

    @Test
    void turnedMapsShowTheLookDirectionAtTheTop() {
        // Minecraft's yaw: 0 looks south, 90 west, 180 north, -90 east
        float[] yaws = {0.0F, 90.0F, 180.0F, -90.0F, 33.0F, -147.5F};
        for (float yaw : yaws) {
            MinimapView view = new MinimapView(0.0F, 0.0F, 0.0D, 0.0D, 1.0F, MinimapView.mapRotationDegrees(yaw, true));
            double radians = Math.toRadians(yaw);
            double lookX = -Math.sin(radians) * 10.0D;
            double lookZ = Math.cos(radians) * 10.0D;
            assertEquals(0.0F, view.toScreenX(lookX, lookZ), DELTA, "yaw " + yaw);
            assertEquals(-10.0F, view.toScreenY(lookX, lookZ), DELTA, "yaw " + yaw);
            assertEquals(0.0F, MinimapView.arrowRotationDegrees(yaw, view.rotationDegrees), DELTA, "yaw " + yaw);
        }
    }

    @Test
    void theArrowOfNorthUpMapsPointsWhereThePlayerLooks() {
        float[] yaws = {0.0F, 90.0F, 180.0F, -90.0F, 33.0F};
        for (float yaw : yaws) {
            float arrow = (float) Math.toRadians(MinimapView.arrowRotationDegrees(yaw, 0.0F));
            // The arrow texture points up (0, -1); turning it clockwise on the screen gives (sin, -cos)
            double radians = Math.toRadians(yaw);
            assertEquals(-Math.sin(radians), Math.sin(arrow), 1.0E-4D, "yaw " + yaw);
            assertEquals(Math.cos(radians), -Math.cos(arrow), 1.0E-4D, "yaw " + yaw);
        }
    }

    @Test
    void screenAndWorldPositionsConvertBothWays() {
        MinimapView view = new MinimapView(12.5F, -3.0F, -1234.75D, 98765.25D, 1.75F, 123.0F);
        float screenX = 31.0F;
        float screenY = 7.5F;
        double worldX = view.toWorldX(screenX, screenY);
        double worldZ = view.toWorldZ(screenX, screenY);
        assertEquals(screenX, view.toScreenX(worldX, worldZ), DELTA);
        assertEquals(screenY, view.toScreenY(worldX, worldZ), DELTA);
    }

    @Test
    void zoomGetsLimitedSoTheMapNeverShowsMoreThanTheTerrainHolds() {
        assertEquals(2.0F, MinimapView.limitZoom(2.0F, 60.0F, 240.0F), DELTA);
        assertEquals(0.5F, MinimapView.limitZoom(0.1F, 120.0F, 240.0F), DELTA);
        assertEquals(1.0F, MinimapView.limitZoom(Float.NaN, 10.0F, 240.0F), DELTA);
    }

    @Test
    void textureCoordinatesWrapAndStayPreciseFarAway() {
        assertEquals(0.5D, MinimapView.toTextureCoordinate(256.0D, 512), 1.0E-9D);
        assertEquals(511.5D / 512.0D, MinimapView.toTextureCoordinate(-0.5D, 512), 1.0E-9D);
        double far = 29_999_872.25D;
        double expected = (Math.floorMod((long) Math.floor(far), 512L) + 0.25D) / 512.0D;
        assertEquals(expected, MinimapView.toTextureCoordinate(far, 512), 1.0E-9D);
        assertTrue(MinimapView.toTextureCoordinate(far, 512) < 1.0D);
    }

    @Test
    void rectangleTerrainIsOneQuadOverTheMapAreaWithMatchingTextureCoordinates() {
        MinimapFrameArt art = MinimapFrameArt.paint(40, 30, MinimapShape.RECTANGLE, MinimapDesign.VANILLA, 3, true);
        MinimapView view = new MinimapView(100.0F + art.getMapCenterX(), 50.0F + art.getMapCenterY(), 0.0D, 0.0D, 2.0F, 30.0F);
        float[] quads = view.buildTerrainQuads(art, 100.0F, 50.0F, 512, 0.25D, 0.75D);
        assertEquals(12, quads.length);
        assertEquals(103.0F, quads[0], DELTA);
        assertEquals(53.0F, quads[1], DELTA);
        assertEquals(137.0F, quads[2], DELTA);
        assertEquals(77.0F, quads[3], DELTA);
        // The top-left corner of the quad shows the block that the view puts there
        assertEquals(0.25D + view.toWorldOffsetX(103.0F, 53.0F) / 512.0D, quads[4], 1.0E-5D);
        assertEquals(0.75D + view.toWorldOffsetZ(103.0F, 53.0F) / 512.0D, quads[5], 1.0E-5D);
    }

    @Test
    void circleTerrainQuadsCoverExactlyTheMapArea() {
        MinimapFrameArt art = MinimapFrameArt.paint(50, 50, MinimapShape.CIRCLE, MinimapDesign.COZY, MinimapDesign.COZY.frameThickness, true);
        MinimapView view = new MinimapView(art.getMapCenterX(), art.getMapCenterY(), 0.0D, 0.0D, 1.0F, 0.0F);
        float[] quads = view.buildTerrainQuads(art, 0.0F, 0.0F, 512, 0.0D, 0.0D);
        boolean[] covered = new boolean[50 * 50];
        for (int o = 0; o < quads.length; o += 12) {
            for (int y = (int) quads[o + 1]; y < (int) quads[o + 3]; y++) {
                for (int x = (int) quads[o]; x < (int) quads[o + 2]; x++) {
                    assertTrue(!covered[y * 50 + x], "pixel covered twice: " + x + ", " + y);
                    covered[y * 50 + x] = true;
                }
            }
        }
        for (int y = 0; y < 50; y++) {
            for (int x = 0; x < 50; x++) {
                assertEquals(art.isInsideMap(x, y), covered[y * 50 + x], "pixel " + x + ", " + y);
            }
        }
    }

}
