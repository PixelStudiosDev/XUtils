package dev.pixelstudios.xutils.config.serializer;

import dev.pixelstudios.xutils.config.Configuration;

/**
 * Converts values of a type to and from configuration representations.
 *
 * @param <T> value type handled by the serializer
 */
public interface Serializer<T> {

    /**
     * Serializes a value to a string.
     *
     * @throws UnsupportedOperationException if this serializer does not implement string serialization
     */
    default String serialize(T object) {
        throw new UnsupportedOperationException("Serialization method not implemented for this object type!");
    }

    /** Serializes a value into a configuration at the given path. */
    default void serialize(T object, Configuration config, String path) {
        String serialized = serialize(object);
        config.set(path, serialized);
    }

    /**
     * Deserializes a value from a string.
     *
     * @throws UnsupportedOperationException if this serializer does not implement string deserialization
     */
    default T deserialize(String serialized) {
        throw new UnsupportedOperationException("Deserialization method not implemented for this object type!");
    }

    /** Deserializes a value from a configuration at the given path. */
    default T deserialize(Configuration config, String path) {
        String serialized = config.getString(path);
        return serialized != null ? deserialize(serialized) : null;
    }

}

