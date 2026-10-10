package dev.pixelstudios.xutils.time;

import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Cooldown<K> {

    private final Map<K, Long> lastAcquired = new LinkedHashMap<>();
    private final long durationNanos;

    public Cooldown(Duration duration) {
        Objects.requireNonNull(duration, "duration must not be null");

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("duration must be positive");
        }

        this.durationNanos = duration.toNanos();
    }

    public static <K> Cooldown<K> ofMillis(long millis) {
        return new Cooldown<>(Duration.ofMillis(millis));
    }

    public static <K> Cooldown<K> ofSeconds(long seconds) {
        return new Cooldown<>(Duration.ofSeconds(seconds));
    }

    public static <K> Cooldown<K> ofMinutes(long minutes) {
        return new Cooldown<>(Duration.ofMinutes(minutes));
    }

    public boolean tryAcquire(K key) {
        Objects.requireNonNull(key, "key must not be null");

        long now = System.nanoTime();
        evictExpired(now);

        return lastAcquired.putIfAbsent(key, now) == null;
    }

    public Duration remaining(K key) {
        Objects.requireNonNull(key, "key must not be null");

        Long last = lastAcquired.get(key);
        if (last == null) {
            return Duration.ZERO;
        }

        long left = durationNanos - (System.nanoTime() - last);
        return left > 0 ? Duration.ofNanos(left) : Duration.ZERO;
    }

    public void reset(K key) {
        Objects.requireNonNull(key, "key must not be null");
        lastAcquired.remove(key);
    }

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