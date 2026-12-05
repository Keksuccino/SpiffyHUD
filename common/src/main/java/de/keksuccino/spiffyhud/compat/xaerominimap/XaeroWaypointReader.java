package de.keksuccino.spiffyhud.compat.xaerominimap;

import org.jetbrains.annotations.NotNull;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;

import java.util.ArrayList;
import java.util.List;

/**
 * The only class that touches the classes of Xaero's Minimap.<br>
 * Never load it before {@link XaeroMinimapCompat#isLoaded()} returned true, because the JVM can't resolve Xaero's classes without the mod.<br>
 * Keep Xaero's types out of the method signatures of this class: the test tasks compile the common sources too and JUnit reflects over
 * every compiled class, but Xaero's Minimap is not on the test runtime classpath.
 */
final class XaeroWaypointReader {

    private static final List<Waypoint> COLLECTED = new ArrayList<>();
    /** Ordinals of the WORLD_MAP_LOCAL and WORLD_MAP_GLOBAL visibility types of Xaero's Minimap. */
    private static final int VISIBILITY_WORLD_MAP_LOCAL = 2;
    private static final int VISIBILITY_WORLD_MAP_GLOBAL = 3;

    private XaeroWaypointReader() {
    }

    @SuppressWarnings("deprecation")
    static void read(@NotNull List<XaeroWaypoint> out) {
        MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null) {
            return;
        }
        try {
            // The same collector Xaero's Minimap uses for its own waypoint rendering, so it respects the selected waypoint set,
            // the "render all sets" option and waypoints of other mods
            session.getWaypointSession().getCollector().collect(COLLECTED);
            if (COLLECTED.isEmpty()) {
                return;
            }
            // Waypoints of another dimension (like the Overworld while in the Nether) need to get scaled to the player's dimension
            double dimensionDivision = session.getDimensionHelper().getDimensionDivision(session.getWorldManager().getCurrentWorld());
            for (Waypoint waypoint : COLLECTED) {
                // Uses the ordinal of the visibility type instead of its enum, because the enum moved to another package in newer
                // versions of Xaero's Minimap, while getVisibilityType() exists in all of them
                if (!isVisibleInWorld(waypoint.isDisabled(), waypoint.getVisibilityType())) {
                    continue;
                }
                String symbol = waypoint.getInitials();
                WaypointColor color = waypoint.getWaypointColor();
                int argb = (color != null) ? (0xFF000000 | (color.getHex() & 0x00FFFFFF)) : 0xFFFFFFFF;
                out.add(new XaeroWaypoint(waypoint.getX(dimensionDivision) + 0.5D, waypoint.getZ(dimensionDivision) + 0.5D, (symbol != null) ? symbol : "", argb));
            }
        } finally {
            COLLECTED.clear();
        }
    }

    /**
     * Mirrors the filter of Xaero's Minimap for its in-world waypoints: disabled waypoints and waypoints that only show on the world map stay hidden.
     */
    private static boolean isVisibleInWorld(boolean disabled, int visibilityType) {
        return !disabled && (visibilityType != VISIBILITY_WORLD_MAP_LOCAL) && (visibilityType != VISIBILITY_WORLD_MAP_GLOBAL);
    }

}
