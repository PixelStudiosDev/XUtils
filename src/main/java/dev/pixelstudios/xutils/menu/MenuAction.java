package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.player.MessageUtil;
import dev.pixelstudios.xutils.player.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryClickEvent;

/** Action that runs in response to a menu item click. */
@FunctionalInterface
public interface MenuAction {

    /** Executes this action for a click event and its owning menu. */
    void execute(InventoryClickEvent event, Menu menu);

    /** Creates an action that runs a {@link Runnable}. */
    static MenuAction run(Runnable runnable) {
        return (event, menu) -> runnable.run();
    }

    /** Creates an action that sends a message to the menu player. */
    static MenuAction message(String message) {
        return (event, menu) -> {
            MessageUtil.send(menu.getPlayer(), menu.getPlaceholders().parse(message));
        };
    }

    /** Creates an action that dispatches a command as the console or menu player. */
    static MenuAction command(String command, boolean console) {
        return (event, menu) -> {
            String parsed = menu.getPlaceholders().parse(command);

            if (console) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
            } else {
                menu.getPlayer().performCommand(parsed);
            }
        };
    }

    /** Creates an action that plays a sound for the menu player. */
    static MenuAction sound(String sound) {
        return (event, menu) -> {
            SoundUtil.play(menu.getPlayer(), sound);
        };
    }

    /** Creates an action that advances a paginated menu to its previous page. */
    static MenuAction previousPage() {
        return (event, menu) -> {
            if (menu instanceof PaginatedMenu<?> paginatedMenu) {
                paginatedMenu.previousPage();
            }
        };
    }

    /** Creates an action that advances a paginated menu to its next page. */
    static MenuAction nextPage() {
        return (event, menu) -> {
            if (menu instanceof PaginatedMenu<?> paginatedMenu) {
                paginatedMenu.nextPage();
            }
        };
    }

    /** Creates an action that closes the menu. */
    static MenuAction close() {
        return (event, menu) -> {
            menu.close();
        };
    }

    /** Parses a configured action string, returning {@code null} for unknown actions. */
    static MenuAction parse(String actionString) {
        String[] parts = actionString.split(":", 2);
        String type = parts[0].toLowerCase().trim();

        if (parts.length == 1) {
            return switch (type) {
                case "next-page" -> MenuAction.nextPage();
                case "previous-page" -> MenuAction.previousPage();
                case "close" -> MenuAction.close();
                default -> null;
            };
        } else if (parts.length == 2) {
            String args = parts[1].trim();

            return switch (type) {
                case "message" -> MenuAction.message(args);
                case "console" -> MenuAction.command(args, true);
                case "command" -> MenuAction.command(args, false);
                case "sound" -> MenuAction.sound(args);
                default -> null;
            };
        }

        return null;
    }

}
