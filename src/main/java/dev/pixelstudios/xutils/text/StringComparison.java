package dev.pixelstudios.xutils.text;

import dev.pixelstudios.xutils.Log;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.regex.PatternSyntaxException;

/** String comparison operators for text, wildcard patterns, and integer values. */
@UtilityClass
public final class StringComparison {

    /** Compares strings using the operator named by its enum constant. */
    public static boolean test(String actual, String expected, String operator) {
        if (operator == null) {
            Log.error("Missing comparison operator");
            return false;
        }

        Operator parsed;
        try {
            parsed = Operator.valueOf(operator.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            Log.warn("Invalid comparison operator: {}", operator);
            return false;
        }

        return test(actual, expected, parsed);
    }

    /** Compares two strings with the specified operator; invalid inputs return false. */
    public static boolean test(String actual, String expected, Operator operator) {
        if (operator == null) {
            Log.error("Missing comparison operator");
            return false;
        }
        if (actual == null || expected == null) {
            return false;
        }

        try {
            return operator.test(actual, expected);
        } catch (NumberFormatException e) {
            Log.warn("Numeric comparison requires valid integers: {}", e.getMessage());
            return false;
        } catch (PatternSyntaxException e) {
            Log.warn("Invalid comparison regex: {}", e.getMessage());
            return false;
        }
    }

    /** Returns whether the actual value matches any of the supplied patterns. */
    public static boolean matchesAny(String actual, Collection<String> patterns, Operator operator) {
        if (actual == null || patterns == null) {
            return false;
        }

        for (String pattern : patterns) {
            if (test(actual, pattern, operator)) {
                return true;
            }
        }

        return false;
    }

    @RequiredArgsConstructor
    /** Operators supported by {@link StringComparison}. */
    public enum Operator {
        EQUALS(String::equals),
        EQUALS_IGNORE_CASE(String::equalsIgnoreCase),
        NOT_EQUALS((a, b) -> !a.equals(b)),
        NOT_EQUALS_IGNORE_CASE((a, b) -> !a.equalsIgnoreCase(b)),
        CONTAINS(String::contains),
        STARTS_WITH(String::startsWith),
        ENDS_WITH(String::endsWith),
        REGEX(String::matches),
        MATCHES(Operator::matchesPattern),
        LESS_THAN((a, b) -> compareInt(a, b) < 0),
        LESS_OR_EQUAL_THAN((a, b) -> compareInt(a, b) <= 0),
        GREATER_THAN((a, b) -> compareInt(a, b) > 0),
        GREATER_OR_EQUAL_THAN((a, b) -> compareInt(a, b) >= 0);

        private final BiPredicate<String, String> predicate;

        /** Tests this operator against an actual and expected string. */
        public boolean test(String actual, String expected) {
            return predicate.test(actual, expected);
        }

        private static boolean matchesPattern(String actual, String pattern) {
            actual = actual.toLowerCase(Locale.ROOT);
            pattern = pattern.toLowerCase(Locale.ROOT);

            if (pattern.equals("*")) return true;
            if (pattern.startsWith("*") && pattern.endsWith("*")) {
                return actual.contains(pattern.substring(1, pattern.length() - 1));
            }
            if (pattern.startsWith("*")) return actual.endsWith(pattern.substring(1));
            if (pattern.endsWith("*")) return actual.startsWith(pattern.substring(0, pattern.length() - 1));

            return actual.equals(pattern);
        }

        private static int compareInt(String a, String b) {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        }

    }

}
