package dev.pixelstudios.xutils.text;

import dev.pixelstudios.xutils.NumberUtil;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.XUtils;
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

@UtilityClass
public class TextUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile("#([A-Fa-f0-9]{6})");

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

    public static List<String> color(List<String> text) {
        return text.stream().map(TextUtil::color).collect(Collectors.toList());
    }

    public static String parsePlaceholders(OfflinePlayer player, String text) {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return PlaceholderAPI.setPlaceholders(player, text);
        }
        return text;
    }

    public static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1).toLowerCase(Locale.ROOT);
    }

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

    public static String formatEnum(Enum<?> value) {
        if (value == null) {
            return "";
        }
        return titleCase(value.name());
    }

    public static void info(String message) {
        XUtils.getPlugin().getLogger().info(message);
    }

    public static void warn(String message) {
        XUtils.getPlugin().getLogger().warning(message);
    }

    public static void error(String message) {
        XUtils.getPlugin().getLogger().severe(message);
    }

    public static String stripColor(String text) {
        return ChatColor.stripColor(color(text));
    }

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
