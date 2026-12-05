package de.keksuccino.spiffyhud.customization.elements.compass;

/**
 * Maps angles relative to the compass heading to horizontal screen positions.<br>
 * The field of view is the angle span shown across the full width of the compass, centered on the heading.
 * Everything that sits further away from the heading than half the field of view is outside the compass.<br>
 * The curvature (0 to 1) bends the scale like a drum seen from the front: angles near the heading get more room,
 * angles near the edges get squeezed together. At 0 the scale is even.
 */
record CompassProjection(float x, float width, float fieldOfView, float curvature) {

    /**
     * How far the drum turns away from the viewer at its edges, at full curvature.
     * At 90 degrees the edges would get squeezed infinitely, so full curvature stops a bit before that.
     */
    private static final double MAX_BEND_RADIANS = Math.toRadians(80.0D);

    boolean isCurved() {
        return this.curvature > 0.0F;
    }

    /**
     * Converts an angle span to the pixel distance it covers on a compass without curvature.
     */
    float degreesToPixels(float degrees) {
        return degrees / this.fieldOfView * this.width;
    }

    boolean isVisible(float relativeDegrees) {
        return Math.abs(relativeDegrees) <= this.fieldOfView / 2.0F;
    }

    float screenXUnbounded(float relativeDegrees) {
        return this.x + ((this.flatten(relativeDegrees) / this.fieldOfView) + 0.5F) * this.width;
    }

    /**
     * Same as {@link #screenXUnbounded(float)}, but angles outside the field of view stick to the closest edge,
     * and the right edge is the last pixel column inside the compass.
     */
    float screenX(float relativeDegrees) {
        float halfFieldOfView = this.fieldOfView / 2.0F;
        float px = this.screenXUnbounded(clamp(relativeDegrees, -halfFieldOfView, halfFieldOfView));
        return clamp(px, this.x, Math.max(this.x, this.x + this.width - 1.0F));
    }

    /**
     * The angle relative to the heading that sits at the given screen position. Reverses {@link #screenXUnbounded(float)}.
     */
    float relativeDegreesAt(float screenX) {
        return this.unflatten((((screenX - this.x) / this.width) - 0.5F) * this.fieldOfView);
    }

    /**
     * Moves a screen position by whole turns, so it lands in the turn that is centered on the middle of the compass,
     * and then by the given number of extra turns (positive to the right, negative to the left).
     * Works on angles instead of pixels, because with curvature a turn doesn't cover the same pixel distance everywhere.
     */
    float wrapScreenX(float screenX, int extraTurns) {
        return this.screenXUnbounded(wrapDegrees(this.relativeDegreesAt(screenX)) + (extraTurns * 360.0F));
    }

    /**
     * Converts an angle relative to the heading to the angle that sits at the same position on a compass without curvature.
     * Angles outside the field of view stay as they are. The edges of the field of view stay in place too,
     * so positions stay continuous and keep their order across the edges.
     */
    float flatten(float relativeDegrees) {
        float halfFieldOfView = this.fieldOfView / 2.0F;
        if (!this.isCurved() || (Math.abs(relativeDegrees) >= halfFieldOfView)) {
            return relativeDegrees;
        }
        double bend = this.curvature * MAX_BEND_RADIANS;
        return (float) (halfFieldOfView * Math.sin((relativeDegrees / halfFieldOfView) * bend) / Math.sin(bend));
    }

    /**
     * Reverses {@link #flatten(float)}.
     */
    float unflatten(float flatDegrees) {
        float halfFieldOfView = this.fieldOfView / 2.0F;
        if (!this.isCurved() || (Math.abs(flatDegrees) >= halfFieldOfView)) {
            return flatDegrees;
        }
        double bend = this.curvature * MAX_BEND_RADIANS;
        return (float) (halfFieldOfView * Math.asin((flatDegrees / halfFieldOfView) * Math.sin(bend)) / bend);
    }

    /**
     * Turns a heading by the degree offset of the compass.
     * The result is the direction shown at the center of the compass, from 0 (inclusive) to 360 (exclusive).
     */
    static float offsetHeading(float headingDegrees, float degreeOffset) {
        float offsetHeading = (headingDegrees + degreeOffset) % 360.0F;
        return (offsetHeading < 0.0F) ? (offsetHeading + 360.0F) : offsetHeading;
    }

    /**
     * Wraps an angle to the range from -180 (inclusive) to 180 (exclusive), like Minecraft's Mth.wrapDegrees.
     */
    static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0F;
        if (wrapped >= 180.0F) {
            wrapped -= 360.0F;
        } else if (wrapped < -180.0F) {
            wrapped += 360.0F;
        }
        return wrapped;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

}
