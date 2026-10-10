package dev.pixelstudios.xutils.text.placeholder.papi;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.Function;

/** Describes a parsed argument for a custom PlaceholderAPI placeholder. */
@Getter
@AllArgsConstructor
public class Argument {

    private final String id;
    private final Function<String, Object> function;
    private final boolean required;
    private final Object defaultValue;

    /**
     * Creates a required string argument.
     *
     * @param id argument name
     * @return the argument definition
     */
    public static Argument required(String id) {
        return new Argument(id, string -> string, true, null);
    }

    /**
     * Creates a required argument parsed by the supplied conversion function.
     *
     * @param id argument name
     * @param function converts the input string to a value
     * @return the argument definition
     */
    public static Argument required(String id, Function<String, Object> function) {
        return new Argument(id, function, true, null);
    }

    /**
     * Creates an optional string argument without a default value.
     *
     * @param id argument name
     * @return the argument definition
     */
    public static Argument optional(String id) {
        return new Argument(id, string -> string, false, null);
    }

    /**
     * Creates an optional argument parsed by the supplied conversion function.
     *
     * @param id argument name
     * @param function converts the input string to a value
     * @return the argument definition
     */
    public static Argument optional(String id, Function<String, Object> function) {
        return new Argument(id, function, false, null);
    }

    /**
     * Creates an optional string argument with a default value.
     *
     * @param id argument name
     * @param defaultValue value used when no input is supplied
     * @return the argument definition
     */
    public static Argument optional(String id, Object defaultValue) {
        return new Argument(id, string -> string, false, defaultValue);
    }

    /**
     * Creates an optional argument with a parser and a default value.
     *
     * @param id argument name
     * @param function converts the input string to a value
     * @param defaultValue value used when no input is supplied
     * @return the argument definition
     */
    public static Argument optional(String id, Function<String, Object> function, Object defaultValue) {
        return new Argument(id, function, false, defaultValue);
    }

}
