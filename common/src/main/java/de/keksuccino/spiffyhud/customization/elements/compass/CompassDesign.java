package de.keksuccino.spiffyhud.customization.elements.compass;

import de.keksuccino.spiffyhud.customization.elements.minimap.MinimapDesign;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;

/**
 * The design presets of the compass.<br>
 * The pixel art designs share their frames and icons with the designs of the minimap. Applying a design copies its colors and {@link Options}
 * into the settings of the element, so users can change everything afterwards. Only the frame and the icons of the design stay part of it.
 */
public enum CompassDesign {

    /** Fits into the HUD of Minecraft: the stone frame and the dark slot color of the hotbar, white needles with black outlines and text with shadows. */
    VANILLA(MinimapDesign.VANILLA, new Options(CompassElement.TextLayout.SINGLE_ROW, CompassElement.TickLinePosition.BOTTOM, "25", true, true, true, CompassElement.NeedleStyle.POINTERS, false), new Palette("#272505BA", "#939393", "#000000", "#636363", "#04040466", "#FFFFFF", "#D0D0D0", "#FFFFFF66", "#FFFFFF", "#FF5555", "#BDBDBD", "#FFFFFF", "#FF5555", "#FF5555", "#FFFF55")),
    /** A modern pixel art look: slim dark glass frame with rounded corners and cyan accents. */
    MODERN(MinimapDesign.MODERN, new Options(CompassElement.TextLayout.SINGLE_ROW, CompassElement.TickLinePosition.BOTTOM, "25", false, true, true, CompassElement.NeedleStyle.POINTERS, false), new Palette("#0E131BD9", "#1D2533", "#0A0E14F2", "#4CC9F0", "#4CC9F01F", "#F4F7FF", "#C9D2E0", "#C9D2E059", "#F4F7FF", "#4CC9F0", "#8A96AB", "#4CC9F0", "#FF5D73", "#FF5D73", "#8BE38B")),
    /** A cozy, classic pixel art look: wooden frame with brass trim and rivets, around a scale drawn with ink on parchment. */
    COZY(MinimapDesign.COZY, new Options(CompassElement.TextLayout.SINGLE_ROW, CompassElement.TickLinePosition.BOTTOM, "25", false, true, true, CompassElement.NeedleStyle.POINTERS, false), new Palette("#D6BE96", "#8B5A2B", "#2B1A10", "#D9A441", "#8B5A2B26", "#4A3220", "#6B4A2E", "#4A322073", "#4A3220", "#B3312C", "#7A5A3A", "#D9382F", "#7A1F1A", "#C8412E", "#5E9E3A")),
    /**
     * The original look of the compass: plain lines and boxes without a frame, and outlined text.<br>
     * Its colors and options are the original defaults of the compass, so compasses that got saved with them keep looking the same.
     * That's also why its colors are in the AARRGGBB format, which FancyMenu reads as RRGGBBAA.
     */
    SIMPLE(null, new Options(CompassElement.TextLayout.STACKED, CompassElement.TickLinePosition.CENTERED, "60", false, false, false, CompassElement.NeedleStyle.LINE, true), new Palette("#B0101010", "#939393", "#000000", "#636363", "#C0FFFFFF", "#FFFFFFFF", "#FFFFFFFF", "#99FFFFFF", "#FFFFFFFF", "#FFFFFFFF", "#FFDCDCDC", "#FFFF4545", "#FF66C3FF", "#FFFF4A4A", "#FFFFE15A"));

    /** The design of new elements. */
    public static final CompassDesign DEFAULT = VANILLA;
    /** The design of elements that got saved before compasses had designs, so they keep looking like they did. */
    public static final CompassDesign LEGACY = SIMPLE;

    /** The design of the minimap whose frame and icons this design uses, or null for designs without pixel art. */
    @Nullable
    public final MinimapDesign art;
    @NotNull
    public final Options options;
    @NotNull
    public final Palette palette;

    CompassDesign(@Nullable MinimapDesign art, @NotNull Options options, @NotNull Palette palette) {
        this.art = art;
        this.options = options;
        this.palette = palette;
    }

    public boolean hasArt() {
        return this.art != null;
    }

    /**
     * If the icons of the design are round, which also leaves the corners of waypoints and labels out.
     */
    public boolean hasRoundIcons() {
        return (this.art != null) && this.art.hasRoundIcons();
    }

    @NotNull
    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @NotNull
    public String getLocalizationKey() {
        return "spiffyhud.elements.compass.design." + this.getName();
    }

    /**
     * Returns the design with the given name, as {@link #getName()} returns it, or null if there is no design with that name.
     */
    @Nullable
    public static CompassDesign byName(@Nullable String name) {
        if (name == null) return null;
        for (CompassDesign design : values()) {
            if (design.getName().equals(name.trim().toLowerCase(Locale.ROOT))) return design;
        }
        return null;
    }

    /**
     * The settings a design sets besides its colors.
     *
     * @param tickLineLength The length of the long tick lines in percent of the height of the scale, as the setting stores it.
     * @param outlinedText If the outlines of all texts are on.
     */
    public record Options(@NotNull CompassElement.TextLayout textLayout, @NotNull CompassElement.TickLinePosition tickLinePosition, @NotNull String tickLineLength, boolean shadows, boolean pixelPerfectText, boolean labelPlates, @NotNull CompassElement.NeedleStyle needleStyle, boolean outlinedText) {
    }

    /**
     * The colors of a design as hex strings in the {@code #RRGGBB} or {@code #RRGGBBAA} format FancyMenu uses.
     */
    public record Palette(@NotNull String background, @NotNull String frame, @NotNull String frameOutline, @NotNull String frameDetail, @NotNull String bar, @NotNull String cardinalTicks, @NotNull String degreeTicks, @NotNull String minorTicks, @NotNull String cardinalText, @NotNull String northText, @NotNull String degreeText, @NotNull String needle, @NotNull String deathPointer, @NotNull String hostileDots, @NotNull String passiveDots) {
    }

}
