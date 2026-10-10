package dev.pixelstudios.xutils.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Caches and manages plugin configuration files. */
public final class ConfigManager {

    private static ConfigManager instance;

    private final Map<String, Configuration> configurations = new HashMap<>();

    private ConfigManager() {}

    /** Loads and caches a configuration by its resource path. */
    public Configuration load(String path) {
        String key = formatPath(path);

        if (configurations.containsKey(key)) {
            return configurations.get(key);
        }

        Configuration config = new Configuration(key);
        configurations.put(key, config);

        return config;
    }

    /**
     * Loads a configuration and adds missing defaults, excluding the specified path prefixes.
     *
     * @param ignoredKeys path prefixes excluded from the update
     */
    public Configuration update(String path, Set<String> ignoredKeys) {
        Configuration config = load(path);
        config.update(ignoredKeys);

        return config;
    }

    /** Loads a configuration and adds all missing defaults. */
    public Configuration update(String path) {
        return update(path, Collections.emptySet());
    }

    /** Removes a configuration from the cache so that it is loaded again on the next request. */
    public void invalidate(String path) {
        configurations.remove(formatPath(path));
    }

    /** Reloads every cached configuration from disk. */
    public void reloadAll() {
        configurations.values().forEach(Configuration::load);
    }

    /** Saves every cached configuration to disk. */
    public void saveAll() {
        configurations.values().forEach(Configuration::save);
    }

    /** Clears the configuration cache. */
    public void invalidateAll() {
        configurations.clear();
    }

    /** Returns the shared configuration manager instance. */
    public static ConfigManager get() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    /** Adds the {@code .yml} suffix to a path when it is not already present. */
    public static String formatPath(String path) {
        return path.endsWith(".yml") ? path : path + ".yml";
    }

}
