package dev.pixelstudios.xutils.type;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Map implementation that associates each key with a list of values. This class is not thread-safe.
 *
 * @param <K> key type
 * @param <V> value type
 */
public class MultiMap<K, V> implements Map<K, List<V>>, Iterable<Pair<K, V>> {

    private final Map<K, List<V>> map = new HashMap<>();

    /** Appends one value to the list associated with a key. */
    public void add(K key, V value) {
        computeIfAbsent(key, k -> new ArrayList<>()).add(value);
    }

    /** Appends all values to the list associated with a key. */
    public void addAll(K key, Collection<V> values) {
        computeIfAbsent(key, k -> new ArrayList<>()).addAll(values);
    }

    /** Returns values for a key, or an immutable empty list when absent. */
    public List<V> getOrEmpty(K key) {
        return map.getOrDefault(key, Collections.emptyList());
    }

    /** Runs an action for every value associated with a key. */
    public void forEach(K key, Consumer<V> action) {
        for (V value : getOrEmpty(key)) {
            action.accept(value);
        }
    }

    /** Appends all key-value entries from another multimap. */
    public void putAll(MultiMap<K, V> other) {
        for (Entry<K, List<V>> entry : other.entrySet()) {
            addAll(entry.getKey(), entry.getValue());
        }
    }

    /** Creates a shallow copy of this multimap and its value lists. */
    public MultiMap<K, V> copy() {
        MultiMap<K, V> copy = new MultiMap<>();

        for (Entry<K, List<V>> entry : map.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }

        return copy;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

    @Override
    public List<V> get(Object key) {
        return map.get(key);
    }

    @Override
    public List<V> put(K key, List<V> value) {
        return map.put(key, value);
    }

    @Override
    public List<V> remove(Object key) {
        return map.remove(key);
    }

    @Override
    public void putAll(Map<? extends K, ? extends List<V>> map) {
        this.map.putAll(map);
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<K> keySet() {
        return map.keySet();
    }

    @Override
    public Collection<List<V>> values() {
        return map.values();
    }

    @Override
    public Set<Entry<K, List<V>>> entrySet() {
        return map.entrySet();
    }

    /** Iterates through the key-value pairs represented by this multimap. */
    @Override
    public Iterator<Pair<K, V>> iterator() {
        return map.entrySet().stream()
                .flatMap(entry -> {
                    K key = entry.getKey();

                    return entry.getValue().stream()
                            .map(value -> new Pair<>(key, value));
                })
                .iterator();
    }

}
