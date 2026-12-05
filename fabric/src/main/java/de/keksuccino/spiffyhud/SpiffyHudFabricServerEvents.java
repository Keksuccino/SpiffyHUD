package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.commands.SpiffyCommands;
import de.keksuccino.spiffyhud.networking.SpiffyServerAnnouncer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class SpiffyHudFabricServerEvents {

    public static void registerAll() {

        registerCommands();

        registerServerAnnouncer();

    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SpiffyCommands.registerAll(dispatcher));
    }

    private static void registerServerAnnouncer() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SpiffyServerAnnouncer.onPlayerJoined(handler.getPlayer()));
        ServerTickEvents.END_SERVER_TICK.register(SpiffyServerAnnouncer::onServerTickEnd);
    }

}
