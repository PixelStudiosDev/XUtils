package dev.pixelstudios.xutils.item;

import com.cryptomorin.xseries.XEnchantment;
import com.cryptomorin.xseries.profiles.builder.XSkull;
import com.cryptomorin.xseries.profiles.objects.Profileable;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.text.TextUtil;
import dev.pixelstudios.xutils.text.placeholder.PlaceholderMap;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.potion.PotionEffect;

import java.util.Arrays;
import java.util.List;

/** Fluent builder for creating and customizing Bukkit item stacks. */
@SuppressWarnings("deprecation")
public final class ItemBuilder implements Cloneable {

    private static final Profileable FALLBACK_PROFILE = Profileable.username("MHF_Steve");

    private ItemStack item;
    private ItemMeta meta;

    private PlaceholderMap placeholders = new PlaceholderMap();

    @Getter
    private String texture;
    private boolean legacySplash;

    /** Creates a builder initialized from a copy of the supplied item stack. */
    public ItemBuilder(ItemStack item) {
        this.item = item;
        this.meta = item.getItemMeta();
    }

    /** Creates a builder for a new item of the specified material. */
    public ItemBuilder(Material material) {
        this(new ItemStack(material));
    }

    /** Creates a builder from an item identifier supported by a registered provider. */
    public static ItemBuilder of(String item) {
        return ItemProvider.parse(item);
    }

    /** Creates a builder from the item definition in a configuration section. */
    public static ItemBuilder fromConfig(ConfigurationSection section) {
        return ItemProvider.fromConfig(section, null);
    }

    /** Creates a builder from a configuration section, using a fallback for missing data. */
    public static ItemBuilder fromConfig(ConfigurationSection section, ItemBuilder fallbackItem) {
        return ItemProvider.fromConfig(section, fallbackItem);
    }

    /** Applies potion effects using legacy splash potion behavior where needed. */
    public ItemBuilder legacySplash() {
        this.legacySplash = true;
        return this;
    }

    /** Sets the display name after translating legacy color codes. */
    public ItemBuilder name(String name) {
        meta.setDisplayName(TextUtil.color(name));
        return this;
    }

    /** Replaces the item lore after translating legacy color codes. */
    public ItemBuilder lore(List<String> lore) {
        meta.setLore(TextUtil.color(lore));
        return this;
    }

    /** Replaces the item lore using the supplied lines. */
    public ItemBuilder lore(String... lore) {
        lore(Arrays.asList(lore));
        return this;
    }

    /** Appends lines to the existing item lore. */
    public ItemBuilder addLore(List<String> lines) {
        List<String> lore = meta.getLore();
        lore.addAll(TextUtil.color(lines));
        meta.setLore(lore);
        return this;
    }

    /** Appends lines to the existing item lore. */
    public ItemBuilder addLore(String... lines) {
        addLore(Arrays.asList(lines));
        return this;
    }

    /** Sets the stack amount. */
    public ItemBuilder amount(int amount) {
        item.setAmount(amount);
        return this;
    }

    /** Sets item damage using the API supported by the current server version. */
    public ItemBuilder durability(short durability) {
        if (VersionUtil.supports(13)) {
            if (meta instanceof Damageable damageable) {
                damageable.setDamage(durability);
            }
        } else {
            item.setDurability(durability);
        }
        return this;
    }

    /** Applies a color to supported leather, firework, or potion metadata. */
    public ItemBuilder color(Color color) {
        if (meta instanceof LeatherArmorMeta leatherArmorMeta) {
            leatherArmorMeta.setColor(color);

        } else if (meta instanceof FireworkMeta fireworkMeta) {
            fireworkMeta.addEffect(FireworkEffect.builder().withColor(color).build());

        } else if (meta instanceof PotionMeta potionMeta && VersionUtil.supports(11)) {
            potionMeta.setColor(color);
        }
        return this;
    }

    /** Adds a firework effect when the item is a firework. */
    public ItemBuilder fireworkEffect(FireworkEffect effect) {
        if (meta instanceof FireworkMeta fireworkMeta) {
            fireworkMeta.addEffect(effect);
        }
        return this;
    }

