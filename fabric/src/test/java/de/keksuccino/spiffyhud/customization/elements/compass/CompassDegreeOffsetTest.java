package de.keksuccino.spiffyhud.customization.elements.compass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the degree offset of the compass, which turns the direction shown at its center away from the facing direction of the player.
 */
class CompassDegreeOffsetTest {

    private static final float DELTA = 1.0E-4F;

    @Test
    void zeroOffsetKeepsTheHeading() {
        assertEquals(0.0F, CompassProjection.offsetHeading(0.0F, 0.0F), DELTA);
        assertEquals(90.0F, CompassProjection.offsetHeading(90.0F, 0.0F), DELTA);
        assertEquals(359.5F, CompassProjection.offsetHeading(359.5F, 0.0F), DELTA);
    }

    @Test
    void positiveOffsetShowsTheRightSideAndNegativeOffsetTheLeftSide() {
        // Facing north, a positive offset centers the compass on east and a negative one on west
        assertEquals(90.0F, CompassProjection.offsetHeading(0.0F, 90.0F), DELTA);
        assertEquals(270.0F, CompassProjection.offsetHeading(0.0F, -90.0F), DELTA);
        assertEquals(180.0F, CompassProjection.offsetHeading(0.0F, -180.0F), DELTA);
    }

    @Test
    void offsetHeadingWrapsAroundNorth() {
        assertEquals(10.0F, CompassProjection.offsetHeading(350.0F, 20.0F), DELTA);
        assertEquals(340.0F, CompassProjection.offsetHeading(10.0F, -30.0F), DELTA);
        for (float heading = 0.0F; heading < 360.0F; heading += 7.5F) {
            for (float offset = -180.0F; offset < 180.0F; offset += 15.0F) {
                float result = CompassProjection.offsetHeading(heading, offset);
                assertTrue((result >= 0.0F) && (result < 360.0F), "heading " + heading + ", offset " + offset + " -> " + result);
            }
        }
    }

    @Test
    void offsetsWrapToLessThanHalfATurn() {
        assertEquals(45.0F, CompassProjection.wrapDegreeOffset(45.0F), DELTA);
        assertEquals(-45.0F, CompassProjection.wrapDegreeOffset(-45.0F), DELTA);
        assertEquals(-90.0F, CompassProjection.wrapDegreeOffset(270.0F), DELTA);
        assertEquals(90.0F, CompassProjection.wrapDegreeOffset(-270.0F), DELTA);
        assertEquals(0.0F, CompassProjection.wrapDegreeOffset(360.0F), DELTA);
        assertEquals(0.0F, CompassProjection.wrapDegreeOffset(-360.0F), DELTA);
        // Half a turn always ends up on the negative side, like Minecraft's Mth.wrapDegrees
        assertEquals(-180.0F, CompassProjection.wrapDegreeOffset(180.0F), DELTA);
        assertEquals(-180.0F, CompassProjection.wrapDegreeOffset(-180.0F), DELTA);
    }

    @Test
    void multiPartCompassShowsEveryDirectionWithoutGaps() {
        // The setup from issue #73: a big center part with a 100 degree field of view,
        // and two smaller side parts with 130 degrees each, turned 115 degrees to the left and right
        CompassProjection center = new CompassProjection(100.0F, 300.0F, 100.0F);
        CompassProjection side = new CompassProjection(0.0F, 90.0F, 130.0F);
        for (float playerHeading = 0.0F; playerHeading < 360.0F; playerHeading += 45.0F) {
            for (int direction = 0; direction < 360; direction++) {
                boolean inCenter = center.isVisible(relativeTo(direction, playerHeading, 0.0F));
                boolean inLeftSide = side.isVisible(relativeTo(direction, playerHeading, -115.0F));
                boolean inRightSide = side.isVisible(relativeTo(direction, playerHeading, 115.0F));
                assertTrue(inCenter || inLeftSide || inRightSide, "player heading " + playerHeading + ", direction " + direction);
            }
        }
    }

    @Test
    void facingDirectionIsOnlyVisibleOnTheCenterPart() {
        CompassProjection center = new CompassProjection(100.0F, 300.0F, 100.0F);
        CompassProjection side = new CompassProjection(0.0F, 90.0F, 130.0F);
        float playerHeading = 200.0F;
        assertTrue(center.isVisible(relativeTo(playerHeading, playerHeading, 0.0F)));
        assertFalse(side.isVisible(relativeTo(playerHeading, playerHeading, -115.0F)));
        assertFalse(side.isVisible(relativeTo(playerHeading, playerHeading, 115.0F)));
        // The facing direction sits at the negated offset, relative to the center of a compass part
        assertEquals(115.0F, relativeTo(playerHeading, playerHeading, -115.0F), DELTA);
        assertEquals(-115.0F, relativeTo(playerHeading, playerHeading, 115.0F), DELTA);
    }

    @Test
    void fullCircleCompassKeepsTheFacingDirectionVisibleForEveryOffset() {
        CompassProjection projection = new CompassProjection(0.0F, 240.0F, 360.0F);
        for (float offset = -360.0F; offset <= 360.0F; offset += 15.0F) {
            float wrappedOffset = CompassProjection.wrapDegreeOffset(offset);
            assertTrue(projection.isVisible(-wrappedOffset), "offset " + offset);
        }
        // A quarter turn to the right puts the facing direction a quarter of the width left of the center
        assertEquals(60.0F, projection.screenX(-CompassProjection.wrapDegreeOffset(90.0F)), DELTA);
    }

    /**
     * Where an absolute direction lands on a compass part, relative to its center, in the same way the compass element calculates it.
     */
    private static float relativeTo(float directionDegrees, float playerHeadingDegrees, float degreeOffset) {
        return CompassProjection.wrapDegreeOffset(directionDegrees - CompassProjection.offsetHeading(playerHeadingDegrees, degreeOffset));
    }

}
