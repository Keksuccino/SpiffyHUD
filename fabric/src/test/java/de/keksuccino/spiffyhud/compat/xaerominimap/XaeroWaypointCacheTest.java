package de.keksuccino.spiffyhud.compat.xaerominimap;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XaeroWaypointCacheTest {

    private static final long REFRESH_INTERVAL_MS = 250L;
    private static final XaeroWaypoint HOME = new XaeroWaypoint(10.5D, -20.5D, "H", 0xFF55FF55);
    private static final XaeroWaypoint MINE = new XaeroWaypoint(-300.5D, 42.5D, "M", 0xFFFFAA00);

    private final AtomicLong clock = new AtomicLong(1_000L);
    private final AtomicInteger reads = new AtomicInteger();

    private XaeroWaypointCache createCache(XaeroWaypointCache.WaypointReader reader) {
        return new XaeroWaypointCache(out -> {
            this.reads.incrementAndGet();
            reader.read(out);
        }, this.clock::get, REFRESH_INTERVAL_MS);
    }

    @Test
    void firstGetReadsTheWaypoints() {
        XaeroWaypointCache cache = this.createCache(out -> out.add(HOME));
        assertEquals(List.of(HOME), cache.get());
        assertEquals(1, this.reads.get());
    }

    @Test
    void getReusesTheWaypointsWithinTheRefreshInterval() {
        XaeroWaypointCache cache = this.createCache(out -> out.add(HOME));
        cache.get();
        this.clock.addAndGet(REFRESH_INTERVAL_MS - 1L);
        assertEquals(List.of(HOME), cache.get());
        assertEquals(1, this.reads.get());
    }

    @Test
    void getReadsAgainOnceTheRefreshIntervalPassed() {
        List<XaeroWaypoint> source = new ArrayList<>(List.of(HOME));
        XaeroWaypointCache cache = this.createCache(out -> out.addAll(source));
        cache.get();
        source.add(MINE);
        this.clock.addAndGet(REFRESH_INTERVAL_MS);
        assertEquals(List.of(HOME, MINE), cache.get());
        assertEquals(2, this.reads.get());
    }

    @Test
    void returnedListIsAnImmutableSnapshot() {
        List<XaeroWaypoint> source = new ArrayList<>(List.of(HOME));
        XaeroWaypointCache cache = this.createCache(out -> out.addAll(source));
        List<XaeroWaypoint> first = cache.get();
        source.add(MINE);
        this.clock.addAndGet(REFRESH_INTERVAL_MS);
        cache.get();
        assertEquals(List.of(HOME), first);
        assertThrows(UnsupportedOperationException.class, () -> first.add(MINE));
    }

    @Test
    void emptyReadReturnsAnEmptyList() {
        XaeroWaypointCache cache = this.createCache(out -> {
        });
        assertTrue(cache.get().isEmpty());
        assertFalse(cache.isDisabled());
    }

    @Test
    void runtimeExceptionReturnsAnEmptyListAndRetriesAfterTheInterval() {
        AtomicInteger calls = new AtomicInteger();
        XaeroWaypointCache cache = this.createCache(out -> {
            out.add(MINE);
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException("Xaero's Minimap is not ready yet");
            }
        });
        assertTrue(cache.get().isEmpty());
        assertFalse(cache.isDisabled());
        this.clock.addAndGet(REFRESH_INTERVAL_MS - 1L);
        assertTrue(cache.get().isEmpty());
        assertEquals(1, this.reads.get());
        this.clock.addAndGet(1L);
        assertEquals(List.of(MINE), cache.get());
        assertEquals(2, this.reads.get());
    }

    @Test
    void linkageErrorDisablesTheCacheForGood() {
        XaeroWaypointCache cache = this.createCache(out -> {
            out.add(HOME);
            throw new NoSuchMethodError("xaero.hud.minimap.waypoint.WaypointSession.getCollector()");
        });
        assertTrue(cache.get().isEmpty());
        assertTrue(cache.isDisabled());
        this.clock.addAndGet(REFRESH_INTERVAL_MS * 10L);
        assertTrue(cache.get().isEmpty());
        assertEquals(1, this.reads.get());
    }

}
