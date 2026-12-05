package de.keksuccino.spiffyhud.customization.elements.compass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompassTickLinesTest {

    @Test
    void sixtyPercentKeepsTheTickLinesOfTheOriginalCompass() {
        // The original compass sized its tick lines with these formulas, and compasses saved with it get 60 percent
        for (int height = 1; height <= 600; height++) {
            int barHeight = Math.max(2, (int) Math.floor(height * 0.2F));
            int originalMajor = Math.min(Math.max(barHeight / 2 + 2, (int) Math.floor(height * 0.3F)), height / 2);
            int originalMinor = Math.min(Math.max(1, (int) Math.floor(height * 0.18F)), height / 2);
            assertArrayEquals(new int[]{originalMajor, originalMinor}, CompassTickLines.computeCenteredHalfLengths(height, barHeight, 60.0F), "height " + height);
        }
    }

    @Test
    void tickLinesAtAnEdgeFollowTheLengthSetting() {
        assertArrayEquals(new int[]{5, 3}, CompassTickLines.computeEdgeLengths(20, 25.0F));
        assertArrayEquals(new int[]{20, 12}, CompassTickLines.computeEdgeLengths(20, 100.0F));
        // Lines never vanish and never get longer than the scale or their long lines
        assertArrayEquals(new int[]{1, 1}, CompassTickLines.computeEdgeLengths(20, 0.0F));
        for (int height = 1; height <= 200; height++) {
            for (float percent = 0.0F; percent <= 100.0F; percent += 5.0F) {
                int[] lengths = CompassTickLines.computeEdgeLengths(height, percent);
                assertTrue((lengths[0] >= 1) && (lengths[0] <= height), "major " + height + " " + percent);
                assertTrue((lengths[1] >= 1) && (lengths[1] <= lengths[0]), "minor " + height + " " + percent);
            }
        }
    }

    @Test
    void shortLinesAreAboutSixtyPercentOfTheLongLines() {
        int[] lengths = CompassTickLines.computeEdgeLengths(100, 50.0F);
        assertEquals(50, lengths[0]);
        assertEquals(30, lengths[1]);
    }

}
