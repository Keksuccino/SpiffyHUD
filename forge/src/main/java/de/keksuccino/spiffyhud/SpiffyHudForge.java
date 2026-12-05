package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.networking.packets.Packets;
import net.minecraftforge.fml.common.Mod;

@Mod(SpiffyHud.MOD_ID)
public class SpiffyHudForge {
    
    public SpiffyHudForge() {

        SpiffyHud.init();

        // Both the client and the server need the packets
        Packets.registerAll();

        SpiffyHudForgeServerEvents.registerAll();

    }

}