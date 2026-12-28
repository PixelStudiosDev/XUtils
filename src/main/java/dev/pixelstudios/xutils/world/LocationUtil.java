package dev.pixelstudios.xutils.world;

import dev.pixelstudios.xutils.config.serializer.ConfigSerializer;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.List;

/** Helpers for querying and formatting player and world locations. */
@UtilityClass
public class LocationUtil {

    private static final BlockFace[] AXIS = { BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST };

    /** Returns the face of the block targeted by a player, or {@code null} if none is found. */
    public static BlockFace getTargetedFace(Player player, int maxDistance) {
        List<Block> targets = player.getLastTwoTargetBlocks(null, maxDistance);
        if (targets.size() != 2 || !targets.get(1).getType().isOccluding()) return null;

        Block target = targets.get(1);
        Block adjacent = targets.get(0);

        return target.getFace(adjacent);
    }

    /** Returns the cardinal direction the player is facing. */
    public static BlockFace getFacing(Player player) {
        if (VersionUtil.supports(13)) {
            return player.getFacing();
        } else {
            return AXIS[Math.round(player.getLocation().getYaw() / 90f) & 0x3].getOppositeFace();
        }
    }

    /** Formats a location as its world name and integer block coordinates. */
    public static String format(Location location) {
        return location.getWorld().getName() + ", x: " + location.getBlockX() + ", y: " + location.getBlockY() + ", z: " + location.getBlockZ();
    }

    /** Serializes a location to {@code world:x:y:z:yaw:pitch}. */
    public static String serialize(Location location) {
        return ConfigSerializer.serialize(location);
    }

    /** Deserializes a location from {@code world:x:y:z:yaw:pitch}. */
    public static Location parse(String serialized) {
        return ConfigSerializer.deserialize(serialized, Location.class);
    }

    /** Returns whether a movement event crosses a block boundary. */
    public static boolean hasMovedBlock(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to == null) return false;

        Location from = event.getFrom();
        return from.getBlockX() != to.getBlockX()
                || from.getBlockY() != to.getBlockY()
                || from.getBlockZ() != to.getBlockZ();
    }

}
