package onevnl.ru.elytrya.fabric.config;

import net.fabricmc.loader.api.FabricLoader;
import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfigFiles {
    private final Path configDir;
    private final YamlConfig config;
    private final YamlConfig messages;

    public ModConfigFiles() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("boostybridge");
        this.config = new YamlConfig(configDir.resolve("config.yml"));
        this.messages = new YamlConfig(configDir.resolve("messages.yml"));
    }

    public void init() throws IOException {
        Files.createDirectories(configDir);
        copyDefaultIfMissing("config.yml");
        copyDefaultIfMissing("messages.yml");
        reload();
    }

    public void reload() throws IOException {
        config.load();
        messages.load();
    }

    public YamlConfig config() {
        return config;
    }

    public YamlConfig messages() {
        return messages;
    }

    private void copyDefaultIfMissing(String name) throws IOException {
        Path target = configDir.resolve(name);
        if (Files.exists(target)) {
            return;
        }
        try (InputStream in = BoostyBridgeFabric.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Missing bundled resource: " + name);
            }
            Files.copy(in, target);
        }
    }
}
