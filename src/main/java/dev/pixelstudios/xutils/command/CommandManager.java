package dev.pixelstudios.xutils.command;

import lombok.Getter;
import lombok.Setter;
import dev.pixelstudios.xutils.reflection.ReflectionUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;

import java.util.HashMap;
import java.util.Map;

/** Registers and looks up commands created with {@link CommandBuilder}. */
@Getter @Setter
public final class CommandManager {

    private static CommandManager instance;

    private final Map<String, CommandWrapper> commands = new HashMap<>();
    private final CommandMap commandMap;

    private String permissionMessage, unknownCommandMessage, playerOnlyMessage, consoleOnlyMessage;

    private CommandManager() {
        this.commandMap = (CommandMap) ReflectionUtil.getFieldValue(Bukkit.getServer().getClass(), "commandMap", Bukkit.getServer());
    }

    /** Registers a command with Bukkit and stores it by its primary name. */
    public CommandWrapper register(CommandWrapper command) {
        commands.put(command.getName(), command);
        commandMap.register(command.getPlugin().getName(), command);
        return command;
    }

    /** Returns a registered command by name, or {@code null} if it is unknown. */
    public CommandWrapper getCommand(String name) {
        return commands.get(name.toLowerCase());
    }

    /** Returns the shared command manager instance. */
    public static CommandManager get() {
        if (instance == null) {
            instance = new CommandManager();
        }
        return instance;
    }

}
