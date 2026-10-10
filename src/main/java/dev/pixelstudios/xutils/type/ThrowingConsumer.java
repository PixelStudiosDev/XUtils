package dev.pixelstudios.xutils.type;

@FunctionalInterface
/** Consumer whose operation may throw a checked exception. */
public interface ThrowingConsumer<T> {

    /** Performs the operation on a value. */
    void accept(T t) throws Exception;

}
