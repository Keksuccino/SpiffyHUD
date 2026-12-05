package de.keksuccino.spiffyhud.networking;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpiffyServerTrackerTest {

    private final Object connection = new Object();
    private final AtomicReference<Object> currentConnection = new AtomicReference<>(this.connection);
    private final SpiffyServerTracker tracker = new SpiffyServerTracker(this.currentConnection::get);

    @Test
    void serversWithoutAnnouncementDontHaveSpiffy() {
        assertFalse(this.tracker.isConnectedToSpiffyServer());
    }

    @Test
    void announcedServerHasSpiffy() {
        this.tracker.onSpiffyServerAnnounced(this.connection);
        assertTrue(this.tracker.isConnectedToSpiffyServer());
    }

    @Test
    void announcementOfOldConnectionGetsIgnored() {
        this.tracker.onSpiffyServerAnnounced(this.connection);

        // Joined a server without SpiffyHUD afterwards, which never announces anything
        this.currentConnection.set(new Object());
        assertFalse(this.tracker.isConnectedToSpiffyServer());
    }

    @Test
    void newConnectionNeedsItsOwnAnnouncement() {
        Object oldConnection = new Object();
        this.tracker.onSpiffyServerAnnounced(oldConnection);
        assertFalse(this.tracker.isConnectedToSpiffyServer());

        this.tracker.onSpiffyServerAnnounced(this.connection);
        assertTrue(this.tracker.isConnectedToSpiffyServer());
    }

    @Test
    void notConnectedToAnyServer() {
        this.tracker.onSpiffyServerAnnounced(this.connection);
        this.currentConnection.set(null);
        assertFalse(this.tracker.isConnectedToSpiffyServer());
    }

}
