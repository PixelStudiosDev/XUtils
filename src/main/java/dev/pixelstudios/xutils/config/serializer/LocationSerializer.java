package dev.pixelstudios.xutils.config.serializer;

import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.text.DecimalFormat;

/** Serializes world locations and their coordinates. */
public class LocationSerializer implements Serializer<Location> {

    private final DecimalFormat formatter = new DecimalFormat("#.##");

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException if the location has no world
     */
    @Override
    public String serialize(Location location) {
        StringBuilder builder = new StringBuilder();

        builder.append(location.getWorld().getName())
                .append(":").append(formatter.format(location.getX()))
                .append(":").append(formatter.format(location.getY()))
                .append(":").append(formatter.format(location.getZ()));

        if (location.getYaw() != 0 && location.getPitch() != 0) {
            builder.append(":").append(formatter.format(location.getYaw()))
                    .append(":").append(formatter.format(location.getPitch()));
        }

        return builder.toString();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the value does not contain four or six colon-separated fields
     * @throws NumberFormatException if a coordinate, yaw, or pitch is not numeric
     */
    @Override
    public Location deserialize(String serialized) {
        String[] split = serialized.replace(" ", "").split(":");

        if (split.length != 4 && split.length != 6) {
            throw new IllegalArgumentException("Invalid location format: " + serialized);
        }

        if (split.length == 4) {
            return new Location(
                    Bukkit.getWorld(split[0]),
                    Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3])
            );
        }

        return new Location(
                Bukkit.getWorld(split[0]),
                Double.parseDouble(split[1]), Double.parseDouble(split[2]), Double.parseDouble(split[3]),
                Float.parseFloat(split[4]), Float.parseFloat(split[5])
        );
    }

}
