package onevnl.ru.elytrya.fabric.config;

import java.util.HashMap;
import java.util.Map;

final class ConfigPath {
    private ConfigPath() {
    }

    @SuppressWarnings("unchecked")
    static Object get(Map<String, Object> root, String path) {
        String[] parts = path.split("\\.");
        Object current = root;
        for (String part : parts) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(part);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> set(Map<String, Object> root, String path, Object value) {
        Map<String, Object> newRoot = new HashMap<>(root);
        String[] parts = path.split("\\.");
        Map<String, Object> current = newRoot;

        for (int i = 0; i < parts.length - 1; i++) {
            Object child = current.get(parts[i]);
            Map<String, Object> childMap;
            if (child instanceof Map<?, ?> map) {
                childMap = new HashMap<>((Map<String, Object>) map);
            } else {
                childMap = new HashMap<>();
            }
            current.put(parts[i], childMap);
            current = childMap;
        }

        current.put(parts[parts.length - 1], value);
        return newRoot;
    }
}
