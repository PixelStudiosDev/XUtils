package dev.pixelstudios.xutils.config;

import dev.pixelstudios.xutils.FileUtil;
import dev.pixelstudios.xutils.config.serializer.ConfigSerializer;
import dev.pixelstudios.xutils.XUtils;
import dev.pixelstudios.xutils.Log;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** YAML configuration with resource loading, updates, and registered serializers. */
public class Configuration extends YamlConfiguration {

    private final File file;
    private final String path;

    /** Loads a configuration from the specified file. */
    public Configuration(File file) {
        this.file = file;
        this.path = file.getName();
        this.load();
    }

    /** Loads a configuration resource from the plugin data folder. */
    public Configuration(String path) {
        this.path = ConfigManager.formatPath(path);
        this.file = new File(XUtils.getPlugin().getDataFolder(), this.path);
        this.load();
    }

    /** Loads this configuration from disk, copying the bundled default if needed. */
    public void load() {
        try {
            if (!file.exists()) {
                try (InputStream resource = XUtils.getPlugin().getResource(path)) {
                    if (resource == null) {
                        Log.error("Missing configuration resource: {}", path);
                        return;
                    }
                    FileUtil.copy(resource, file);
                }
            }
            load(file);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
    }

    /** Saves this configuration to its associated file. */
    public void save() {
        try {
            save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Adds missing values from the bundled default configuration.
     *
     * @return {@code true} if at least one value was added; otherwise {@code false}
     */
    public boolean update() {
        return update(Collections.emptySet());
    }

    /**
     * Adds missing default values unless their paths start with an ignored prefix.
     *
     * @param ignoredKeys paths whose matching prefixes should be excluded from updates
     * @return {@code true} if at least one value was added; otherwise {@code false}
     */
    public boolean update(Set<String> ignoredKeys) {
        YamlConfiguration defaultConfig;

        try (InputStream resource = XUtils.getPlugin().getResource(path)) {
            if (resource == null) {
                Log.error("Missing configuration resource: {}", path);
                return false;
            }
            try (InputStreamReader reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
                defaultConfig = YamlConfiguration.loadConfiguration(reader);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        boolean updated = false;

        for (String key : defaultConfig.getKeys(true)) {
            if (!contains(key)) {
                if (ignoredKeys.stream().anyMatch(key::startsWith)) continue;

                set(key, defaultConfig.get(key));
                updated = true;
            }
        }

        if (updated) {
            save();
        }
        return updated;
    }

    /** Removes this configuration from the manager's cache. */
    public void invalidate() {
        ConfigManager.get().invalidate(path);
    }

    /** Serializes an object and stores it at the specified configuration path. */
    public <T> void serialize(String path, T object) {
        ConfigSerializer.serialize(object, this, path);
    }

    /** Deserializes the value at the specified path to the requested type. */
    public <T> T deserialize(String path, Class<T> objectClass) {
        return ConfigSerializer.deserialize(objectClass, this, path);
    }

    /** Returns the immediate child sections at the specified path. */
    public List<ConfigurationSection> getSubSections(String path) {
        return ConfigUtil.getSubSections(getConfigurationSection(path));
    }

}
