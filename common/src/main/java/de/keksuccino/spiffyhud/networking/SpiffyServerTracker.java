package de.keksuccino.spiffyhud.networking;

import de.keksuccino.fancymenu.networking.ClientPacketUtils;
import org.jetbrains.annotations.NotNull;
import java.lang.ref.WeakReference;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Client-side knowledge of whether the server the client is connected to has SpiffyHUD installed.
 * <p>
 * The packets of SpiffyHUD go through FancyMenu, which sends them to every server that has FancyMenu installed.
 * Servers that only have FancyMenu can't read them and log an error for every single one, so the client only
 * sends packets of SpiffyHUD to servers that announced SpiffyHUD first, see {@link SpiffyServerAnnouncer}.
 * <p>
 * The knowledge belongs to the connection the announcement was received on. The server does not send anything
 * when the player disconnects, so an old connection is simply ignored instead of relying on disconnect callbacks.
 */
public class SpiffyServerTracker {

    public static final SpiffyServerTracker INSTANCE = new SpiffyServerTracker(ClientPacketUtils::getConnectedConnection);

    @NotNull
    private final Supplier<Object> currentConnectionSupplier;
    @NotNull
    private volatile WeakReference<Object> spiffyServerConnection = new WeakReference<>(null);

    /**
     * @param currentConnectionSupplier Supplies the connection the client is currently connected through, or NULL.
     */
    public SpiffyServerTracker(@NotNull Supplier<Object> currentConnectionSupplier) {
        this.currentConnectionSupplier = Objects.requireNonNull(currentConnectionSupplier);
    }

    /**
     * @param connection The connection the server announced SpiffyHUD on.
     */
    public void onSpiffyServerAnnounced(@NotNull Object connection) {
        this.spiffyServerConnection = new WeakReference<>(Objects.requireNonNull(connection));
    }

    public boolean isConnectedToSpiffyServer() {
        Object connection = this.currentConnectionSupplier.get();
        return (connection != null) && (connection == this.spiffyServerConnection.get());
    }

}
