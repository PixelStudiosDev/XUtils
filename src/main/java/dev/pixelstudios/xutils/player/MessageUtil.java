package dev.pixelstudios.xutils.player;

import com.cryptomorin.xseries.messages.ActionBar;
import com.cryptomorin.xseries.messages.Titles;
import dev.pixelstudios.xutils.XUtils;
import dev.pixelstudios.xutils.reflection.VersionUtil;
import dev.pixelstudios.xutils.text.TextUtil;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

/** Sends colored messages, titles, action bars, and interactive prompts to players. */
@UtilityClass
public class MessageUtil {

    /** Sends a colored message to a sender, resolving placeholders for players. */
    public static void send(CommandSender sender, String message) {
        if (message == null || message.isEmpty()) return;

        if (message.startsWith("<center>") && message.endsWith("</center>")) {
            message = TextUtil.getCenteredMessage(message);
        }
        message = TextUtil.parsePlaceholders((sender instanceof Player player) ? player : null, message);

        sender.sendMessage(TextUtil.color(message));
    }

    /** Sends the same message to each player. */
    public static void send(Collection<Player> players, String message) {
        players.forEach(player -> send(player, message));
    }

    /** Sends each line as a message to a sender. */
    public static void send(CommandSender sender, List<String> lines) {
        lines.forEach(message -> send(sender, message));
    }

    /** Sends each line to every player in the collection. */
    public static void send(Collection<Player> players, List<String> lines) {
        players.forEach(player -> send(player, lines));
    }

    /** Sends a clickable message with hover text to a player. */
    public static void send(Player player, List<String> message, List<String> hover, ClickEvent click) {
        if (message.isEmpty()) return;

        message.replaceAll(line -> TextUtil.color(TextUtil.parsePlaceholders(player, line)));
        hover.replaceAll(line -> TextUtil.color(TextUtil.parsePlaceholders(player, line)));

        ComponentBuilder builder = new ComponentBuilder(String.join("\n", message))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(String.join("\n", hover)).create()))
                .event(click);

        player.spigot().sendMessage(builder.create());
    }

    /** Sends a title and subtitle with the specified timing, in ticks. */
    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        if (VersionUtil.supports(11)) {
            player.sendTitle(TextUtil.color(title), TextUtil.color(subtitle), fadeIn, stay, fadeOut);
        } else {
            Titles.sendTitle(player, fadeIn, stay, fadeOut, TextUtil.color(title), TextUtil.color(subtitle));
        }
    }

    /** Sends a colored action bar message to a player. */
    public static void sendActionBar(Player player, String message) {
        ActionBar.sendActionBar(player, TextUtil.color(message));
    }

    /** Repeats an action bar message while a condition remains true. */
    public static void sendActionBarWhile(Player player, String message, Callable<Boolean> condition) {
        BaseComponent component = new ComponentBuilder(TextUtil.color(message)).build();
        ActionBar.sendActionBarWhile(XUtils.getPlugin(), player, component, condition);
    }

    /** Sends a message to all online players. */
    public static void broadcast(String message) {
        Bukkit.getOnlinePlayers().forEach(player -> send(player, message));
    }

    /** Sends a list of messages to all online players. */
    public static void broadcast(List<String> lines) {
        Bukkit.getOnlinePlayers().forEach(player -> send(player, lines));
    }

    /** Prompts a player for input and completes with their response or {@code null} on timeout/cancel. */
    public static CompletableFuture<String> requestInput(Player player, String prompt, int timeout) {
        CompletableFuture<String> future = new CompletableFuture<>();

        ConversationFactory factory = new ConversationFactory(XUtils.getPlugin())
                .withLocalEcho(false)
                .withTimeout(timeout)
                .withEscapeSequence("cancel");

        factory.addConversationAbandonedListener(event -> {
            if (!event.gracefulExit() && !future.isDone()) {
                future.complete(null);
            }
        });

        factory.withFirstPrompt(new StringPrompt() {

            @Override
            public String getPromptText(ConversationContext context) {
                return TextUtil.color(prompt);
            }

            @Override
            public Prompt acceptInput(ConversationContext context, String input) {
                future.complete(input);
                return Prompt.END_OF_CONVERSATION;
            }

        });

        factory.buildConversation(player).begin();
        return future;
    }

}
