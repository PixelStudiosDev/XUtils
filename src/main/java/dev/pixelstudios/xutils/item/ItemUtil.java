package dev.pixelstudios.xutils.item;

import com.cryptomorin.xseries.XMaterial;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.text.StringComparison;
import dev.pixelstudios.xutils.text.TextUtil;
import lombok.experimental.UtilityClass;
import me.clip.placeholderapi.PlaceholderAPI;
import dev.pixelstudios.xutils.text.placeholder.PlaceholderMap;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Operations for item tags, matching, placeholders, and inventories. */
@UtilityClass
public class ItemUtil {

    /**
     * Returns a string tag from an item using a key string.
     *
     * @return {@code null} if the tag does not exist
     */
    public static String getTag(ItemStack item, String key) {
        return TagHandler.handler().get(item, key);
    }

    /**
     * Returns a string tag from an item using a namespaced key.
     *
     * @return {@code null} if the tag does not exist
     * @throws UnsupportedOperationException if the selected tag handler does not support namespaced keys
     */
    public static String getTag(ItemStack item, NamespacedKey key) {
        return TagHandler.handler().get(item, key);
    }

    /** Sets a string tag on an item using a key string. */
    public static ItemStack setTag(ItemStack item, String key, String value) {
        return TagHandler.handler().set(item, key, value);
    }

    /**
     * Sets a string tag on an item using a namespaced key.
     *
     * @throws UnsupportedOperationException if the selected tag handler does not support namespaced keys
     */
    public static ItemStack setTag(ItemStack item, NamespacedKey key, String value) {
        return TagHandler.handler().set(item, key, value);
    }

    /** Returns whether an item has a nonempty tag for the specified key. */
    public static boolean hasTag(ItemStack item, String key) {
        String tag = getTag(item, key);
        return tag != null && !tag.isEmpty();
    }

    /**
     * Returns whether an item has a nonempty tag for the specified namespaced key.
     *
     * @throws UnsupportedOperationException if the selected tag handler does not support namespaced keys
     */
    public static boolean hasTag(ItemStack item, NamespacedKey key) {
        String tag = getTag(item, key);
        return tag != null && !tag.isEmpty();
    }

    /** Resolves PlaceholderAPI tokens in an item's name and lore when the plugin is enabled. */
    public static ItemStack parsePlaceholders(ItemStack item, OfflinePlayer player) {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return setNameAndLore(
                    item,
                    text -> TextUtil.color(PlaceholderAPI.setPlaceholders(player, text)),
                    lines -> TextUtil.color(PlaceholderAPI.setPlaceholders(player, lines))
            );
        }
        return item;
    }

    /** Resolves the supplied placeholders in an item's name and lore. */
    public static ItemStack parsePlaceholders(ItemStack item, PlaceholderMap placeholders) {
        return setNameAndLore(item, placeholders::parse, placeholders::parse);
    }

    /** Returns whether an item matches at least one material or custom-item pattern. */
    public static boolean matches(ItemStack item, List<String> match) {
        return match.stream().anyMatch(value -> matches(item, value));
    }

    /** Matches a material or custom item identifier, supporting the comparison wildcards. */
    public static boolean matches(ItemStack item, String match) {
        String[] parts = match.split(":", 2);

        if (parts.length == 2) {
            String key = ItemProvider.lookupCustomId(item);
            return StringComparison.test(key, parts[1], StringComparison.Operator.MATCHES);
        } else {
            String material = XMaterial.matchXMaterial(item).name();
            return StringComparison.test(material, match, StringComparison.Operator.MATCHES);
        }
    }

    /** Adds items to a player's inventory and drops any overflow at their location. */
    public static void give(Player player, ItemStack... items) {
        Map<Integer, ItemStack> remaining = player.getInventory().addItem(items);

        for (ItemStack item : remaining.values()) {
            player.getWorld().dropItem(player.getLocation(), item);
        }
    }

    /** Removes the requested amount from the selected hand, clearing it if depleted. */
    public static void removeItemInHand(Player player, int amount, EquipmentSlot hand) {
        ItemStack item = VersionUtil.supports(9) ?
                (hand == EquipmentSlot.HAND ? player.getInventory().getItemInMainHand() : player.getInventory().getItemInOffHand()) :
                player.getInventory().getItemInHand();

        if (item.getAmount() <= amount) {
            if (VersionUtil.supports(9)) {
                if (hand == EquipmentSlot.HAND) {
                    player.getInventory().setItemInMainHand(null);
                } else {
                    player.getInventory().setItemInOffHand(null);
                }
            } else {
                player.getInventory().setItemInHand(null);
            }
        } else {
            item.setAmount(item.getAmount() - amount);
        }
    }

    /** Removes the requested amount from the player's main hand. */
    public static void removeItemInHand(Player player, int amount) {
        removeItemInHand(player, amount, EquipmentSlot.HAND);
    }

    /** Applies transformations to the display name and lore of an item. */
    public static ItemStack setNameAndLore(
            ItemStack item,
            Function<String, String> name,
            Function<List<String>, List<String>> lore
    ) {
        ItemMeta meta = item.getItemMeta();

        if (meta.hasDisplayName()) {
            meta.setDisplayName(name.apply(meta.getDisplayName()));
        }
        if (meta.hasLore()) {
            meta.setLore(lore.apply(meta.getLore()));
        }

        item.setItemMeta(meta);
        return item;
    }

}
