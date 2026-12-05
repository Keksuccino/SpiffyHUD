package de.keksuccino.spiffyhud.customization.elements.compass;

import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapDesign;
import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapIconAtlas;
import de.keksuccino.spiffyhud.util.rendering.SpiffyRenderUtils;
import org.junit.jupiter.api.Test;
import java.lang.reflect.RecordComponent;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompassDesignTest {

    private static final Pattern HEX_COLOR = Pattern.compile("#[0-9A-F]{6}([0-9A-F]{2})?");
    private static final float DELTA = 1.0E-4F;

    @Test
    void newCompassesUseVanillaAndOldOnesKeepTheOriginalLook() {
        assertSame(CompassDesign.VANILLA, CompassDesign.DEFAULT);
        assertSame(CompassDesign.SIMPLE, CompassDesign.LEGACY);
        assertFalse(CompassDesign.LEGACY.hasArt());
        // Compasses saved before designs existed have no saved value for these options, so they have to match the original compass
        CompassDesign.Options options = CompassDesign.LEGACY.options;
        assertSame(CompassElement.TextLayout.STACKED, options.textLayout());
        assertSame(CompassElement.TickLinePosition.CENTERED, options.tickLinePosition());
        assertEquals("60", options.tickLineLength());
        assertFalse(options.shadows());
        assertFalse(options.pixelPerfectText());
        assertFalse(options.labelPlates());
        assertSame(CompassElement.NeedleStyle.LINE, options.needleStyle());
        assertTrue(options.outlinedText());
    }

    @Test
    void theOriginalLookKeepsTheOriginalDefaultColors() {
        // Compasses saved before designs existed have these colors, so they must never change
        CompassDesign.Palette palette = CompassDesign.SIMPLE.palette;
        assertEquals("#B0101010", palette.background());
        assertEquals("#C0FFFFFF", palette.bar());
        assertEquals("#FFFFFFFF", palette.cardinalTicks());
        assertEquals("#FFFFFFFF", palette.degreeTicks());
        assertEquals("#99FFFFFF", palette.minorTicks());
        assertEquals("#FFFFFFFF", palette.cardinalText());
        assertEquals(palette.cardinalText(), palette.northText());
        assertEquals("#FFDCDCDC", palette.degreeText());
        assertEquals("#FFFF4545", palette.needle());
        assertEquals("#FF66C3FF", palette.deathPointer());
        assertEquals("#FFFF4A4A", palette.hostileDots());
        assertEquals("#FFFFE15A", palette.passiveDots());
    }

    @Test
    void pixelArtDesignsUseTheArtOfTheMinimapDesignWithTheSameName() {
        for (CompassDesign design : CompassDesign.values()) {
            if (design == CompassDesign.SIMPLE) continue;
            assertTrue(design.hasArt(), design.name());
            assertSame(MinimapDesign.valueOf(design.name()), design.art);
            CompassDesign.Options options = design.options;
            assertFalse(options.outlinedText(), design.name());
            assertSame(CompassElement.TextLayout.SINGLE_ROW, options.textLayout(), design.name());
            assertSame(CompassElement.NeedleStyle.POINTERS, options.needleStyle(), design.name());
            assertTrue(options.pixelPerfectText() && options.labelPlates(), design.name());
            assertEquals(design.art.hasRoundIcons(), design.hasRoundIcons(), design.name());
        }
        assertFalse(CompassDesign.VANILLA.hasRoundIcons());
        assertTrue(CompassDesign.COZY.hasRoundIcons());
    }

    @Test
    void allPaletteColorsAreHexColors() throws Exception {
        for (CompassDesign design : CompassDesign.values()) {
            for (RecordComponent component : CompassDesign.Palette.class.getRecordComponents()) {
                String color = (String) component.getAccessor().invoke(design.palette);
                assertTrue(HEX_COLOR.matcher(color).matches(), design.name() + " " + component.getName() + " " + color);
            }
        }
    }

    @Test
    void designsGetFoundByTheirSavedName() {
        for (CompassDesign design : CompassDesign.values()) {
            assertSame(design, CompassDesign.byName(design.getName()));
            assertSame(design, CompassDesign.byName(" " + design.name() + " "));
        }
        assertNull(CompassDesign.byName(null));
        assertNull(CompassDesign.byName("unknown"));
    }

    @Test
    void optionsGetFoundByTheirSavedName() {
        for (CompassElement.Option[] values : new CompassElement.Option[][]{CompassElement.TextLayout.values(), CompassElement.TickLinePosition.values(), CompassElement.NeedleStyle.values()}) {
            for (CompassElement.Option value : values) {
                assertSame(value, CompassElement.optionByName(values, value.getName()));
                assertSame(value, CompassElement.optionByName(values, " " + value.name() + " "));
                assertTrue(value.getLocalizationKey().startsWith(value.getLocalizationKeyBase() + "."));
            }
            assertNull(CompassElement.optionByName(values, "unknown"));
            assertNull(CompassElement.optionByName(values, null));
        }
        for (CompassDesign design : CompassDesign.values()) {
            float length = Float.parseFloat(design.options.tickLineLength());
            assertTrue((length >= 0.0F) && (length <= 100.0F), design.name());
        }
    }

    @Test
    void rowTextSticksToWholeFontSizesFromTheNormalSizeOn() {
        // Rows of slightly different heights show the same text size, which is never bigger than the row allows
        assertEquals(1.0F, CompassArt.snapRowTextScale(1.36F, 3.0D), DELTA);
        assertEquals(1.0F, CompassArt.snapRowTextScale(1.27F, 2.0D), DELTA);
        assertEquals(2.0F, CompassArt.snapRowTextScale(2.9F, 3.0D), DELTA);
        // Smaller text keeps whole screen pixels
        assertEquals(2.0F / 3.0F, CompassArt.snapRowTextScale(0.95F, 3.0D), DELTA);
        assertEquals(0.5F, CompassArt.snapRowTextScale(0.95F, 2.0D), DELTA);
    }

    @Test
    void bottomPointersAreTheTopPointersFlipped() {
        for (MinimapDesign design : MinimapDesign.values()) {
            MinimapIconAtlas atlas = MinimapIconAtlas.paint(design);
            int width = atlas.getIconWidth(MinimapIconAtlas.Icon.POINTER);
            int height = atlas.getIconHeight(MinimapIconAtlas.Icon.POINTER);
            assertEquals(width, atlas.getIconWidth(MinimapIconAtlas.Icon.POINTER_UP));
            assertEquals(height, atlas.getIconHeight(MinimapIconAtlas.Icon.POINTER_UP));
            assertEquals(1, width % 2, "pointers need a middle column to point at");
            int[] pixels = atlas.getPixels();
            for (int layer = 0; layer < MinimapIconAtlas.LAYER_COUNT; layer++) {
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int down = pixels[(MinimapIconAtlas.getV(MinimapIconAtlas.Icon.POINTER) + y) * MinimapIconAtlas.WIDTH + MinimapIconAtlas.getU(layer) + x];
                        int up = pixels[(MinimapIconAtlas.getV(MinimapIconAtlas.Icon.POINTER_UP) + height - 1 - y) * MinimapIconAtlas.WIDTH + MinimapIconAtlas.getU(layer) + x];
                        assertEquals(down, up, design + " layer " + layer + " at " + x + ", " + y);
                    }
                }
            }
            // The tip of the pointer is the lowest row, right in the middle
            int tip = pixels[(MinimapIconAtlas.getV(MinimapIconAtlas.Icon.POINTER) + height - 1) * MinimapIconAtlas.WIDTH + MinimapIconAtlas.getU(MinimapIconAtlas.LAYER_OUTLINE) + width / 2];
            assertNotEquals(0, tip >>> 24, design.name());
        }
    }

    @Test
    void theCrossIsPaintedForEveryDesign() {
        for (MinimapDesign design : MinimapDesign.values()) {
            MinimapIconAtlas atlas = MinimapIconAtlas.paint(design);
            assertEquals(8, atlas.getIconWidth(MinimapIconAtlas.Icon.CROSS));
            assertEquals(8, atlas.getIconHeight(MinimapIconAtlas.Icon.CROSS));
        }
    }

    @Test
    void pixelArtScalesCoverWholeScreenPixels() {
        assertEquals(0.5F, SpiffyRenderUtils.snapScaleToPixels(0.72F, 2.0D), DELTA);
        assertEquals(1.0F, SpiffyRenderUtils.snapScaleToPixels(0.9F, 2.0D), DELTA);
        assertEquals(2.0F / 3.0F, SpiffyRenderUtils.snapScaleToPixels(0.72F, 3.0D), DELTA);
        assertEquals(4.0F / 3.0F, SpiffyRenderUtils.snapScaleToPixels(1.3F, 3.0D), DELTA);
        // Every pixel of the art covers at least one pixel of the screen
        assertEquals(1.0F / 3.0F, SpiffyRenderUtils.snapScaleToPixels(0.05F, 3.0D), DELTA);
        assertEquals(1.0F, SpiffyRenderUtils.snapScaleDownToPixels(1.45F, 2.0D), DELTA);
        assertEquals(1.0F, SpiffyRenderUtils.snapScaleDownToPixels(1.0F, 3.0D), DELTA);
        assertEquals(4.0F / 3.0F, SpiffyRenderUtils.snapScaleDownToPixels(1.4F, 3.0D), DELTA);
        assertEquals(0.5F, SpiffyRenderUtils.snapScaleDownToPixels(0.1F, 2.0D), DELTA);
        assertEquals(10.5F, SpiffyRenderUtils.snapToPixel(10.3F, 2.0D), DELTA);
        assertEquals(10.0F + 2.0F / 3.0F, SpiffyRenderUtils.snapToPixel(10.6F, 3.0D), DELTA);
    }

}
