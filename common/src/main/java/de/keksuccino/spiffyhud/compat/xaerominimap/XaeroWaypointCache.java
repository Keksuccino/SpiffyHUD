package de.keksuccino.spiffyhud.compat.xaerominimap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * Keeps the waypoints of Xaero's Minimap for a short time, so compasses don't have to ask Xaero's Minimap every frame.<br>
 * Stops reading for good when the installed Xaero's Minimap is missing classes or methods SpiffyHUD needs (an older or newer API).
 */
final class XaeroWaypointCache {

    private static final Logger LOGGER = LogManager.getLogger("SpiffyHUD-XaeroWaypointCache");

    @NotNull
    private final WaypointReader reader;
    @NotNull
    private final LongSupplier clockMs;
    private final long refreshIntervalMs;
    private final List<XaeroWaypoint> readBuffer = new ArrayList<>();
    @NotNull
    private List<XaeroWaypoint> cached = List.of();
    private long lastRefreshMs;
    private boolean hasRefreshed = false;
    private boolean disabled = false;
    private boolean readFailureLogged = false;

    XaeroWaypointCache(@NotNull WaypointReader reader, @NotNull LongSupplier clockMs, long refreshIntervalMs) {
        this.reader = reader;
        this.clockMs = clockMs;
        this.refreshIntervalMs = refreshIntervalMs;
    }

    @NotNull
    List<XaeroWaypoint> get() {
        if (this.disabled) {
            return List.of();
        }
        long now = this.clockMs.getAsLong();
        if (this.hasRefreshed && ((now - this.lastRefreshMs) < this.refreshIntervalMs)) {
            return this.cached;
        }
        this.hasRefreshed = true;
        this.lastRefreshMs = now;
        try {
            this.reader.read(this.readBuffer);
            this.cached = this.readBuffer.isEmpty() ? List.of() : List.copyOf(this.readBuffer);
        } catch (LinkageError error) {
            this.disabled = true;
            this.cached = List.of();
            LOGGER.error("[SPIFFYHUD] The installed version of Xaero's Minimap is not compatible with SpiffyHUD's waypoint support! Compasses will not show its waypoints.", error);
        } catch (RuntimeException ex) {
            this.cached = List.of();
            if (!this.readFailureLogged) {
                this.readFailureLogged = true;
                LOGGER.error("[SPIFFYHUD] Failed to read the waypoints of Xaero's Minimap! This gets logged only once.", ex);
            }
        } finally {
            this.readBuffer.clear();
        }
        return this.cached;
    }

    boolean isDisabled() {
        return this.disabled;
    }

    @FunctionalInterface
    interface WaypointReader {

        /**
         * Adds all waypoints that should currently be visible to the given list.
         */
        void read(@NotNull List<XaeroWaypoint> out);

    }

}
