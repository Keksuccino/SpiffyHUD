package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.commands.SpiffyCommands;
import de.keksuccino.spiffyhud.networking.SpiffyServerAnnouncer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class SpiffyHudNeoForgeServerEvents {

    public static void registerAll() {

        NeoForge.EVENT_BUS.register(new SpiffyHudNeoForgeServerEvents());

    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        SpiffyCommands.registerAll(event.getDispatcher());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SpiffyServerAnnouncer.onPlayerJoined(player);
    }

    @SubscribeEvent
    public void onServerTickPost(ServerTickEvent.Post event) {
        SpiffyServerAnnouncer.onServerTickEnd(event.getServer());
    }

}
