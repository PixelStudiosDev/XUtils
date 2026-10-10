package dev.pixelstudios.xutils.text.placeholder.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** PlaceholderAPI expansion that dispatches requests to registered placeholder parsers. */
public class PAPIExpansion extends PlaceholderExpansion {

    private final Plugin plugin;
    private final String identifier;

    private final List<PAPIPlaceholder> placeholders = new ArrayList<>();

    private PAPIExpansion(Plugin plugin, String identifier) {
        this.plugin = plugin;
        this.identifier = identifier;
    }

    /** Returns the identifier used to prefix this expansion's placeholders. */
    @Override
    public String getIdentifier() {
        return identifier;
    }

    /** Returns the expansion author's name from the owning plugin description. */
    @Override
    public String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }

    /** Returns the owning plugin's version. */
    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    /** Keeps this expansion registered when PlaceholderAPI reloads. */
    @Override
    public boolean persist() {
        return true;
    }

    /** Indicates that this expansion is allowed to register. */
    @Override
    public boolean canRegister() {
        return true;
    }

    /** Returns the first registered parser result that accepts the request, or {@code null} if none does. */
    @Override
    public String onPlaceholderRequest(Player player, String params) {
        for (PAPIPlaceholder placeholder : placeholders) {
            String result = placeholder.parse(player, params);

            if (result != null) {
                return result;
            }
        }

        return null;
    }

    /** Adds placeholder parsers, preferring longer identifiers when matching. */
    public PAPIExpansion addPlaceholders(PAPIPlaceholder... placeholders) {
        this.placeholders.addAll(Arrays.asList(placeholders));
        this.placeholders.sort((a, b) -> b.getId().length() - a.getId().length());
        return this;
    }

    /** Creates and registers an expansion for the supplied plugin and identifier. */
    public static PAPIExpansion register(Plugin plugin, String identifier) {
        PAPIExpansion expansion = new PAPIExpansion(plugin, identifier);
        expansion.register();

        return expansion;
    }

}
