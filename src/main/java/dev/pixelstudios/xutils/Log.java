package dev.pixelstudios.xutils;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.logging.Level;

/** Logging helpers that write through the plugin logger. */
@UtilityClass
public class Log {

    @Getter @Setter
    private static volatile boolean debugEnabled;

    /** Writes a debug message when debug logging is enabled. */
    public static void debug(String message, Object... args) {
        if (debugEnabled) {
            log(Level.INFO, "[DEBUG] " + message, args);
        }
    }

    /** Lazily creates and writes a debug message when debug logging is enabled. */
    public static void debug(Supplier<String> messageSupplier) {
        if (debugEnabled) {
            XUtils.getPlugin().getLogger().info("[DEBUG] " + messageSupplier.get());
        }
    }

    /** Writes an informational message. */
    public static void info(String message, Object... args) {
        log(Level.INFO, message, args);
    }

    /** Writes a warning message. */
    public static void warn(String message, Object... args) {
        log(Level.WARNING, message, args);
    }

    /** Writes an error message; a trailing {@link Throwable} is logged as its cause. */
    public static void error(String message, Object... args) {
        log(Level.SEVERE, message, args);
    }

    private static void log(Level level, String message, Object... args) {
        Throwable error = null;

        if (args != null && args.length > 0 && args[args.length - 1] instanceof Throwable throwable) {
            error = throwable;
            args = Arrays.copyOf(args, args.length - 1);
        }

        XUtils.getPlugin().getLogger().log(level, format(message, args), error);
    }

    private static String format(String message, Object... args) {
        if (message == null || args == null || args.length == 0) {
            return message;
        }

        StringBuilder builder = new StringBuilder(message.length() + 32);
        int argIndex = 0;
        int cur = 0;
        int next;

        while (argIndex < args.length && (next = message.indexOf("{}", cur)) != -1) {
            builder.append(message, cur, next);
            builder.append(args[argIndex++]);
            cur = next + 2;
        }

        builder.append(message, cur, message.length());
        return builder.toString();
    }

}
