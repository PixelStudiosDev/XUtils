package dev.pixelstudios.xutils.command;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/** Fluent builder for registering commands and their subcommands. */
@Setter
@Accessors(chain = true, fluent = true)
@RequiredArgsConstructor
public final class CommandBuilder {

    private final String name;

    private final List<CommandWrapper> subCommands = new ArrayList<>();
    private final List<String> aliases = new ArrayList<>();

    private String permission;
    private String description;

    private BiConsumer<CommandSender, String[]> executes;
    private BiConsumer<ConsoleCommandSender, String[]> executesConsole;
    private BiConsumer<Player, String[]> executesPlayer;
    private BiFunction<CommandSender, String[], List<String>> tabComplete;

    /** Adds aliases that can be used to invoke the command. */
    public CommandBuilder aliases(String... aliases) {
        this.aliases.addAll(Arrays.asList(aliases));
        return this;
    }

    /** Adds child commands that are dispatched by their name or alias. */
    public CommandBuilder subCommand(CommandWrapper... subCommands) {
        this.subCommands.addAll(Arrays.asList(subCommands));
        return this;
    }

    /** Creates a command wrapper from the current builder settings. */
    public CommandWrapper build() {
        return new CommandWrapper(
                name,
                permission,
                description,
                aliases,
                executes,
                executesConsole,
                executesPlayer,
                tabComplete,
                subCommands
        );
    }

    /** Builds and registers the command with the shared command manager. */
    public CommandWrapper register() {
        return CommandManager.get().register(build());
    }

}
