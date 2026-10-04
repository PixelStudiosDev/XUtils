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

@SuppressWarnings("deprecation")
public final class ItemBuilder implements Cloneable {

    private static final Profileable FALLBACK_PROFILE = Profileable.username("MHF_Steve");

    private ItemStack item;
    private ItemMeta meta;

    private PlaceholderMap placeholders = new PlaceholderMap();

    @Getter
    private String texture;
    private boolean legacySplash;

    public ItemBuilder(ItemStack item) {
        this.item = item;
        this.meta = item.getItemMeta();
    }

    public ItemBuilder(Material material) {
        this(new ItemStack(material));
    }

    public static ItemBuilder of(String item) {
        return ItemProvider.parse(item);
    }

    public static ItemBuilder fromConfig(ConfigurationSection section) {
        return ItemProvider.fromConfig(section, null);
    }

    public static ItemBuilder fromConfig(ConfigurationSection section, ItemBuilder fallbackItem) {
        return ItemProvider.fromConfig(section, fallbackItem);
    }

    public ItemBuilder legacySplash() {
        this.legacySplash = true;
        return this;
    }

    public ItemBuilder name(String name) {
        meta.setDisplayName(TextUtil.color(name));
        return this;
    }

    public ItemBuilder lore(List<String> lore) {
        meta.setLore(TextUtil.color(lore));
        return this;
    }

    public ItemBuilder lore(String... lore) {
        lore(Arrays.asList(lore));
        return this;
    }

    public ItemBuilder addLore(List<String> lines) {
        List<String> lore = meta.getLore();
        lore.addAll(TextUtil.color(lines));
        meta.setLore(lore);
        return this;
    }

    public ItemBuilder addLore(String... lines) {
        addLore(Arrays.asList(lines));
        return this;
    }

    public ItemBuilder amount(int amount) {
        item.setAmount(amount);
        return this;
    }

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

    public ItemBuilder fireworkEffect(FireworkEffect effect) {
        if (meta instanceof FireworkMeta fireworkMeta) {
            fireworkMeta.addEffect(effect);
        }
        return this;
    }

    public ItemBuilder trim(ArmorTrim trim) {
        if (meta instanceof ArmorMeta armorMeta && VersionUtil.supports(20)) {
            armorMeta.setTrim(trim);
        }
        return this;
    }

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

    public ItemBuilder customModelData(int modelData) {
        if (VersionUtil.supports(14)) {
            meta.setCustomModelData(modelData);
        }
        return this;
    }

    public ItemBuilder unbreakable() {
        VersionUtil.setUnbreakable(meta, true);
        return this;
    }

    public ItemBuilder glow() {
        enchant(XEnchantment.UNBREAKING.get(), 1);
        flags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    public ItemBuilder enchant(Enchantment enchantment, int level) {
        meta.addEnchant(enchantment, level, true);
        return this;
    }

    public ItemBuilder flags(ItemFlag... itemFlags) {
        meta.addItemFlags(itemFlags);
        return this;
    }

    public ItemBuilder texture(String texture) {
        this.texture = texture;

        XSkull.of(meta).profile(Profileable.detect(texture))
                .fallback(FALLBACK_PROFILE)
                .apply();
        return this;
    }

    public ItemBuilder modifier(Attribute attribute, AttributeModifier modifier) {
        if (VersionUtil.supports(13)) {
            meta.addAttributeModifier(attribute, modifier);
        }
        return this;
    }

    public ItemBuilder placeholder(String target, String replacement) {
        placeholders.add(target, replacement);
        return this;
    }

    public ItemBuilder placeholders(PlaceholderMap placeholders) {
        this.placeholders = placeholders;
        return this;
    }

    public ItemBuilder tag(String key, String value) {
        this.item.setItemMeta(meta);
        this.item = ItemUtil.setTag(item, key, value);
        this.meta = item.getItemMeta();
        return this;
    }

    public ItemBuilder tag(NamespacedKey key, String value) {
        this.item.setItemMeta(meta);
        this.item = ItemUtil.setTag(item, key, value);
        this.meta = item.getItemMeta();
        return this;
    }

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

    public void give(Player player) {
        ItemUtil.give(player, build());
    }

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
