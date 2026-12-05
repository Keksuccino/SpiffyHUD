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
}
