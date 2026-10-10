package dev.pixelstudios.xutils;

import lombok.experimental.UtilityClass;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;

/** Common numeric parsing, formatting, clamping, and probability helpers. */
@UtilityClass
public class NumberUtil {

    private static final TreeMap<Integer, String> ROMAN_NUMERALS = new TreeMap<>();
    private static final DecimalFormat NUMBER_FORMAT;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        NUMBER_FORMAT = new DecimalFormat("#,##0.##", symbols);

        ROMAN_NUMERALS.put(1000, "M");
        ROMAN_NUMERALS.put(900, "CM");
        ROMAN_NUMERALS.put(500, "D");
        ROMAN_NUMERALS.put(400, "CD");
        ROMAN_NUMERALS.put(100, "C");
        ROMAN_NUMERALS.put(90, "XC");
        ROMAN_NUMERALS.put(50, "L");
        ROMAN_NUMERALS.put(40, "XL");
        ROMAN_NUMERALS.put(10, "X");
        ROMAN_NUMERALS.put(9, "IX");
        ROMAN_NUMERALS.put(5, "V");
        ROMAN_NUMERALS.put(4, "IV");
        ROMAN_NUMERALS.put(1, "I");
    }

    /**
     * Converts an integer from 1 through 3999 to a Roman numeral.
     *
     * @throws IllegalArgumentException if {@code number} is outside 1 through 3999
     */
    public static String toRoman(int number) {
        if (number <= 0 || number > 3999) {
            throw new IllegalArgumentException("Roman numerals must be between 1 and 3999, got: " + number);
        }

        StringBuilder builder = new StringBuilder();
        while (number > 0) {
            int l = ROMAN_NUMERALS.floorKey(number);
            builder.append(ROMAN_NUMERALS.get(l));
            number -= l;
        }

        return builder.toString();
    }

    /** Parses an integer, returning an empty result when the input is invalid. */
    public static OptionalInt parseInt(String input) {
        if (input == null || input.isEmpty()) {
            return OptionalInt.empty();
        }

        try {
            return OptionalInt.of(Integer.parseInt(input.trim()));
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    /** Returns whether the input can be parsed as an integer. */
    public static boolean isInteger(String input) {
        return parseInt(input).isPresent();
    }

    /** Tests a percentage chance in the inclusive range from 0 to 100. */
    public static boolean testChance(double chancePercent) {
        if (chancePercent <= 0.0) return false;
        if (chancePercent >= 100.0) return true;

        return ThreadLocalRandom.current().nextDouble(100.0) < chancePercent;
    }

    /** Formats an integer with comma grouping separators. */
    public static String format(long number) {
        return NUMBER_FORMAT.format(number);
    }

    /** Formats a decimal with comma grouping and up to two fractional digits. */
    public static String format(double number) {
        return NUMBER_FORMAT.format(number);
    }

    /** Returns {@code value / max} clamped to the range from 0 to 1. */
    public static double getFraction(double value, double max) {
        if (max <= 0.0) {
            return 0.0;
        }
        return clamp(value / max, 0.0, 1.0);
    }

    /** Returns {@code value} as a percentage of {@code max}, clamped to 0–100. */
    public static double getPercentage(double value, double max) {
        return getFraction(value, max) * 100.0;
    }

    /** Restricts an integer to the inclusive range from {@code min} to {@code max}. */
    public static int clamp(int value, int min, int max) {
        return Math.min(max, Math.max(min, value));
    }

    /** Restricts a long value to the inclusive range from {@code min} to {@code max}. */
    public static long clamp(long value, long min, long max) {
        return Math.min(max, Math.max(min, value));
    }

    /** Restricts a decimal value to the inclusive range from {@code min} to {@code max}. */
    public static double clamp(double value, double min, double max) {
        return Math.min(max, Math.max(min, value));
    }

}
