package dev.pixelstudios.xutils.world;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
/** Queries WorldGuard regions associated with locations. */
public class ProtectionUtil {

    /** Returns the identifiers of regions containing the location. */
    public static Set<String> getRegions(Location location) {
        if (!Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
            return Collections.emptySet();
        }

        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        return query.getApplicableRegions(BukkitAdapter.adapt(location)).getRegions().stream()
                .map(ProtectedRegion::getId)
                .collect(Collectors.toSet());
    }

}
