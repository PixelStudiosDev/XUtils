package dev.pixelstudios.xutils.command;

import dev.pixelstudios.xutils.XUtils;
import lombok.Getter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/** Registered Bukkit command wrapper with support for nested subcommands. */
@Getter
public final class CommandWrapper extends Command implements PluginIdentifiableCommand {

    private final CommandHandler commandHandler = new CommandHandler(this);

    private final Map<String, CommandWrapper> subCommands = new HashMap<>();

    private final BiConsumer<CommandSender, String[]> executor;
    private final BiConsumer<ConsoleCommandSender, String[]> consoleExecutor;
    private final BiConsumer<Player, String[]> playerExecutor;
    private final BiFunction<CommandSender, String[], List<String>> tabCompleter;

    private final boolean playerOnly;
    private final boolean consoleOnly;

    CommandWrapper(
            String name,
            String permission,
            String description,
            List<String> aliases,
            BiConsumer<CommandSender, String[]> executor,
            BiConsumer<ConsoleCommandSender, String[]> consoleExecutor,
            BiConsumer<Player, String[]> playerExecutor,
            BiFunction<CommandSender, String[], List<String>> tabCompleter,
            List<CommandWrapper> subCommands
    ) {
        super(name.toLowerCase());

        setPermission(permission);
        setDescription(description);
        setAliases(aliases);

        this.executor = executor;
        this.consoleExecutor = consoleExecutor;
        this.playerExecutor = playerExecutor;
        this.tabCompleter = tabCompleter;

        for (CommandWrapper command : subCommands) {
            this.subCommands.put(command.getName(), command);

            for (String alias : command.getAliases()) {
                this.subCommands.put(alias, command);
            }
        }

        this.playerOnly = playerExecutor != null && executor == null && consoleExecutor == null;
        this.consoleOnly = consoleExecutor != null && executor == null && playerExecutor == null;
    }

    /** Returns the child command with the given name or alias, if present. */
    public CommandWrapper getSubCommand(String name) {
        return this.subCommands.get(name.toLowerCase());
    }

    /** Returns the child commands registered directly under this command. */
    public Collection<CommandWrapper> getSubCommands() {
        return this.subCommands.values();
    }

    /** Returns whether the sender satisfies this command's permission requirement. */
    public boolean hasPermission(CommandSender sender) {
        return getPermission() == null || sender.hasPermission(getPermission());
    }

    /** Dispatches this command through its configured handler. */
    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        return this.commandHandler.execute(sender, args);
    }

    /** Delegates tab completion to the configured handler. */
    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return this.commandHandler.tabComplete(sender, args);
    }

    /** Returns the plugin that owns this command. */
    @Override
    public Plugin getPlugin() {
        return XUtils.getPlugin();
    }

}
