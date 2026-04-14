package onevnl.ru.elytrya.fabric.config;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class YamlConfig {
    private final Path path;
    private final Yaml yaml = new Yaml();
    private Map<String, Object> root = Collections.emptyMap();

    public YamlConfig(Path path) {
        this.path = path;
    }

    public void load() throws IOException {
        if (!Files.exists(path)) {
            root = Collections.emptyMap();
            return;
        }

        try (InputStream in = Files.newInputStream(path)) {
            Object data = yaml.load(in);
            if (data instanceof Map<?, ?> map) {
                //noinspection unchecked
                root = (Map<String, Object>) map;
            } else {
                root = Collections.emptyMap();
            }
        }
    }

    public void save() throws IOException {
        try (Writer writer = Files.newBufferedWriter(path)) {
            yaml.dump(root, writer);
        }
    }

    public void set(String key, Object value) {
        root = ConfigPath.set(root, key, value);
    }

    public String getString(String key, String def) {
        Object value = ConfigPath.get(root, key);
        return value == null ? def : String.valueOf(value);
    }

    public boolean getBoolean(String key, boolean def) {
        Object value = ConfigPath.get(root, key);
        if (value instanceof Boolean b) {
            return b;
        }
        if (value instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        return def;
    }

    public long getLong(String key, long def) {
        Object value = ConfigPath.get(root, key);
        if (value instanceof Number n) {
            return n.longValue();
        }
        if (value instanceof String s) {
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    @SuppressWarnings("unchecked")
    public List<String> getStringList(String key) {
        Object value = ConfigPath.get(root, key);
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return Collections.emptyList();
    }
}
