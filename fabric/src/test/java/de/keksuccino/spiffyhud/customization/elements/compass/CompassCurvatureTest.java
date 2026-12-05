package de.keksuccino.spiffyhud.customization.elements.compass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the curvature of the compass, which bends its scale like a drum seen from the front.
 */
class CompassCurvatureTest {

    private static final float DELTA = 1.0E-3F;

    @Test
    void zeroCurvatureKeepsTheEvenScale() {
        CompassProjection flat = new CompassProjection(100.0F, 240.0F, 180.0F, 0.0F);
        assertFalse(flat.isCurved());
        for (float relative = -90.0F; relative <= 90.0F; relative += 7.5F) {
            assertEquals(100.0F + ((relative / 180.0F) + 0.5F) * 240.0F, flat.screenXUnbounded(relative), DELTA, "relative " + relative);
            assertEquals(relative, flat.flatten(relative), DELTA, "relative " + relative);
        }
    }

    @Test
    void curvatureKeepsTheCenterAndTheEdgesInPlace() {
        for (float curvature : new float[] {0.01F, 0.25F, 0.5F, 1.0F}) {
            CompassProjection curved = new CompassProjection(100.0F, 240.0F, 180.0F, curvature);
            assertTrue(curved.isCurved());
            assertEquals(220.0F, curved.screenXUnbounded(0.0F), DELTA, "curvature " + curvature);
            assertEquals(100.0F, curved.screenXUnbounded(-90.0F), DELTA, "curvature " + curvature);
            assertEquals(340.0F, curved.screenXUnbounded(90.0F), DELTA, "curvature " + curvature);
            assertEquals(339.0F, curved.screenX(90.0F), DELTA, "curvature " + curvature);
        }
    }

    @Test
    void curvatureGivesTheCenterMoreRoomThanTheEdges() {
        CompassProjection flat = new CompassProjection(0.0F, 240.0F, 180.0F, 0.0F);
        CompassProjection halfCurved = new CompassProjection(0.0F, 240.0F, 180.0F, 0.5F);
        CompassProjection fullyCurved = new CompassProjection(0.0F, 240.0F, 180.0F, 1.0F);
        float flatStep = step(flat, 0.0F);
        assertEquals(flatStep, step(flat, 80.0F), DELTA);
        assertTrue(step(halfCurved, 0.0F) > flatStep);
        assertTrue(step(halfCurved, 80.0F) < flatStep);
        // Stronger curvature spreads the center further and squeezes the edges more
        assertTrue(step(fullyCurved, 0.0F) > step(halfCurved, 0.0F));
        assertTrue(step(fullyCurved, 80.0F) < step(halfCurved, 80.0F));
        assertTrue(step(fullyCurved, 80.0F) < step(fullyCurved, 0.0F) / 3.0F);
        // Both sides bend the same way
        assertEquals(step(fullyCurved, 40.0F), step(fullyCurved, -50.0F), DELTA);
    }

    @Test
    void positionsKeepTheirOrderWithoutJumpsAcrossTheEdges() {
        CompassProjection curved = new CompassProjection(0.0F, 300.0F, 120.0F, 1.0F);
        float previous = curved.screenXUnbounded(-200.0F);
        for (float relative = -199.5F; relative <= 200.0F; relative += 0.5F) {
            float current = curved.screenXUnbounded(relative);
            assertTrue(current > previous, "relative " + relative);
            assertTrue((current - previous) < 2.0F, "relative " + relative);
            previous = current;
        }
    }

    @Test
    void screenPositionsTurnBackIntoTheirAngles() {
        for (float curvature : new float[] {0.0F, 0.3F, 1.0F}) {
            CompassProjection projection = new CompassProjection(20.0F, 300.0F, 120.0F, curvature);
            for (float relative = -200.0F; relative <= 200.0F; relative += 2.5F) {
                assertEquals(relative, projection.relativeDegreesAt(projection.screenXUnbounded(relative)), 1.0E-2F, "curvature " + curvature + ", relative " + relative);
                assertEquals(relative, projection.unflatten(projection.flatten(relative)), 1.0E-2F, "curvature " + curvature + ", relative " + relative);
            }
        }
    }

    @Test
    void wrappingMovesByWholeTurnsOfAngleWithCurvature() {
        CompassProjection curved = new CompassProjection(0.0F, 360.0F, 360.0F, 1.0F);
        // 270 degrees to the right is the same direction as 90 degrees to the left
        assertEquals(curved.screenXUnbounded(-90.0F), curved.wrapScreenX(curved.screenXUnbounded(270.0F), 0), DELTA);
        assertEquals(curved.screenXUnbounded(-90.0F), curved.wrapScreenX(curved.screenXUnbounded(-90.0F), 0), DELTA);
        // Extra turns land on the same direction one full turn further
        assertEquals(curved.screenXUnbounded(270.0F), curved.wrapScreenX(curved.screenXUnbounded(-90.0F), 1), DELTA);
        assertEquals(curved.screenXUnbounded(-450.0F), curved.wrapScreenX(curved.screenXUnbounded(-90.0F), -1), DELTA);
    }

    /**
     * Pixel distance covered by the 10 degrees that start at the given angle.
     */
    private static float step(CompassProjection projection, float fromRelativeDegrees) {
        return projection.screenXUnbounded(fromRelativeDegrees + 10.0F) - projection.screenXUnbounded(fromRelativeDegrees);
    }

}
