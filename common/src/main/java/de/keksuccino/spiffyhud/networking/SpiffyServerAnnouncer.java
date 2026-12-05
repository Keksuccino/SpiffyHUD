package de.keksuccino.spiffyhud.networking;

import de.keksuccino.fancymenu.networking.PacketHandler;
import de.keksuccino.spiffyhud.networking.packets.structure.structures.StructuresPacket;
import de.keksuccino.spiffyhud.networking.packets.structure.structures.StructuresPacketLogic;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Tells players that join the server that the server has SpiffyHUD installed, so their SpiffyHUD knows that it can
 * send its packets to the server, see {@link SpiffyServerTracker}.
 * <p>
 * The announcement is a {@link StructuresPacket} with all structures of the server, which the client needs anyway.
 * Older SpiffyHUD versions already know that packet, so their clients don't log errors about an unknown packet.
 * <p>
 * FancyMenu only sends packets to players after their FancyMenu handshake, which happens shortly after joining,
 * and there is no event for it. So joined players stay pending until FancyMenu knows them as FancyMenu clients,
 * or until they leave, which is the case for all players without FancyMenu.
 * <p>
 * Only gets used on the server thread.
 */
public class SpiffyServerAnnouncer {

    private static final Set<UUID> PENDING_PLAYERS = new LinkedHashSet<>();

    public static void onPlayerJoined(@NotNull ServerPlayer player) {
        PENDING_PLAYERS.add(player.getUUID());
    }

    public static void onServerTickEnd(@NotNull MinecraftServer server) {
        if (PENDING_PLAYERS.isEmpty()) return;
        PlayerList playerList = server.getPlayerList();
        Iterator<UUID> iterator = PENDING_PLAYERS.iterator();
        while (iterator.hasNext()) {
            // Looked up again every tick, because respawning replaces the player instance
            ServerPlayer player = playerList.getPlayer(iterator.next());
            if (player == null) {
                // Left the server, or belongs to a previous integrated server that stopped before the player was announced
                iterator.remove();
            } else if (PacketHandler.isFancyMenuClient(player)) {
                StructuresPacketLogic.sendStructuresTo(player);
                iterator.remove();
            }
        }
    }

}
