package de.keksuccino.spiffyhud.compat.xaerominimap;

import de.keksuccino.spiffyhud.platform.Services;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Optional support for the waypoints of Xaero's Minimap and its Fair-Play edition. Safe to call when neither is installed.
 */
public final class XaeroMinimapCompat {

    private static final String[] MOD_IDS = {"xaerominimap", "xaerominimapfair"};
    /** Waypoints rarely change, so reading them a few times per second is enough. Compasses still update their positions every frame. */
    private static final long WAYPOINT_REFRESH_INTERVAL_MS = 250L;

    @Nullable
    private static Boolean loaded;
    @Nullable
    private static XaeroWaypointCache waypointCache;

    private XaeroMinimapCompat() {
    }

    /**
     * @return True if Xaero's Minimap (or its Fair-Play edition) is installed and SpiffyHUD can read its waypoints.
     */
    public static boolean isLoaded() {
        if (loaded == null) {
            boolean found = false;
            for (String modId : MOD_IDS) {
                if (Services.PLATFORM.isModLoaded(modId)) {
                    found = true;
                    break;
                }
            }
            loaded = found;
        }
        return loaded && ((waypointCache == null) || !waypointCache.isDisabled());
    }

    /**
     * Returns the waypoints Xaero's Minimap currently shows in the world, with positions scaled to the player's dimension.<br>
     * The returned list is immutable and gets refreshed a few times per second. It is empty when Xaero's Minimap is not installed
     * or when the player is not in a world.
     */
    @NotNull
    public static List<XaeroWaypoint> getWaypoints() {
        if (!isLoaded()) {
            return List.of();
        }
        if (waypointCache == null) {
            // Created here instead of in a field initializer, so the reader class only loads when Xaero's Minimap is installed
            waypointCache = new XaeroWaypointCache(XaeroWaypointReader::read, () -> System.nanoTime() / 1_000_000L, WAYPOINT_REFRESH_INTERVAL_MS);
        }
        return waypointCache.get();
    }

}
