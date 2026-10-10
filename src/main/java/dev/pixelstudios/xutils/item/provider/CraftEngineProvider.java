package dev.pixelstudios.xutils.item.provider;

import dev.pixelstudios.xutils.item.ItemProvider;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import net.momirealms.craftengine.core.util.Key;
import org.bukkit.inventory.ItemStack;

/** Resolves custom item identifiers supplied by CraftEngine. */
public class CraftEngineProvider extends ItemProvider {

    @Override
    public String[] getIds() {
        return new String[] {
            "craftengine", "ce"
        };
    }

    @Override
    public String getPlugin() {
        return "CraftEngine";
    }

    @Override
    public ItemStack getItem(String item) {
        BukkitItemDefinition customItem = CraftEngineItems.byId(Key.of(item));
        return customItem == null ? null : customItem.buildBukkitItem();
    }

    @Override
    public String getItemKey(ItemStack item) {
        Key key = CraftEngineItems.getCustomItemId(item);
        return key == null ? null : key.asString();
    }

}
