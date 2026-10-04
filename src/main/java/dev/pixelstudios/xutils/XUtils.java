package dev.pixelstudios.xutils;

import dev.pixelstudios.xutils.item.TagHandler;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.UtilityClass;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

@UtilityClass
public final class XUtils {

    private static Plugin plugin;

    @Getter @Setter
    private static TagHandler customTagHandler;

    public static void init(Plugin pluginInstance) {
        if (plugin != null) {
            throw new IllegalStateException("XUtils has already been initialized!");
        }

        plugin = pluginInstance;
    }

    public static Plugin getPlugin() {
        if (plugin == null) {
            try {
                plugin = JavaPlugin.getProvidingPlugin(XUtils.class);
            } catch (Exception e) {
                throw new IllegalStateException("XUtils has not been initialized! Please call XUtils.init(plugin) in your plugin's onEnable() method.", e);
            }
        }

        return plugin;
    }

}
