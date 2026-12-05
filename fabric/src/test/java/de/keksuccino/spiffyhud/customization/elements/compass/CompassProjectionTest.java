package de.keksuccino.spiffyhud.customization.elements.compass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompassProjectionTest {

    private static final float DELTA = 1.0E-4F;

    @Test
    void fullCircleKeepsTheOriginalMapping() {
        CompassProjection projection = new CompassProjection(100.0F, 240.0F, 360.0F, 0.0F);
        for (float relative = -180.0F; relative < 180.0F; relative += 7.5F) {
            float original = Math.max(100.0F, Math.min(339.0F, 100.0F + ((relative / 360.0F) + 0.5F) * 240.0F));
            assertEquals(original, projection.screenX(relative), DELTA, "relative " + relative);
            assertTrue(projection.isVisible(relative), "relative " + relative);
        }
        assertEquals(240.0F, projection.wrapScreenX(220.0F, 1) - projection.wrapScreenX(220.0F, 0), DELTA);
    }

    @Test
    void narrowFieldOfViewSpreadsItsAngleSpanOverTheFullWidth() {
        CompassProjection projection = new CompassProjection(100.0F, 240.0F, 90.0F, 0.0F);
        assertEquals(220.0F, projection.screenX(0.0F), DELTA);
        assertEquals(100.0F, projection.screenX(-45.0F), DELTA);
        assertEquals(280.0F, projection.screenX(22.5F), DELTA);
        // The right edge is the last pixel column inside the compass
        assertEquals(339.0F, projection.screenX(45.0F), DELTA);
        assertEquals(8.0F / 3.0F, projection.degreesToPixels(1.0F), DELTA);
        assertEquals(960.0F, projection.wrapScreenX(220.0F, 1) - projection.wrapScreenX(220.0F, 0), DELTA);
    }

    @Test
    void anglesOutsideTheFieldOfViewAreHiddenAndStickToTheEdges() {
        CompassProjection projection = new CompassProjection(0.0F, 200.0F, 90.0F, 0.0F);
        assertTrue(projection.isVisible(0.0F));
        assertTrue(projection.isVisible(45.0F));
        assertTrue(projection.isVisible(-45.0F));
        assertFalse(projection.isVisible(45.01F));
        assertFalse(projection.isVisible(-45.01F));
        assertFalse(projection.isVisible(-180.0F));
        assertFalse(projection.isVisible(179.9F));
        assertEquals(0.0F, projection.screenX(-120.0F), DELTA);
        assertEquals(199.0F, projection.screenX(120.0F), DELTA);
    }

    @Test
    void unboundedPositionsContinuePastTheEdges() {
        CompassProjection projection = new CompassProjection(0.0F, 200.0F, 90.0F, 0.0F);
        assertEquals(100.0F, projection.screenXUnbounded(0.0F), DELTA);
        assertEquals(300.0F, projection.screenXUnbounded(90.0F), DELTA);
        assertEquals(-100.0F, projection.screenXUnbounded(-90.0F), DELTA);
        assertEquals(900.0F, projection.screenXUnbounded(360.0F), DELTA);
    }

    @Test
    void wrappingMovesByWholeTurnsAroundTheCompassCenter() {
        CompassProjection fullCircle = new CompassProjection(10.0F, 240.0F, 360.0F, 0.0F);
        // Same results as wrapping into [x, x + width), which the full circle compass always did
        assertEquals(10.0F, fullCircle.wrapScreenX(10.0F, 0), DELTA);
        assertEquals(70.0F, fullCircle.wrapScreenX(310.0F, 0), DELTA);
        assertEquals(190.0F, fullCircle.wrapScreenX(-50.0F, 0), DELTA);
        assertEquals(249.0F, fullCircle.wrapScreenX(249.0F, 0), DELTA);

        CompassProjection narrow = new CompassProjection(0.0F, 200.0F, 90.0F, 0.0F);
        float turnWidth = narrow.wrapScreenX(100.0F, 1) - narrow.wrapScreenX(100.0F, 0);
        // The turn around the center covers the relative angles from -180 to 180
        float behind = narrow.screenXUnbounded(170.0F);
        assertEquals(behind, narrow.wrapScreenX(behind, 0), DELTA);
        assertEquals(narrow.screenXUnbounded(-170.0F), narrow.wrapScreenX(narrow.screenXUnbounded(190.0F), 0), 1.0E-3F);
        assertEquals(narrow.screenXUnbounded(30.0F), narrow.wrapScreenX(narrow.screenXUnbounded(30.0F + 720.0F), 0), 1.0E-3F);
        assertEquals(narrow.screenXUnbounded(-30.0F), narrow.wrapScreenX(narrow.screenXUnbounded(-30.0F - 360.0F), 0), 1.0E-3F);
        float wrapped = narrow.wrapScreenX(12345.0F, 0);
        assertTrue(wrapped >= 100.0F - (turnWidth / 2.0F) && wrapped < 100.0F + (turnWidth / 2.0F));
    }

    @Test
    void tinyCompassesNeverMapOutsideTheirOnlyPixelColumn() {
        CompassProjection projection = new CompassProjection(5.0F, 1.0F, 10.0F, 0.0F);
        assertEquals(5.0F, projection.screenX(-5.0F), DELTA);
        assertEquals(5.0F, projection.screenX(0.0F), DELTA);
        assertEquals(5.0F, projection.screenX(5.0F), DELTA);
    }

}
