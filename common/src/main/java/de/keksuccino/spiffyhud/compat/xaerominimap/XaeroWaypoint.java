package de.keksuccino.spiffyhud.compat.xaerominimap;

import org.jetbrains.annotations.NotNull;

/**
 * A waypoint of Xaero's Minimap, decoupled from Xaero's own classes.
 *
 * @param x      Block X of the waypoint center, already scaled to the dimension the player is in.
 * @param z      Block Z of the waypoint center, already scaled to the dimension the player is in.
 * @param symbol The initials Xaero's Minimap shows on the waypoint icon. Can be empty.
 * @param color  The waypoint color as opaque ARGB.
 */
public record XaeroWaypoint(double x, double z, @NotNull String symbol, int color) {

    public static final int DARK_SYMBOL_COLOR = 0xFF1E1E1E;
    public static final int LIGHT_SYMBOL_COLOR = 0xFFFFFFFF;
    /** Waypoint colors with a perceived brightness above this get a dark symbol. */
    private static final int DARK_SYMBOL_BRIGHTNESS_THRESHOLD = 150;

    /**
     * Returns the color of the symbol on a waypoint of the given color, so the symbol stays readable:
     * dark on bright colors like yellow or white, white on dark colors. Ignores the alpha of the waypoint color.
     */
    public static int getSymbolColor(int waypointColor) {
        int red = (waypointColor >> 16) & 0xFF;
        int green = (waypointColor >> 8) & 0xFF;
        int blue = waypointColor & 0xFF;
        // Perceived brightness (ITU-R BT.601)
        int brightness = (red * 299 + green * 587 + blue * 114) / 1000;
        return (brightness > DARK_SYMBOL_BRIGHTNESS_THRESHOLD) ? DARK_SYMBOL_COLOR : LIGHT_SYMBOL_COLOR;
    }

}
