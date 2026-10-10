package dev.pixelstudios.xutils.reflection;

import dev.pixelstudios.xutils.XUtils;
import dev.pixelstudios.xutils.Log;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Provides server-version checks and compatibility wrappers for Bukkit APIs. */
@UtilityClass
@SuppressWarnings("deprecation")
public class VersionUtil {

    /** Parsed major and minor components of the running server version, or {@code -1} if parsing failed. */
    public static int MAJOR_VERSION, MINOR_VERSION;

    private static final MethodHandle ITEM_META_SPIGOT;
    private static final MethodHandle SET_UNBREAKABLE;

    private static final MethodHandle POTION_CONSTRUCTOR;
    private static final MethodHandle POTION_APPLY;
    private static final boolean HAS_LEGACY_POTION;

    private static final MethodHandle INVENTORY_VIEW_SET_TITLE;

    static {
        Pattern pattern = Pattern.compile("^(?:1\\.)?(\\d+)(?:\\.(\\d+))?");
        Matcher matcher = pattern.matcher(Bukkit.getBukkitVersion());

        if (matcher.find()) {
            MAJOR_VERSION = Integer.parseInt(matcher.group(1));
            MINOR_VERSION = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : 0;
        } else {
            Log.error("Failed to parse Minecraft server version: {}", Bukkit.getBukkitVersion());
            MAJOR_VERSION = MINOR_VERSION = -1;
        }

        // Unbreakable support for <1.12
        MethodHandle spigot = null;
        MethodHandle setUnbreakable = null;

        if (!supports(12)) {
            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                // meta.spigot() -> ItemMeta.Spigot
                Class<?> spigotClass = Class.forName("org.bukkit.inventory.meta.ItemMeta$Spigot");
                spigot = lookup.findVirtual(ItemMeta.class, "spigot", MethodType.methodType(spigotClass));
                // spigot.setUnbreakable(boolean)
                setUnbreakable = lookup.findVirtual(
                        spigotClass,
                        "setUnbreakable",
                        MethodType.methodType(void.class, boolean.class)
                );
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }

        ITEM_META_SPIGOT = spigot;
        SET_UNBREAKABLE = setUnbreakable;

        // Legacy Potion support
        MethodHandle constructor = null;
        MethodHandle apply = null;
        boolean hasPotion = false;

        try {
            Class<?> potionClass = Class.forName("org.bukkit.potion.Potion");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            // new Potion(PotionType, int, boolean, boolean)
            constructor = lookup.findConstructor(
                    potionClass,
                    MethodType.methodType(void.class, PotionType.class, int.class, boolean.class, boolean.class)
            );
            // potion.apply(ItemStack)
            apply = lookup.findVirtual(
                    potionClass,
                    "apply",
                    MethodType.methodType(void.class, ItemStack.class)
            );

            hasPotion = true;
        } catch (Throwable ignored) {}

        POTION_CONSTRUCTOR = constructor;
        POTION_APPLY = apply;
        HAS_LEGACY_POTION = hasPotion;

        // InventoryView#setTitle support
        // InventoryView is an abstract class on 1.20
        MethodHandle setTitle = null;

        try {
            Class<?> viewClass = Class.forName("org.bukkit.inventory.InventoryView");

            if (!viewClass.isInterface()) {
                setTitle = MethodHandles.publicLookup().findVirtual(
                        viewClass,
                        "setTitle",
                        MethodType.methodType(void.class, String.class)
                );
            }
        } catch (Throwable ignored) {}

        INVENTORY_VIEW_SET_TITLE = setTitle;
    }

    /** Returns whether the server's major version is at least the specified version. */
    public static boolean supports(int major) {
        return MAJOR_VERSION >= major;
    }

    /** Returns whether the server version is at least the specified major and minor version. */
    public static boolean supports(int major, int minor) {
        return MAJOR_VERSION > major || (MAJOR_VERSION == major && MINOR_VERSION >= minor);
    }

    /** Sets the unbreakable flag using the API available on the current server version. */
    public static void setUnbreakable(ItemMeta meta, boolean unbreakable) {
        if (supports(12)) {
            meta.setUnbreakable(unbreakable);
        } else if (ITEM_META_SPIGOT != null && SET_UNBREAKABLE != null) {
            try {
                Object spigot = ITEM_META_SPIGOT.invoke(meta);
                SET_UNBREAKABLE.invoke(spigot, unbreakable);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }

    /** Applies an effect using the legacy splash-potion API when available. */
    public static void applyLegacySplashPotion(ItemStack item, PotionEffect effect) {
        if (!HAS_LEGACY_POTION) return;

        try {
            PotionType type = PotionType.getByEffect(effect.getType());
            int level = effect.getAmplifier() + 1;
            boolean splash = true;
            boolean extended = effect.getDuration() > 200;

            Object potion = POTION_CONSTRUCTOR.invoke(type, level, splash, extended);
            POTION_APPLY.invoke(potion, item);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /** Changes an open inventory title when supported by the server version. */
    public static void setInventoryTitle(InventoryView view, String title) {
        if (!supports(20)) return;

        if (INVENTORY_VIEW_SET_TITLE != null) {
            try {
                INVENTORY_VIEW_SET_TITLE.invoke(view, title);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        } else {
            view.setTitle(title);
        }
    }

    /** Makes a target player visible to a viewer using the version-compatible API. */
    public static void showPlayer(Player viewer, Player target) {
        if (supports(12)) {
            viewer.showPlayer(XUtils.getPlugin(), target);
        } else {
            viewer.showPlayer(target);
        }
    }

    /** Hides a target player from a viewer using the version-compatible API. */
    public static void hidePlayer(Player viewer, Player target) {
        if (supports(12)) {
            viewer.hidePlayer(XUtils.getPlugin(), target);
        } else {
            viewer.hidePlayer(target);
        }
    }

    /** Sets whether a target player is visible to a viewer. */
    public static void setVisibility(Player viewer, Player target, boolean visible) {
        if (visible) {
            showPlayer(viewer, target);
        } else {
            hidePlayer(viewer, target);
        }
    }

}
