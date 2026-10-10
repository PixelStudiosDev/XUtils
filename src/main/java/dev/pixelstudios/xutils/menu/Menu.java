package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.Log;
import dev.pixelstudios.xutils.item.ItemBuilder;
import dev.pixelstudios.xutils.item.ItemUtil;
import lombok.Getter;
import lombok.Setter;
import dev.pixelstudios.xutils.Tasks;
import dev.pixelstudios.xutils.text.placeholder.PlaceholderMap;
import dev.pixelstudios.xutils.text.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Base class for inventory menus with configurable items and periodic updates. */
@Getter
public abstract class Menu implements InventoryHolder {

    protected final Player player;
    protected ConfigurationSection config;
    protected final PlaceholderMap placeholders = new PlaceholderMap();

    private final InventoryType inventoryType;

    private final Map<Integer, MenuItem> items = new HashMap<>();
    private final Map<String, MenuItem> itemCache = new HashMap<>();

    private Inventory inventory;
    private BukkitTask updateTask;

    @Setter
    private Set<Integer> draggableSlots = new HashSet<>();
    @Setter
    private boolean autoUpdate = true;
    @Setter
    private boolean updateTitle = false;
    @Setter
    private int updateInterval = 20;
    @Setter
    private boolean parsePlaceholders = true;
    @Setter
    private boolean allowCustomItems = true;

    /** Creates a menu for a player using the specified inventory type. */
    public Menu(Player player, InventoryType type) {
        this.player = player;
        this.inventoryType = type;

        this.placeholders.add("player", player.getName());
        this.placeholders.add("uuid", player.getUniqueId().toString());

        MenuListener.register();
    }

    /** Creates a chest menu for a player using the supplied configuration section. */
    public Menu(Player player, ConfigurationSection section) {
        this(player, InventoryType.CHEST);
        this.config = section;
    }

    /** Creates an unconfigured chest menu for a player. */
    public Menu(Player player) {
        this(player, InventoryType.CHEST);
    }

    /** Returns the menu item assigned to a slot, or {@code null} when empty. */
    public MenuItem getItem(int slot) {
        return items.get(slot);
    }

    /** Assigns a menu item to all of its configured slots. */
    public MenuItem setItem(MenuItem item) {
        if (item.getSlots().contains(-1)) {
            return item;
        }

        item.getSlots().forEach(slot -> {
            if (slot < 0 || slot >= getRows() * 9) {
                Log.error("Slot {} is out of bounds for menu '{}'", slot, getTitle());
                return;
            }

            items.put(slot, item);
        });

        return item;
    }

    /** Loads and assigns an item by key from the menu configuration. */
    public MenuItem setItem(String key) {
        return setItem(key, null);
    }

    /** Loads and assigns a configured item, using a fallback builder if needed. */
    public MenuItem setItem(String key, ItemBuilder fallbackItem) {
        if (itemCache.containsKey(key)) {
            return setItem(itemCache.get(key).clone());
        }

        ConfigurationSection section = config.getConfigurationSection("items." + key);

        if (section == null) {
            Log.error("Missing item '{}' in menu '{}'. To hide this item, set 'slot' to -1 instead.", key, getTitle());
            return null;
        }

        MenuItem item = new MenuItem(section, fallbackItem);
        itemCache.put(key, item);

        return setItem(item.clone());
    }

    /** Assigns an item to every border slot of the menu. */
    public void fillBorders(MenuItem item) {
        for (int i = 0; i < getRows() * 9; i++) {
            if (i < 9 || i % 9 == 0 || i % 9 == 8 || i >= getRows() * 9 - 9) {
                items.put(i, item);
            }
        }
    }

    /** Opens the menu for its player and starts automatic updates when enabled. */
    public void open() {
        Tasks.sync(() -> {
            if (inventory == null) {
                if (getRows() < 1 || getRows() > 6) {
                    Log.error("Invalid row count for menu '{}' ({})", getTitle(), getRows());
                    return;
                }

                if (inventoryType != InventoryType.CHEST) {
                    this.inventory = Bukkit.createInventory(this, inventoryType, processText(getTitle()));
                } else {
                    this.inventory = Bukkit.createInventory(this, getRows() * 9, processText(getTitle()));
                }
            }

            if (updateTask != null) updateTask.cancel();

            updateInventory();
            player.openInventory(inventory);

            if (autoUpdate) {
                this.updateTask = Tasks.repeat(this::updateInventory, updateInterval, updateInterval);
            }
        });
    }

    /** Closes the player's inventory. */
    public void close() {
        player.closeInventory();
    }

    /** Rebuilds displayed items by calling {@link #update()} and applying placeholders. */
    public void updateInventory() {
        items.clear();

        // Custom items - lower priority
        updateCustomItems();
        // Default items - higher priority
        update();

        // Don't overwrite draggable slots
        items.keySet().removeAll(draggableSlots);

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (draggableSlots.contains(slot)) continue;

            MenuItem item = items.get(slot);
            ItemStack stack = item == null ? null : processItem(item);

            if (!Objects.equals(inventory.getItem(slot), stack)) {
                inventory.setItem(slot, stack);
            }
        }

        updateTitle();
    }

    /** Adds slots that players may move items through without menu updates overwriting them. */
    public void addDraggableSlots(Integer... slots) {
        draggableSlots.addAll(Arrays.asList(slots));
    }

    /** Adds placeholder values that are parsed in menu titles and items. */
    public void addPlaceholders(PlaceholderMap map) {
        placeholders.merge(map);
    }

    /** Returns the configured row count, defaulting to six rows. */
    public int getRows() {
        return config != null ? config.getInt("rows", 6) : 6;
    }

    /** Returns the configured menu title, defaulting to {@code Menu}. */
    public String getTitle() {
        return config != null ? config.getString("title", "Menu") : "Menu";
    }

    /** Called by the menu listener when this menu is closed. */
    public void onClose() {}

    /** Updates this menu's contents before its configured items and placeholders are applied. */
    public abstract void update();

    /** Returns the Bukkit inventory created for this menu. */
    @Override
    public Inventory getInventory() {
        return inventory;
    }

    private void updateCustomItems() {
        if (!allowCustomItems || config == null || !config.isConfigurationSection("custom-items")) {
            return;
        }

        for (String key : config.getConfigurationSection("custom-items").getKeys(false)) {
            if (itemCache.containsKey("custom:" + key)) {
                setItem(itemCache.get("custom:" + key).clone());
                continue;
            }

            MenuItem item = new MenuItem(config.getConfigurationSection("custom-items." + key));
            itemCache.put("custom:" + key, item);

            setItem(item.clone());
        }
    }

    private void updateTitle() {
        if (!VersionUtil.supports(20)) {
            return;
        }

        if (!updateTitle || !inventory.getViewers().contains(player)) {
            return;
        }

        String title = processText(getTitle());
        VersionUtil.setInventoryTitle(player.getOpenInventory(), title);
    }

    private ItemStack processItem(MenuItem item) {
        ItemBuilder builder = item.getItem();

        if (builder.getTexture() != null && builder.getTexture().equalsIgnoreCase("{player}")) {
            builder.texture(player.getName());
        }

        ItemStack stack = builder.build();

        ItemUtil.parsePlaceholders(stack, placeholders);

        if (parsePlaceholders) {
            ItemUtil.parsePlaceholders(stack, player);
        }

        return stack;
    }

    private String processText(String text) {
        text = placeholders.parse(text);

        if (parsePlaceholders) {
            text = TextUtil.parsePlaceholders(player, text);
        }

        return TextUtil.color(text);
    }

}
