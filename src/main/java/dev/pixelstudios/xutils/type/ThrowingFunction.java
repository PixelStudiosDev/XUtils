package dev.pixelstudios.xutils.type;

@FunctionalInterface
/** Function whose operation may throw a checked exception. */
public interface ThrowingFunction<T, R> {

    /** Applies the function to a value. */
    R apply(T t) throws Exception;

}
