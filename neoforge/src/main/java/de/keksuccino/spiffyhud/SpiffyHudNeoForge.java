package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.networking.packets.Packets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

@Mod(SpiffyHud.MOD_ID)
public class SpiffyHudNeoForge {
    
    public SpiffyHudNeoForge(@NotNull IEventBus eventBus) {

        // SpiffyHud.init(); moved to MixinScreenCustomization in common

        // Both the client and the server need the packets
        Packets.registerAll();

        SpiffyHudNeoForgeServerEvents.registerAll();
        
    }

}
