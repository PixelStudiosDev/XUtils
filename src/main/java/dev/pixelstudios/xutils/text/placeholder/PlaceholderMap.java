package dev.pixelstudios.xutils.text.placeholder;

import dev.pixelstudios.xutils.text.TextUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Stores single-line and multi-line replacements for brace-delimited placeholders. This class is not thread-safe. */
public class PlaceholderMap implements Cloneable {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{(.*?)}");

    private final Map<String, Supplier<String>> placeholders = new HashMap<>();
    private final Map<String, Supplier<List<String>>> multiLinePlaceholders = new HashMap<>();

    /** Registers a lazily evaluated string placeholder. */
    public PlaceholderMap add(String key, Supplier<String> value) {
        placeholders.put(key, value);
        return this;
    }

    /** Registers a lazy string placeholder with a fallback for null values. */
    public PlaceholderMap add(String key, Supplier<String> value, String defaultValue) {
        placeholders.put(key, () -> {
            String val = value.get();
            return val != null ? val : defaultValue;
        });
        return this;
    }

    /** Registers a constant string placeholder. */
    public PlaceholderMap add(String key, String value) {
        placeholders.put(key, () -> value);
        return this;
    }

    /** Registers a constant string placeholder with a fallback for a null value. */
    public PlaceholderMap add(String key, String value, String defaultValue) {
        placeholders.put(key, () -> value != null ? value : defaultValue);
        return this;
    }

    /** Registers a lazily evaluated numeric placeholder. */
    public PlaceholderMap addNumber(String key, Supplier<Number> value) {
        placeholders.put(key, () -> String.valueOf(value.get()));
        return this;
    }

    /** Registers a constant numeric placeholder. */
    public PlaceholderMap addNumber(String key, Number value) {
        placeholders.put(key, () -> String.valueOf(value));
        return this;
    }

    /** Registers a lazily evaluated placeholder that expands to multiple lines. */
    public PlaceholderMap addMultiple(String key, Supplier<List<String>> value) {
        multiLinePlaceholders.put(key, value);
        return this;
    }

    /** Registers a placeholder that expands to multiple lines. */
    public PlaceholderMap addMultiple(String key, List<String> value) {
        multiLinePlaceholders.put(key, () -> value);
        return this;
    }

    /** Removes all registered placeholders. */
    public PlaceholderMap clear() {
        placeholders.clear();
        multiLinePlaceholders.clear();
        return this;
    }

    /**
     * Replaces placeholders in a string and translates legacy color codes.
     *
     * @return {@code null} if {@code text} is null
     */
    public String parse(String text) {
        if (text == null) {
            return null;
        }

        if (placeholders.isEmpty()) {
            return text;
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        StringBuffer builder = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1);
            String replacement = placeholders.containsKey(key) ? placeholders.get(key).get() : matcher.group();
            matcher.appendReplacement(builder, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(builder);
        return TextUtil.color(builder.toString());
    }

    /**
     * Replaces placeholders in each line, expanding multi-line replacements.
     *
     * @return {@code null} if {@code text} is null
     */
    public List<String> parse(List<String> text) {
        if (text == null) {
            return null;
        }

        if (placeholders.isEmpty() && multiLinePlaceholders.isEmpty()) {
            return text;
        }

        List<String> parsed = new ArrayList<>();

        for (String line : text) {
            Matcher matcher = PLACEHOLDER_PATTERN.matcher(line);

            if (matcher.find()) {
                String key = matcher.group(1);

                if (multiLinePlaceholders.containsKey(key)) {
                    parsed.addAll(multiLinePlaceholders.get(key).get());
                    continue;
                }
            }

            parsed.add(parse(line));
        }

        return TextUtil.color(parsed);
    }

    /** Adds all replacements from another map, overwriting duplicate keys. */
    public PlaceholderMap merge(PlaceholderMap map) {
        placeholders.putAll(map.placeholders);
        multiLinePlaceholders.putAll(map.multiLinePlaceholders);

        return this;
    }

    /** Copies the registered placeholder suppliers into a new map. */
    @Override
    public PlaceholderMap clone() {
        PlaceholderMap map = new PlaceholderMap();

        map.placeholders.putAll(this.placeholders);
        map.multiLinePlaceholders.putAll(this.multiLinePlaceholders);

        return map;
    }

}
