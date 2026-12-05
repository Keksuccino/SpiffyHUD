package de.keksuccino.spiffyhud.networking.packets.structure.structures;

import de.keksuccino.fancymenu.networking.Packet;
import de.keksuccino.spiffyhud.networking.SpiffyServerAnnouncer;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Carries all structures of the server to the client. The server sends it to every joining player, which also tells
 * the client that the server has SpiffyHUD installed, see {@link SpiffyServerAnnouncer}.
 * <p>
 * Clients of older SpiffyHUD versions request it every time they open a screen, so the server still answers these requests.
 */
public class StructuresPacket extends Packet {

    private static final Logger LOGGER = LogManager.getLogger();

    public static final List<String> CACHED_SERVER_STRUCTURE_KEYS = Collections.synchronizedList(new ArrayList<>());

    public List<String> keys;

    @Override
    public boolean processPacket(@Nullable ServerPlayer sender) {
        if (sender == null) return false;
        return StructuresPacketLogic.handleOnServer(this, sender);
    }

    @Override
    public boolean processClientPacket(@NotNull Connection connection) {
        return StructuresPacketLogic.handleOnClient(this, connection);
    }

}
