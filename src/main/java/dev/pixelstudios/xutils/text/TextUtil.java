package dev.pixelstudios.xutils.text;

import dev.pixelstudios.xutils.NumberUtil;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import lombok.experimental.UtilityClass;
import me.clip.placeholderapi.PlaceholderAPI;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Text helpers for colors, placeholders, casing, and display formatting. */
@UtilityClass
public class TextUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile("#([A-Fa-f0-9]{6})");

    /** Translates legacy color codes and supported hexadecimal color codes. */
    public static String color(String text) {
        if (VersionUtil.supports(16)) {
            Matcher matcher = HEX_PATTERN.matcher(text);
            while (matcher.find()) {
                String color = matcher.group();
                text = text.replace(color, ChatColor.of(color).toString());
                matcher = HEX_PATTERN.matcher(text);
            }
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /** Translates color codes in each string. */
    public static List<String> color(List<String> text) {
        return text.stream().map(TextUtil::color).collect(Collectors.toList());
    }

    /** Resolves PlaceholderAPI tokens when the plugin is enabled. */
    public static String parsePlaceholders(OfflinePlayer player, String text) {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return PlaceholderAPI.setPlaceholders(player, text);
        }
        return text;
    }

    /** Uppercases the first character and lowercases the rest of a string. */
    public static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Converts words separated by whitespace, underscores, or hyphens to title case. */
    public static String titleCase(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder builder = new StringBuilder(text.length());
        boolean capitalize = true;

        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c) || c == '_' || c == '-') {
                if (!capitalize) {
                    builder.append(' ');
                }
                capitalize = true;
            } else {
                builder.append(capitalize ? Character.toUpperCase(c) : Character.toLowerCase(c));
                capitalize = false;
            }
        }

        return builder.toString().stripTrailing();
    }

    /** Formats an enum constant as title-case text. */
    public static String formatEnum(Enum<?> value) {
        if (value == null) {
            return "";
        }
        return titleCase(value.name());
    }

    /** Removes color codes from text after translating supported codes. */
    public static String stripColor(String text) {
        return ChatColor.stripColor(color(text));
    }

    /** Adds leading spaces to center a message using Minecraft's default font widths. */
    public static String getCenteredMessage(String message) {
        if (message == null || message.isEmpty()) return "";

        message = TextUtil.color(message.replace("<center>", "").replace("</center>", ""));

        int messageSize = 0;
        boolean previousCode = false;
        boolean isBold = false;

        for (char c : message.toCharArray()) {
            if (c == '§') {
                previousCode = true;
            } else if (previousCode) {
                previousCode = false;
                isBold = c == 'l' || c == 'L';
            } else {
                FontInfo fontInfo = FontInfo.getFontInfo(c);
                messageSize += isBold ? fontInfo.getBoldLength() : fontInfo.getLength();
                messageSize++;
            }
        }

        int halvedMessageSize = messageSize / 2;
        int toCompensate = 154 - halvedMessageSize;
        int spaceLength = FontInfo.SPACE.getLength() + 1;

        StringBuilder builder = new StringBuilder();
        int compensated = 0;

        while (compensated < toCompensate) {
            builder.append(" ");
            compensated += spaceLength;
        }

        return builder + message;
    }

    /** Creates a colorized progress bar with progress clamped from 0 to 1. */
    public static String getProgressBar(double progress, String filled, String empty, int length) {
        if (length <= 0) {
            return "";
        }

        progress = NumberUtil.clamp(progress, 0.0, 1.0);
        int filledLength = (int) (progress * length);

        String bar = filled.repeat(filledLength) + empty.repeat(length - filledLength);

        return color(bar);
    }

}
