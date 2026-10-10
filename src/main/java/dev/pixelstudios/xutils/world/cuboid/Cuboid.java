package dev.pixelstudios.xutils.world.cuboid;

import com.cryptomorin.xseries.XBlock;
import com.cryptomorin.xseries.XMaterial;
import dev.pixelstudios.xutils.config.serializer.ConfigSerializer;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Getter
public class Cuboid implements Iterable<Block> {

    private final World world;
    private final int xMin, yMin, zMin;
    private final int xMax, yMax, zMax;

    private final Consumer<Player> onEnter, onExit;

    private Cuboid(Location first, Location second, Consumer<Player> onEnter, Consumer<Player> onExit) {
        Objects.requireNonNull(first, "first corner must not be null");
        Objects.requireNonNull(second, "second corner must not be null");

        if (first.getWorld() == null || second.getWorld() == null
                || !Objects.equals(first.getWorld(), second.getWorld())) {
            throw new IllegalArgumentException("Cuboid corners must be in the same world");
        }

        this.world = first.getWorld();

        this.xMin = Math.min(first.getBlockX(), second.getBlockX());
        this.yMin = Math.min(first.getBlockY(), second.getBlockY());
        this.zMin = Math.min(first.getBlockZ(), second.getBlockZ());

        this.xMax = Math.max(first.getBlockX(), second.getBlockX());
        this.yMax = Math.max(first.getBlockY(), second.getBlockY());
        this.zMax = Math.max(first.getBlockZ(), second.getBlockZ());

        this.onEnter = onEnter;
        this.onExit = onExit;
    }

    public void triggerEnter(Player player) {
        if (this.onEnter != null) {
            this.onEnter.accept(player);
        }
    }

    public void triggerExit(Player player) {
        if (this.onExit != null) {
            this.onExit.accept(player);
        }
    }

    public void destroy() {
        CuboidManager.get().unregister(this);
    }

    public void fill(String material) {
        XMaterial xMaterial = XMaterial.matchXMaterial(material).orElse(XMaterial.STONE);

        for (Block block : this) {
            XBlock.setType(block, xMaterial);
        }
    }

    public void fillRandom(List<String> materials) {
        if (materials.isEmpty()) return;

        List<XMaterial> xMaterials = materials.stream()
                .map(mat -> XMaterial.matchXMaterial(mat).orElse(XMaterial.STONE))
                .toList();

        for (Block block : this) {
            int index = ThreadLocalRandom.current().nextInt(xMaterials.size());
            XBlock.setType(block, xMaterials.get(index));
        }
    }

    public void replace(Set<String> fromMaterials, String toMaterial) {
        Set<XMaterial> fromXMaterials = fromMaterials.stream()
                .map(XMaterial::matchXMaterial)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        Optional<XMaterial> toXMaterial = XMaterial.matchXMaterial(toMaterial);

        if (fromXMaterials.isEmpty() || toXMaterial.isEmpty()) return;

        XMaterial target = toXMaterial.get();

        for (Block block : this) {
            if (fromXMaterials.contains(XBlock.getType(block))) {
                XBlock.setType(block, target);
            }
        }
    }

    public void replace(String fromMaterial, String toMaterial) {
        replace(Collections.singleton(fromMaterial), toMaterial);
    }

    public boolean isInside(Location location) {
        if (location == null) return false;

        return Objects.equals(location.getWorld(), world)
                && location.getBlockX() >= xMin && location.getBlockX() <= xMax
                && location.getBlockY() >= yMin && location.getBlockY() <= yMax
                && location.getBlockZ() >= zMin && location.getBlockZ() <= zMax;
    }

    public boolean isInside(Block block) {
        if (block == null) return false;
        return isInside(block.getLocation());
    }

    public long getBlockCount() {
        return (long) (xMax - xMin + 1) * (yMax - yMin + 1) * (zMax - zMin + 1);
    }

    @Override
    public Iterator<Block> iterator() {
        return new CuboidIterator();
    }

    private class CuboidIterator implements Iterator<Block> {

        private int nextX = xMin;
        private int nextY = yMin;
        private int nextZ = zMin;

        @Override
        public boolean hasNext() {
            return nextX <= xMax && nextY <= yMax && nextZ <= zMax;
        }

        @Override
        public Block next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more blocks in cuboid iterator");
            }

            Block block = world.getBlockAt(nextX, nextY, nextZ);

            nextZ++;
            if (nextZ > zMax) {
                nextZ = zMin;
                nextY++;
                if (nextY > yMax) {
                    nextY = yMin;
                    nextX++;
                }
            }

            return block;
        }

    }

    @Getter
    public static class Builder {

        private Location first;
        private Location second;
        private Consumer<Player> onEnter;
        private Consumer<Player> onExit;

        public Builder first(Location first) {
            this.first = first;
            return this;
        }

        public Builder second(Location second) {
            this.second = second;
            return this;
        }

        public boolean hasFirst() {
            return first != null;
        }

        public boolean hasSecond() {
            return second != null;
        }

        public boolean isComplete() {
            return hasFirst() && hasSecond()
                    && first.getWorld() != null
                    && Objects.equals(first.getWorld(), second.getWorld());
        }

        public Builder onEnter(Consumer<Player> onEnter) {
            this.onEnter = onEnter;
            return this;
        }

        public Builder onExit(Consumer<Player> onExit) {
            this.onExit = onExit;
            return this;
        }

        public Cuboid build() {
            if (!isComplete()) {
                throw new IllegalStateException("Cannot build cuboid, both corners must be set and in the same world");
            }

            Cuboid cuboid = new Cuboid(first, second, onEnter, onExit);
            CuboidManager.get().register(cuboid);

            return cuboid;
        }

        public Builder load(ConfigurationSection section) {
            if (section.isString("pos1")) {
                this.first = ConfigSerializer.deserialize(section.getString("pos1"), Location.class);
            }
            if (section.isString("pos2")) {
                this.second = ConfigSerializer.deserialize(section.getString("pos2"), Location.class);
            }
            return this;
        }

        public void save(ConfigurationSection section) {
            if (first != null) {
                section.set("pos1", ConfigSerializer.serialize(first));
            }
            if (second != null) {
                section.set("pos2", ConfigSerializer.serialize(second));
            }
        }

    }

}
