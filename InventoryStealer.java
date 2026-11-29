package dev.inventorystealer;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryStealer implements ModInitializer {
    public static final String MOD_ID = "inventorystealer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        StealerEvents.register();
        LOGGER.info("Inventory Stealer loaded.");
    }
}
