package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.commands.SpiffyCommands;
import de.keksuccino.spiffyhud.networking.SpiffyServerAnnouncer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SpiffyHudForgeServerEvents {

    public static void registerAll() {

        MinecraftForge.EVENT_BUS.register(new SpiffyHudForgeServerEvents());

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
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) SpiffyServerAnnouncer.onServerTickEnd(event.getServer());
    }

}
