package dev.pixelstudios.xutils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;

import java.util.HashSet;
import java.util.Set;

/** Runs setup actions once when optional plugins become available. */
@UtilityClass
public class Hooks {

    private final Set<String> HOOKS = new HashSet<>();

    /** Runs and records a hook when the named plugin is enabled and not already hooked. */
    public boolean register(String plugin, Runnable function) {
        if (Bukkit.getPluginManager().getPlugin(plugin) == null || HOOKS.contains(plugin)) {
            return false;
        }

        HOOKS.add(plugin);
        function.run();

        Log.info("Hooked into {}.", plugin);

        return true;
    }

    /** Returns whether a hook has been registered for the named plugin. */
    public boolean isRegistered(String plugin) {
        return HOOKS.contains(plugin);
    }

    /** Removes the named plugin from the set of registered hooks. */
    public void unregister(String plugin) {
        HOOKS.remove(plugin);
    }

    /** Clears all registered hook names. */
    public void unregisterAll() {
        HOOKS.clear();
    }

}
