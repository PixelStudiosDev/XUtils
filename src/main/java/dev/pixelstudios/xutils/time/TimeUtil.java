package dev.pixelstudios.xutils.time;

import dev.pixelstudios.xutils.text.TextUtil;
import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.StringJoiner;

@UtilityClass
public class TimeUtil {

    public static String formatTime(long totalSeconds) {
        if (totalSeconds <= 0) {
            return "00:00";
        }

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
        }

        return String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
    }

    public static String formatTime(
            long totalSeconds,
            String daysFormat, String hoursFormat,
            String minutesFormat, String secondsFormat
    ) {
        totalSeconds = Math.max(0, totalSeconds);

        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        StringJoiner joiner = new StringJoiner(" ");

        if (days > 0) {
            joiner.add(daysFormat.replace("{days}", String.valueOf(days)));
        }
        if (hours > 0) {
            joiner.add(hoursFormat.replace("{hours}", String.valueOf(hours)));
        }
        if (minutes > 0) {
            joiner.add(minutesFormat.replace("{minutes}", String.valueOf(minutes)));
        }
        if (seconds > 0 || joiner.length() == 0) {
            joiner.add(secondsFormat.replace("{seconds}", String.valueOf(seconds)));
        }

        return TextUtil.color(joiner.toString());
    }

    public static String formatDate(String format) {
        return formatDate(format, Instant.now());
    }

    public static String formatDate(String format, Instant instant) {
        return formatDate(format, instant, Locale.getDefault());
    }

    public static String formatDate(String format, Instant instant, Locale locale) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format, locale);
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).format(formatter);
    }

}
