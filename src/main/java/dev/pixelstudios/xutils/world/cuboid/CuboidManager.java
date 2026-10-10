package dev.pixelstudios.xutils.world.cuboid;

import dev.pixelstudios.xutils.Events;
import dev.pixelstudios.xutils.world.LocationUtil;
import dev.pixelstudios.xutils.world.cuboid.event.CuboidEnterEvent;
import dev.pixelstudios.xutils.world.cuboid.event.CuboidExitEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks cuboids and fires enter and exit events as players move between them. */
public class CuboidManager implements Listener {

    private static CuboidManager instance;

    private final Set<Cuboid> cuboids = ConcurrentHashMap.newKeySet();

    private CuboidManager() {
        Events.register(this);
    }

    /** Adds a cuboid to movement tracking. */
    public void register(Cuboid cuboid) {
        cuboids.add(cuboid);
    }

    /** Removes a cuboid from movement tracking. */
    public void unregister(Cuboid cuboid) {
        cuboids.remove(cuboid);
    }

    /** Handles player movement when it crosses a block boundary. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!LocationUtil.hasMovedBlock(event)) return;
        processMovement(event.getPlayer(), event);
    }

    /** Handles player teleports and dispatches cuboid boundary events. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (event.getTo() == null) return;
        processMovement(event.getPlayer(), event);
    }

    private void processMovement(Player player, PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();

        for (Cuboid cuboid : cuboids) {
            boolean wasIn = cuboid.isInside(from);
            boolean isIn = cuboid.isInside(to);

            if (wasIn == isIn) continue;

            if (!wasIn) {
                if (Events.call(new CuboidEnterEvent(player, cuboid))) {
                    preventMovement(event);
                    return;
                }

                cuboid.triggerEnter(player);
            } else {
                if (Events.call(new CuboidExitEvent(player, cuboid))) {
                    preventMovement(event);
                    return;
                }

                cuboid.triggerExit(player);
            }
        }
    }

    private void preventMovement(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) {
            event.setCancelled(true);
            return;
        }

        Location safe = event.getFrom().clone();
        safe.setYaw(event.getTo().getYaw());
        safe.setPitch(event.getTo().getPitch());
        event.setTo(safe);
    }

    /** Returns the shared cuboid manager, registering its event listener on first access. */
    public static CuboidManager get() {
        if (instance == null) {
            instance = new CuboidManager();
        }
        return instance;
    }

}
