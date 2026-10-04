package dev.pixelstudios.xutils.menu;

import dev.pixelstudios.xutils.player.MessageUtil;
import dev.pixelstudios.xutils.player.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryClickEvent;

@FunctionalInterface
public interface MenuAction {

    void execute(InventoryClickEvent event, Menu menu);

    static MenuAction run(Runnable runnable) {
        return (event, menu) -> runnable.run();
    }

    static MenuAction message(String message) {
        return (event, menu) -> {
            MessageUtil.send(menu.getPlayer(), menu.getPlaceholders().parse(message));
        };
    }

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

    static MenuAction sound(String sound) {
        return (event, menu) -> {
            SoundUtil.play(menu.getPlayer(), sound);
        };
    }

    static MenuAction previousPage() {
        return (event, menu) -> {
            if (menu instanceof PaginatedMenu<?> paginatedMenu) {
                paginatedMenu.previousPage();
            }
        };
    }

    static MenuAction nextPage() {
        return (event, menu) -> {
            if (menu instanceof PaginatedMenu<?> paginatedMenu) {
                paginatedMenu.nextPage();
            }
        };
    }

    static MenuAction close() {
        return (event, menu) -> {
            menu.close();
        };
    }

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
