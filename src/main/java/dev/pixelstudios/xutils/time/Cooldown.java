package dev.pixelstudios.xutils.time;

import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Tracks independent cooldowns for keys using a fixed duration. This class is not thread-safe.
 *
 * @param <K> type used to identify independent cooldowns
 */
public final class Cooldown<K> {

    private final Map<K, Long> lastAcquired = new LinkedHashMap<>();
    private final long durationNanos;

    /**
     * Creates a cooldown whose duration must be positive.
     *
     * @throws NullPointerException if {@code duration} is null
     * @throws IllegalArgumentException if {@code duration} is zero or negative
     * @throws ArithmeticException if {@code duration} cannot be represented in nanoseconds
     */
    public Cooldown(Duration duration) {
        Objects.requireNonNull(duration, "duration must not be null");

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("duration must be positive");
        }

        this.durationNanos = duration.toNanos();
    }

    /** Creates a cooldown with a duration in milliseconds. */
    public static <K> Cooldown<K> ofMillis(long millis) {
        return new Cooldown<>(Duration.ofMillis(millis));
    }

    /** Creates a cooldown with a duration in seconds. */
    public static <K> Cooldown<K> ofSeconds(long seconds) {
        return new Cooldown<>(Duration.ofSeconds(seconds));
    }

    /** Creates a cooldown with a duration in minutes. */
    public static <K> Cooldown<K> ofMinutes(long minutes) {
        return new Cooldown<>(Duration.ofMinutes(minutes));
    }

    /**
     * Acquires the key if it is not on cooldown, returning whether acquisition succeeded.
     *
     * @throws NullPointerException if {@code key} is null
     */
    public boolean tryAcquire(K key) {
        Objects.requireNonNull(key, "key must not be null");

        long now = System.nanoTime();
        evictExpired(now);

        return lastAcquired.putIfAbsent(key, now) == null;
    }

    /**
     * Returns the remaining cooldown for a key, or zero if it can be acquired.
     *
     * @throws NullPointerException if {@code key} is null
     */
    public Duration remaining(K key) {
        Objects.requireNonNull(key, "key must not be null");

        Long last = lastAcquired.get(key);
        if (last == null) {
            return Duration.ZERO;
        }

        long left = durationNanos - (System.nanoTime() - last);
        return left > 0 ? Duration.ofNanos(left) : Duration.ZERO;
    }

    /**
     * Clears the cooldown for one key.
     *
     * @throws NullPointerException if {@code key} is null
     */
    public void reset(K key) {
        Objects.requireNonNull(key, "key must not be null");
        lastAcquired.remove(key);
    }

    /** Clears all tracked cooldowns. */
    public void clear() {
        lastAcquired.clear();
    }

    private void evictExpired(long now) {
        Iterator<Long> it = lastAcquired.values().iterator();
        while (it.hasNext() && (now - it.next() >= durationNanos)) {
            it.remove();
        }
    }

}
