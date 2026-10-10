package dev.pixelstudios.xutils.config.serializer;

import com.cryptomorin.xseries.XEnchantment;
import org.bukkit.enchantments.Enchantment;

/** Serializes enchantments and their levels. */
public class EnchantmentSerializer implements Serializer<EnchantmentSerializer.EnchantmentWrapper> {

    /**
     * {@inheritDoc}
     *
     * @throws NumberFormatException if the serialized level is not an integer
     */
    @Override
    public EnchantmentWrapper deserialize(String serialized) {
        String[] split = serialized.split(":");

        if (split.length < 1) {
            throw new IllegalArgumentException("Invalid enchantment format: " + serialized);
        }

        Enchantment enchantment = XEnchantment.of(split[0]).orElse(XEnchantment.UNBREAKING).get();

        return new EnchantmentWrapper(
                enchantment,
                split.length == 1 ? 1 : Integer.parseInt(split[1])
        );
    }

    /** Holds an enchantment and its level to serialize together. */
    public record EnchantmentWrapper(Enchantment enchantment, int level) {}

}
