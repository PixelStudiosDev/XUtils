package dev.pixelstudios.xutils.config.serializer;

import dev.pixelstudios.xutils.reflection.ReflectionUtil;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.config.Configuration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Registers serializers and converts supported values to and from configuration data. */
@SuppressWarnings("unchecked")
public final class ConfigSerializer {

    private static final Map<Class<?>, Serializer<?>> SERIALIZERS = new HashMap<>();

    static {
        register(Location.class, new LocationSerializer());
        register(Color.class, new ColorSerializer());
        register(PotionEffect.class, new PotionEffectSerializer());
        register(EnchantmentSerializer.EnchantmentWrapper.class, new EnchantmentSerializer());

        register("org.bukkit.inventory.meta.trim.ArmorTrim", ArmorTrimSerializer::new, 20);
        register("dev.pixelstudios.xutils.config.serializer.AttributeModifierSerializer.AttributeModifierWrapper", AttributeModifierSerializer::new, 9);
    }

    /** Registers a serializer for a Java type. */
    public static <T> void register(Class<T> clazz, Serializer<T> serializer) {
        SERIALIZERS.put(clazz, serializer);
    }

    /** Registers a serializer by class name when the server meets the required version. */
    public static <T> void register(String className, Supplier<Serializer<T>> serializer, int requiredVersion) {
        if (VersionUtil.supports(requiredVersion)) {
            register((Class<T>) ReflectionUtil.getClass(className), serializer.get());
        }
    }

    /**
     * Serializes an object to a string using its registered serializer.
     *
     * @throws NullPointerException if {@code object} is null
     * @throws IllegalArgumentException if no serializer is registered for the object's class
     */
    public static <T> String serialize(T object) {
        return ((Serializer<T>) getSerializer(object.getClass())).serialize(object);
    }

    /**
     * Serializes an object into a configuration at the specified path.
     *
     * @throws NullPointerException if {@code object} is null
     * @throws IllegalArgumentException if no serializer is registered for the object's class
     */
    public static <T> void serialize(T object, Configuration config, String path) {
        ((Serializer<T>) getSerializer(object.getClass())).serialize(object, config, path);
    }

    /**
     * Deserializes a string to the requested type.
     *
     * @throws NullPointerException if {@code objectClass} is null
     * @throws IllegalArgumentException if no serializer is registered for {@code objectClass}
     */
    public static <T> T deserialize(String str, Class<T> objectClass) {
        return getSerializer(objectClass).deserialize(str);
    }

    /**
     * Deserializes a value from a configuration path to the requested type.
     *
     * @throws NullPointerException if {@code objectClass} is null
     * @throws IllegalArgumentException if no serializer is registered for {@code objectClass}
     */
    public static <T> T deserialize(Class<T> objectClass, Configuration config, String path) {
        return getSerializer(objectClass).deserialize(config, path);
    }

    private static <T> Serializer<T> getSerializer(Class<T> objectClass) {
        Serializer<T> serializer = (Serializer<T>) SERIALIZERS.get(objectClass);

        if (serializer == null) {
            throw new IllegalArgumentException("No serializer found for " + objectClass);
        }

        return serializer;
    }

}
