package de.keksuccino.spiffyhud.customization.elements.compass;

/**
 * The lengths of the tick lines of compasses. Holds no Minecraft classes, so the lengths can get tested without the game.<br>
 * The setting of the length is the length of the long tick lines (30 degree steps and directions) in percent of the height of the scale.
 */
final class CompassTickLines {

    /** The tick lines of the steps between 30 degree steps are this long, compared to the long tick lines. */
    static final float MINOR_FACTOR = 0.6F;

    private CompassTickLines() {
    }

    /**
     * Returns how far the long and the short tick lines reach above and below the center of the bar, as {@code {major, minor}}.<br>
     * They get rounded down on both sides of the center and reach at least two pixels past the bar, which is how the original compass
     * sized its tick lines. At 60 percent, the lengths are the ones of the original compass, so compasses saved with it keep their look.
     */
    static int[] computeCenteredHalfLengths(int height, int barHeight, float lengthPercent) {
        // The tiny extra keeps lengths that are whole numbers from getting rounded down by float errors
        int major = Math.min(Math.max(barHeight / 2 + 2, (int) Math.floor(height * lengthPercent / 200.0F + 1.0E-4F)), height / 2);
        int minor = Math.min(Math.max(1, (int) Math.floor(height * lengthPercent * MINOR_FACTOR / 200.0F + 1.0E-4F)), height / 2);
        return new int[]{major, minor};
    }

    /**
     * Returns the lengths of the long and the short tick lines that stand on an edge of the scale, as {@code {major, minor}}, at least one pixel each.
     */
    static int[] computeEdgeLengths(int height, float lengthPercent) {
        int major = Math.max(1, Math.min(height, Math.round(height * lengthPercent / 100.0F)));
        int minor = Math.max(1, Math.min(major, Math.round(major * MINOR_FACTOR)));
        return new int[]{major, minor};
    }

}
