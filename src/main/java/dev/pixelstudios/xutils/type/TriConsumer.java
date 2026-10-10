package dev.pixelstudios.xutils.type;

import java.util.Objects;

/** Consumer that accepts three arguments. */
@FunctionalInterface
public interface TriConsumer<T, U, V> {

    /** Performs the operation on three values. */
    void accept(T t, U u, V v);

    /**
     * Returns a composed consumer that runs this consumer followed by another.
     *
     * @throws NullPointerException if {@code after} is null
     */
    default TriConsumer<T, U, V> andThen(TriConsumer<? super T, ? super U, ? super V> after) {
        Objects.requireNonNull(after);

        return (l, r, v) -> {
            accept(l, r, v);
            after.accept(l, r, v);
        };
    }

}
