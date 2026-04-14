package onevnl.ru.elytrya.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import onevnl.ru.elytrya.fabric.config.ModConfigFiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoostyBridgeFabric implements ModInitializer {
    public static final String MOD_ID = "boostybridge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ModConfigFiles configFiles;
    private static BoostyCore core;

    @Override
    public void onInitialize() {
        LOGGER.info("BoostyBridge Fabric bootstrap started");
        configFiles = new ModConfigFiles();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            try {
                configFiles.init();
                core = new BoostyCore(configFiles);
                core.init();
                LOGGER.info("Config loaded from config/boostybridge");
            } catch (Exception e) {
                LOGGER.error("Failed to initialize config files", e);
            }
        });
    }

    public static ModConfigFiles getConfigFiles() {
        return configFiles;
    }
}
