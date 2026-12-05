package de.keksuccino.spiffyhud.customization.elements.minimap;

import org.jetbrains.annotations.NotNull;
import java.util.Locale;

/**
 * The design presets of the minimap.<br>
 * A design decides how the frame and the icons are drawn (their shapes, bevels and ornaments) and gives every color of the minimap a value.
 * Applying a design copies its colors into the color properties of the element, so users can change every color afterwards.
 */
public enum MinimapDesign {

    /** Fits into the HUD of Minecraft: the stone frame of the hotbar, with the dark slot color behind unexplored parts of the map. */
    VANILLA(3, 0, new Palette("#939393", "#000000", "#636363", "#272505BA", "#FFFFFF", "#FFFFFF", "#FF5555", "#E0E0E0", "#FF5555", "#FFFF55", "#55FFFF", "#FF5555")),
    /** A modern pixel art look: slim dark glass frame with rounded corners, cyan accents and a soft inner shadow. */
    MODERN(2, 4, new Palette("#1D2533", "#0A0E14F2", "#4CC9F0", "#0E131BD9", "#F4F7FF", "#FFFFFF", "#4CC9F0", "#C9D2E0", "#FF5D73", "#8BE38B", "#B69CFF", "#FF5D73")),
    /** A cozy, classic pixel art look: wooden picture frame with brass trim and rivets, around a map drawn on parchment. */
    COZY(5, 0, new Palette("#8B5A2B", "#2B1A10", "#D9A441", "#D6BE96", "#FFF4E2", "#D9382F", "#B3312C", "#4A3220", "#C8412E", "#5E9E3A", "#3D73B8", "#7A1F1A"));

    /** The design of new elements and of elements that got saved without a design. */
    public static final MinimapDesign DEFAULT = VANILLA;

    /** How many pixels the frame covers, measured from the outer edge of the minimap to the first pixel of the map. */
    public final int frameThickness;
    /** The radius of the rounded corners of rectangular minimaps, in pixels. */
    public final int cornerRadius;
    @NotNull
    public final Palette palette;

    MinimapDesign(int frameThickness, int cornerRadius, @NotNull Palette palette) {
        this.frameThickness = frameThickness;
        this.cornerRadius = cornerRadius;
        this.palette = palette;
    }

    @NotNull
    public String getLocalizationKey() {
        return "spiffyhud.elements.minimap.design." + this.name().toLowerCase(Locale.ROOT);
    }

    /**
     * If the dots of the design are round, which also leaves the corners of the outline of waypoints out.
     */
    public boolean hasRoundIcons() {
        return this != VANILLA;
    }

    /**
     * The colors of a design as hex strings in the {@code #RRGGBB} or {@code #RRGGBBAA} format FancyMenu uses.
     */
    public record Palette(@NotNull String frame, @NotNull String frameOutline, @NotNull String frameDetail, @NotNull String mapBackground, @NotNull String mapTint, @NotNull String playerArrow, @NotNull String north, @NotNull String directions, @NotNull String hostileMobs, @NotNull String passiveMobs, @NotNull String players, @NotNull String deathPoint) {
    }

}
