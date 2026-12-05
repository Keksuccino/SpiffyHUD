package de.keksuccino.spiffyhud.networking.packets.structure.structures;

import de.keksuccino.fancymenu.networking.PacketHandler;
import de.keksuccino.fancymenu.util.threading.MainThreadTaskExecutor;
import de.keksuccino.spiffyhud.networking.SpiffyServerTracker;
import de.keksuccino.spiffyhud.util.level.StructureUtils;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;

public class StructuresPacketLogic {

    private static final Logger LOGGER = LogManager.getLogger();

    public static void sendStructuresTo(@NotNull ServerPlayer player) {
        StructuresPacket packet = new StructuresPacket();
        List<String> keys = new ArrayList<>();
        StructureUtils.getAllStructureKeys(player.level().registryAccess()).forEach(structureResourceKey -> keys.add(structureResourceKey.identifier().toString()));
        packet.keys = keys;
        PacketHandler.sendToClient(player, packet);
    }

    protected static boolean handleOnServer(@NotNull StructuresPacket packet, @NotNull ServerPlayer sender) {
        sendStructuresTo(sender);
        return true;
    }

    protected static boolean handleOnClient(@NotNull StructuresPacket packet, @NotNull Connection connection) {
        if (packet.keys != null) {
            SpiffyServerTracker.INSTANCE.onSpiffyServerAnnounced(connection);
            MainThreadTaskExecutor.executeInMainThread(() -> {
                StructuresPacket.CACHED_SERVER_STRUCTURE_KEYS.clear();
                StructuresPacket.CACHED_SERVER_STRUCTURE_KEYS.addAll(packet.keys);
            }, MainThreadTaskExecutor.ExecuteTiming.PRE_CLIENT_TICK);
            return true;
        }
        return false;
    }

}
