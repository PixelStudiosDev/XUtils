package dev.pixelstudios.xutils.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class ConfigManager {

    private static ConfigManager instance;

    private final Map<String, Configuration> configurations = new HashMap<>();

    private ConfigManager() {}

    public Configuration load(String path) {
        String key = formatPath(path);

        if (configurations.containsKey(key)) {
            return configurations.get(key);
        }

        Configuration config = new Configuration(key);
        configurations.put(key, config);

        return config;
    }

    public Configuration update(String path, Set<String> ignoredKeys) {
        Configuration config = load(path);
        config.update(ignoredKeys);

        return config;
    }

    public Configuration update(String path) {
        return update(path, Collections.emptySet());
    }

    public void invalidate(String path) {
        configurations.remove(formatPath(path));
    }

    public void reloadAll() {
        configurations.values().forEach(Configuration::load);
    }

    public void saveAll() {
        configurations.values().forEach(Configuration::save);
    }

    public void invalidateAll() {
        configurations.clear();
    }

    public static ConfigManager get() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    public static String formatPath(String path) {
        return path.endsWith(".yml") ? path : path + ".yml";
    }

}
