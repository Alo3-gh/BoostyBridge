package onevnl.ru.elytrya.fabric;

import onevnl.ru.elytrya.fabric.config.ModConfigFiles;

public class BoostyCore {
    private final ModConfigFiles files;

    public BoostyCore(ModConfigFiles files) {
        this.files = files;
    }

    public void init() {
        // TODO: Rebind gameplay logic to Minecraft 26.1 APIs.
        BoostyBridgeFabric.LOGGER.info("BoostyCore initialized (26.1 compatibility mode)");
    }
}
