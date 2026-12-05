package de.keksuccino.spiffyhud.customization.elements.compass;

/**
 * Maps angles relative to the compass heading to horizontal screen positions.<br>
 * The field of view is the angle span shown across the full width of the compass, centered on the heading.
 * Everything that sits further away from the heading than half the field of view is outside the compass.
 */
record CompassProjection(float x, float width, float fieldOfView) {

    /**
     * Converts an angle span to the pixel distance it covers on the compass.
     */
    float degreesToPixels(float degrees) {
        return degrees / this.fieldOfView * this.width;
    }

    /**
     * The pixel distance of one full turn. Content of the compass repeats after this distance.
     */
    float fullTurnWidth() {
        return this.width * 360.0F / this.fieldOfView;
    }

    boolean isVisible(float relativeDegrees) {
        return Math.abs(relativeDegrees) <= this.fieldOfView / 2.0F;
    }

    float screenXUnbounded(float relativeDegrees) {
        return this.x + ((relativeDegrees / this.fieldOfView) + 0.5F) * this.width;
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
     * Moves a screen position by whole turns, so it lands in the turn that is centered on the middle of the compass.
     */
    float wrapScreenX(float screenX) {
        float turnWidth = this.fullTurnWidth();
        float turnStart = this.x + (this.width / 2.0F) - (turnWidth / 2.0F);
        float offset = (screenX - turnStart) % turnWidth;
        if (offset < 0.0F) {
            offset += turnWidth;
        }
        return turnStart + offset;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

}