    /** Sets the armor trim when supported by the item and server version. */
    public ItemBuilder trim(ArmorTrim trim) {
        if (meta instanceof ArmorMeta armorMeta && VersionUtil.supports(20)) {
            armorMeta.setTrim(trim);
        }
        return this;
    }

    /** Adds a potion effect and applies legacy splash behavior when requested. */
    public ItemBuilder effect(PotionEffect effect) {
        if (legacySplash) {
            VersionUtil.applyLegacySplashPotion(item, effect);
        } else {
            ((PotionMeta) meta).addCustomEffect(effect, true);

            if (VersionUtil.supports(11)) {
                color(effect.getType().getColor());
            }
            if (!meta.hasDisplayName()) {
                String material = TextUtil.formatEnum(item.getType());
                String effectName = TextUtil.titleCase(effect.getType().getName());
                name("&f" + material + " of " + effectName);
            }
        }
        return this;
    }

    /** Sets custom model data on server versions that support it. */
    public ItemBuilder customModelData(int modelData) {
        if (VersionUtil.supports(14)) {
            meta.setCustomModelData(modelData);
        }
        return this;
    }

    /** Marks the item as unbreakable. */
    public ItemBuilder unbreakable() {
        VersionUtil.setUnbreakable(meta, true);
        return this;
    }

    /** Adds an unbreaking enchantment and hides the enchantment tooltip. */
    public ItemBuilder glow() {
        enchant(XEnchantment.UNBREAKING.get(), 1);
        flags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    /** Adds an enchantment, allowing levels that exceed the normal maximum. */
    public ItemBuilder enchant(Enchantment enchantment, int level) {
        meta.addEnchant(enchantment, level, true);
        return this;
    }

    /** Adds item flags that hide or alter metadata shown to the player. */
    public ItemBuilder flags(ItemFlag... itemFlags) {
        meta.addItemFlags(itemFlags);
        return this;
    }

    /** Applies a player head texture. */
    public ItemBuilder texture(String texture) {
        this.texture = texture;

        XSkull.of(meta).profile(Profileable.detect(texture))
                .fallback(FALLBACK_PROFILE)
                .apply();
        return this;
    }

    /** Adds an attribute modifier when supported by the server version. */
    public ItemBuilder modifier(Attribute attribute, AttributeModifier modifier) {
        if (VersionUtil.supports(13)) {
            meta.addAttributeModifier(attribute, modifier);
        }
        return this;
    }

    /** Adds a text replacement applied to the item's name and lore when built. */
    public ItemBuilder placeholder(String target, String replacement) {
        placeholders.add(target, replacement);
        return this;
    }

    /** Sets the placeholder map used when building this item. */
    public ItemBuilder placeholders(PlaceholderMap placeholders) {
        this.placeholders = placeholders;
        return this;
    }

    /** Stores a string tag on the item using a namespaced key string. */
    public ItemBuilder tag(String key, String value) {
        this.item.setItemMeta(meta);
        this.item = ItemUtil.setTag(item, key, value);
        this.meta = item.getItemMeta();
        return this;
    }

    /** Stores a string tag on the item using a {@link NamespacedKey}. */
    public ItemBuilder tag(NamespacedKey key, String value) {
        this.item.setItemMeta(meta);
        this.item = ItemUtil.setTag(item, key, value);
        this.meta = item.getItemMeta();
        return this;
    }

    /** Builds and returns an item stack with placeholders resolved. */
    public ItemStack build() {
        ItemStack result = item.clone();
        result.setItemMeta(meta);

        ItemUtil.setNameAndLore(
                result,
                placeholders::parse,
                placeholders::parse
        );

        return result;
    }

    /** Builds the item and adds it to the player's inventory. */
    public void give(Player player) {
        ItemUtil.give(player, build());
    }

    /** Returns an independent copy of this builder and its item metadata. */
    @Override
    public ItemBuilder clone() {
        ItemBuilder clone = new ItemBuilder(this.item.clone());

        clone.meta = this.meta.clone();
        clone.placeholders = this.placeholders.clone();
        clone.texture = this.texture;
        clone.legacySplash = this.legacySplash;

        return clone;
    }

}
