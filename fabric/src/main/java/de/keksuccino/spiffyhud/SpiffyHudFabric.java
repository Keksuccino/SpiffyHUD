package de.keksuccino.spiffyhud;

import de.keksuccino.spiffyhud.networking.packets.Packets;
import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SpiffyHudFabric implements ModInitializer {

    private static final Logger LOGGER = LogManager.getLogger();
    
    @Override
    public void onInitialize() {

        // SpiffyHud.init(); moved to MixinScreenCustomization in common

        // Both the client and the server need the packets
        Packets.registerAll();

        SpiffyHudFabricServerEvents.registerAll();

    }

}
