package dev.pixelstudios.xutils.item;

import de.tr7zw.changeme.nbtapi.NBT;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.XUtils;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** Strategy for reading and writing string tags on item stacks. */
public interface TagHandler {

    /** Stores a string tag on the item using a key in the plugin's namespace. */
    ItemStack set(ItemStack item, String key, String value);

    /**
     * Stores a string tag on the item using the supplied namespaced key.
     *
     * @throws UnsupportedOperationException if this handler does not support namespaced keys
     */
    ItemStack set(ItemStack item, NamespacedKey key, String value);

    /**
     * Reads a string tag from the item using a key in the plugin's namespace.
     *
     * @return {@code null} if the tag does not exist
     */
    String get(ItemStack item, String key);

    /**
     * Reads a string tag from the item using the supplied namespaced key.
     *
     * @return {@code null} if the tag does not exist
     * @throws UnsupportedOperationException if this handler does not support namespaced keys
     */
    String get(ItemStack item, NamespacedKey key);

    /** Creates a handler that stores tags in the item's persistent data container. */
    static TagHandler modern() {
        return new TagHandler() {

            @Override
            public ItemStack set(ItemStack item, String key, String value) {
                NamespacedKey namespacedKey = new NamespacedKey(XUtils.getPlugin(), key);
                return set(item, namespacedKey, value);
            }

            @Override
            public ItemStack set(ItemStack item, NamespacedKey key, String value) {
                ItemMeta meta = item.getItemMeta();
                meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, value);
                item.setItemMeta(meta);

                return item;
            }

            @Override
            public String get(ItemStack item, String key) {
                NamespacedKey namespacedKey = new NamespacedKey(XUtils.getPlugin(), key);
                return get(item, namespacedKey);
            }

            @Override
            public String get(ItemStack item, NamespacedKey key) {
                return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
            }

        };
    }

    /** Creates a handler that stores tags through the legacy NBT API; its namespaced-key methods are unsupported. */
    static TagHandler legacy() {
        return new TagHandler() {

            @Override
            public ItemStack set(ItemStack item, String key, String value) {
                NBT.modify(item, nbt -> {
                    nbt.setString(key, value);
                });
                return item;
            }

            @Override
            public String get(ItemStack item, String key) {
                return NBT.get(item, nbt -> {
                    return nbt.getString(key);
                });
            }

            @Override
            public ItemStack set(ItemStack item, NamespacedKey key, String value) {
                throw new UnsupportedOperationException("Legacy tag handler does not support NamespacedKey");
            }

            @Override
            public String get(ItemStack item, NamespacedKey key) {
                throw new UnsupportedOperationException("Legacy tag handler does not support NamespacedKey");
            }

        };
    }

    /** Returns the configured tag handler, or chooses one based on the server version. */
    static TagHandler handler() {
        if (XUtils.getCustomTagHandler() != null) {
            return XUtils.getCustomTagHandler();
        } else {
            return VersionUtil.supports(14) ? modern() : legacy();
        }
    }

}
