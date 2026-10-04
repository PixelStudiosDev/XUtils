package dev.pixelstudios.xutils.time;

import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Cooldown<K> {

    private final Map<K, Long> lastAcquired = new LinkedHashMap<>();
    private final long durationNanos;

    public Cooldown(Duration duration) {
        if (duration == null) {
            throw new IllegalArgumentException("Duration cannot be null");
        }
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Duration must be positive");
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
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        long now = System.nanoTime();
        Iterator<Map.Entry<K, Long>> iterator = lastAcquired.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<K, Long> entry = iterator.next();

            if (now - entry.getValue() < durationNanos) {
                break;
            }

            iterator.remove();
        }

        if (lastAcquired.containsKey(key)) {
            return false;
        }

        lastAcquired.put(key, now);
        return true;
    }

    public void reset(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        lastAcquired.remove(key);
    }

    public void clear() {
        lastAcquired.clear();
    }

}