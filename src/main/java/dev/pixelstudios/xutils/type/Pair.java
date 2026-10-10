package dev.pixelstudios.xutils.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Mutable pair of values with potentially different types.
 *
 * @param <T> type of the first value
 * @param <U> type of the second value
 */
@Getter
@Setter
@AllArgsConstructor
public class Pair<T, U> {

    private T first;
    private U second;

    /** Creates a pair containing the supplied values. */
    public static <T, U> Pair<T, U> of(T first, U second) {
        return new Pair<>(first, second);
    }

}
