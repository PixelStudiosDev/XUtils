package dev.pixelstudios.xutils.config;

import dev.pixelstudios.xutils.io.FileUtil;
import dev.pixelstudios.xutils.config.serializer.ConfigSerializer;
import dev.pixelstudios.xutils.XUtils;
import dev.pixelstudios.xutils.text.TextUtil;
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

public class Configuration extends YamlConfiguration {

    private final File file;
    private final String path;

    public Configuration(File file) {
        this.file = file;
        this.path = file.getName();
        this.load();
    }

    public Configuration(String path) {
        this.path = ConfigManager.formatPath(path);
        this.file = new File(XUtils.getPlugin().getDataFolder(), this.path);
        this.load();
    }

    public void load() {
        try {
            if (!file.exists()) {
                try (InputStream resource = XUtils.getPlugin().getResource(path)) {
                    if (resource == null) {
                        TextUtil.error("Missing configuration resource: " + path);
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

    public void save() {
        try {
            save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean update() {
        return update(Collections.emptySet());
    }

    public boolean update(Set<String> ignoredKeys) {
        YamlConfiguration defaultConfig;

        try (InputStream resource = XUtils.getPlugin().getResource(path)) {
            if (resource == null) {
                TextUtil.error("Missing configuration resource: " + path);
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

    public void invalidate() {
        ConfigManager.get().invalidate(path);
    }

    public <T> void serialize(String path, T object) {
        ConfigSerializer.serialize(object, this, path);
    }

    public <T> T deserialize(String path, Class<T> objectClass) {
        return ConfigSerializer.deserialize(objectClass, this, path);
    }

    public List<ConfigurationSection> getSubSections(String path) {
        return ConfigUtil.getSubSections(getConfigurationSection(path));
    }

}
