package dev.pixelstudios.xutils.config.serializer;

import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.XUtils;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;

import java.util.UUID;

/** Serializes attribute modifiers and their wrapper representation. */
public class AttributeModifierSerializer implements Serializer<AttributeModifierSerializer.AttributeModifierWrapper> {

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the serialized value does not contain an attribute and numeric amount separated by {@code :}
     * @throws NumberFormatException if the amount is not a valid number
     */
    @Override
    public AttributeModifierWrapper deserialize(String serialized) {
        String[] split = serialized.split(":");

        if (split.length < 2) {
            throw new IllegalArgumentException("Invalid attribute modifier format: " + serialized);
        }

        Attribute attribute = Registry.ATTRIBUTE.match(split[0].toUpperCase());
        AttributeModifier modifier;
        if (VersionUtil.supports(21)) {
            NamespacedKey key = new NamespacedKey(XUtils.getPlugin(), "custom_modifier");
            modifier = new AttributeModifier(key,
                    Double.parseDouble(split[1]),
                    AttributeModifier.Operation.ADD_NUMBER,
                    split.length == 3 ? EquipmentSlotGroup.getByName(split[2].toUpperCase()) : null
            );
        } else {
            modifier = new AttributeModifier(
                    UUID.randomUUID(),
                    "custom_modifier",
                    Double.parseDouble(split[1]),
                    AttributeModifier.Operation.ADD_NUMBER,
                    split.length == 3 ? EquipmentSlot.valueOf(split[2].toUpperCase()) : null
            );
        }

        return new AttributeModifierWrapper(attribute, modifier);
    }

    /** Holds an attribute and the modifier to serialize together. */
    public record AttributeModifierWrapper(Attribute attribute, AttributeModifier modifier) {}

}
