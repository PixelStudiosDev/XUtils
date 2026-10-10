package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.player.SoundUtil;
import dev.pixelstudios.xutils.item.ItemBuilder;
import dev.pixelstudios.xutils.type.MultiMap;
import dev.pixelstudios.xutils.Log;
import dev.pixelstudios.xutils.text.placeholder.PlaceholderMap;
import lombok.Getter;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/** Item displayed in a {@link Menu}, with click actions and optional sound feedback. */
@Getter
public class MenuItem implements Cloneable {

    private static final ClickType[] DEFAULT_CLICK_TYPES = {
            ClickType.LEFT,
            ClickType.SHIFT_LEFT,
            ClickType.RIGHT,
            ClickType.SHIFT_RIGHT
    };

    private static final Map<String, ClickType> CLICK_TYPES = new HashMap<>();

    static {
        CLICK_TYPES.put("left", ClickType.LEFT);
        CLICK_TYPES.put("right", ClickType.RIGHT);
        CLICK_TYPES.put("shift-left", ClickType.SHIFT_LEFT);
        CLICK_TYPES.put("shift-right", ClickType.SHIFT_RIGHT);
    }

    private final ItemBuilder item;
    private final Set<Integer> slots = new HashSet<>();
    private final MultiMap<ClickType, MenuAction> actions = new MultiMap<>();

    private boolean cancelClick = true;
    private String sound;

    /** Creates a menu item from an item stack. */
    public MenuItem(ItemStack item) {
        this.item = new ItemBuilder(item);
    }

    /** Creates a menu item from an item builder. */
    public MenuItem(ItemBuilder item) {
        this.item = item;
    }

    /** Creates a menu item from a configuration section. */
    public MenuItem(ConfigurationSection section) {
        this(section, null);
    }

    /** Creates a menu item from configuration, using a fallback item when required. */
    public MenuItem(ConfigurationSection section, ItemBuilder fallbackItem) {
        this(ItemBuilder.fromConfig(section, fallbackItem));

        if (section.isList("slots")) {
            slots.addAll(section.getIntegerList("slots"));
        } else if (section.isInt("slot")) {
            slots.add(section.getInt("slot"));
        }

        if (section.isList("actions")) {
            section.getStringList("actions").forEach(this::action);
        } else if (section.isConfigurationSection("actions")) {
            ConfigurationSection actionsSection = section.getConfigurationSection("actions");

            for (String key : actionsSection.getKeys(false)) {
                ClickType clickType = CLICK_TYPES.get(key.toLowerCase());

                if (clickType != null) {
                    actionsSection.getStringList(key).forEach(string -> {
                        action(string, clickType);
                    });
                } else {
                    Log.error("Invalid click type for menu action: {}", key);
                }
            }
        }
    }

    /** Adds an action for the supplied click types, or default click types when omitted. */
    public MenuItem action(MenuAction action, ClickType... clickTypes) {
        if (clickTypes.length == 0) {
            clickTypes = DEFAULT_CLICK_TYPES;
        }

        for (ClickType clickType : clickTypes) {
            actions.add(clickType, action);
        }

        return this;
    }

    /** Parses and adds a configured action for the supplied click types. */
    public MenuItem action(String actionString, ClickType... clickTypes) {
        MenuAction action = MenuAction.parse(actionString);

        if (action == null) {
            Log.error("Invalid menu action: {}", actionString);
            return this;
        }

        return action(action, clickTypes);
    }

    /** Adds a runnable action for the supplied click types. */
    public MenuItem action(Runnable action, ClickType... clickTypes) {
        return action(MenuAction.run(action), clickTypes);
    }

    /** Adds an action for left and shift-left clicks. */
    public MenuItem leftAction(Runnable action) {
        return action(action, ClickType.LEFT, ClickType.SHIFT_LEFT);
    }

    /** Adds an action for right and shift-right clicks. */
    public MenuItem rightAction(Runnable action) {
        return action(action, ClickType.RIGHT, ClickType.SHIFT_RIGHT);
    }

    /** Sets whether clicks on this item are cancelled. */
    public MenuItem cancelClick(boolean cancel) {
        this.cancelClick = cancel;
        return this;
    }

    /** Sets the sound identifier played when an action runs. */
    public MenuItem sound(String sound) {
        this.sound = sound;
        return this;
    }

    /** Sets the Bukkit sound played when an action runs. */
    public MenuItem sound(Sound sound) {
        this.sound = sound.toString();
        return this;
    }

    /** Sets placeholders used when rendering the item's text. */
    public MenuItem placeholders(PlaceholderMap placeholders) {
        item.placeholders(placeholders);
        return this;
    }

    /** Adds a text placeholder replacement to the item builder. */
    public MenuItem placeholder(String target, String replacement) {
        item.placeholder(target, replacement);
        return this;
    }

    /** Adds slots where this item should be displayed. */
    public MenuItem slots(int... slots) {
        for (int slot : slots) {
            this.slots.add(slot);
        }
        return this;
    }

    /** Adds slots where this item should be displayed. */
    public MenuItem slots(Collection<Integer> slots) {
        this.slots.addAll(slots);
        return this;
    }

    /** Executes actions registered for an inventory click and applies the cancellation setting. */
    public void onClick(InventoryClickEvent event, Menu menu) {
        ClickType clickType = event.getClick();

        if (actions.containsKey(clickType)) {
            actions.forEach(clickType, action -> {
                action.execute(event, menu);
            });

            SoundUtil.play(menu.getPlayer(), sound);
        }

        event.setCancelled(cancelClick);
    }

    /** Copies this item, including its configured actions, slots, and sound. */
    @Override
    public MenuItem clone() {
        MenuItem clone = new MenuItem(this.item.clone());

        clone.actions.putAll(this.actions);
        clone.slots.addAll(this.slots);
        clone.cancelClick = this.cancelClick;
        clone.sound = this.sound;

        return clone;
    }

}

