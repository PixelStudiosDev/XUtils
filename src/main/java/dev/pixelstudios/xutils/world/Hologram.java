package dev.pixelstudios.xutils.world;

import dev.pixelstudios.xutils.text.TextUtil;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

/** Displays a group of floating text lines using invisible armor stands. */
@Getter
public class Hologram {

    private final List<ArmorStand> stands = new ArrayList<>();
    private final List<String> lines;

    private Location location;
    private boolean visible = true;

    /** Creates and displays a hologram at a location with the supplied lines. */
    public Hologram(Location location, List<String> lines) {
        this.location = location;
        this.lines = lines;

        update();
    }

    /** Creates an empty hologram at a location. */
    public Hologram(Location location) {
        this(location, new ArrayList<>());
    }

    /** Adds a line to the bottom of the hologram. */
    public void addLine(String line) {
        this.lines.add(line);

        if (visible) {
            update();
        }
    }

    /** Replaces all hologram lines. */
    public void setLines(List<String> lines) {
        this.lines.clear();
        this.lines.addAll(lines);

        if (visible) {
            update();
        }
    }

    /** Removes all lines from the hologram. */
    public void clear() {
        this.lines.clear();

        if (visible) {
            update();
        }
    }

    /** Shows or hides the hologram by spawning or removing its armor stands. */
    public void setVisible(boolean visible) {
        if (this.visible == visible) return;
        this.visible = visible;

        if (visible) {
            update();
        } else {
            destroy();
        }
    }

    /** Moves the hologram to a new location. */
    public void setLocation(Location location) {
        this.location = location;

        if (visible) {
            update();
        }
    }

    /** Removes the hologram's entities from the world. */
    public void destroy() {
        this.visible = false;

        stands.forEach(ArmorStand::remove);
        stands.clear();
    }

    private void update() {
        destroy();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            ArmorStand stand = spawnStand(line, location.clone().add(0, 0.3 * (lines.size() - 1 - i), 0));
            stands.add(stand);
        }
    }

    private static ArmorStand spawnStand(String name, Location location) {
        ArmorStand stand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);

        stand.setGravity(false);
        stand.setRemoveWhenFarAway(false);
        stand.setVisible(false);
        stand.setCanPickupItems(false);
        stand.setArms(false);
        stand.setBasePlate(false);
        stand.setMarker(true);
        stand.setCustomNameVisible(true);
        stand.setCustomName(TextUtil.color(name));

        return stand;
    }

}
