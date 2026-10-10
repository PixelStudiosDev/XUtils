package dev.pixelstudios.xutils;

import dev.pixelstudios.xutils.text.TextUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.List;

/** Checks a release endpoint and can notify players when a newer version is found. */
public class UpdateChecker {

    private static final String SEPARATOR = "&8" + "▬".repeat(55);

    private final String url;

    @Getter
    private final String currentVersion;

    @Getter
    private volatile String newVersion;

    private boolean started;
    private boolean notifyEnabled;
    private String notifyPermission;
    private final List<DownloadLink> links = new ArrayList<>();

    /**
     * Creates a checker for the given source and resource identifier.
     *
     * @throws NullPointerException if {@code source} is null
     * @throws IllegalStateException if XUtils has not been initialized and its plugin cannot be resolved
     */
    public UpdateChecker(Source source, int resourceId) {
        this.url = source.url.formatted(resourceId);
        this.currentVersion = XUtils.getPlugin().getDescription().getVersion();
    }

    /**
     * Starts periodic update checks using the specified interval in seconds.
     *
     * @throws IllegalStateException if this checker has already been started
     * @throws IllegalArgumentException if {@code checkEverySeconds} is not positive
     */
    public void start(int checkEverySeconds) {
        if (started) {
            throw new IllegalStateException("UpdateChecker is already started");
        }
        if (checkEverySeconds <= 0) {
            throw new IllegalArgumentException("checkEverySeconds must be positive");
        }

        started = true;
        Tasks.repeatAsync(this::check, 0, checkEverySeconds * 20L);
    }

    /** Adds a download link to the update notification. */
    public UpdateChecker downloadLink(String name, String url) {
        links.add(new DownloadLink(name, url));
        return this;
    }

    /**
     * Enables join notifications, gated by a permission or operator status when {@code permission} is null.
     *
     * @throws IllegalStateException if join notifications have already been enabled
     */
    public UpdateChecker notifyOnJoin(String permission) {
        if (notifyEnabled) {
            throw new IllegalStateException("Update notice is already configured");
        }

        this.notifyPermission = permission;
        this.notifyEnabled = true;

        Events.subscribe(PlayerJoinEvent.class, this::onPlayerJoin);
        return this;
    }

    /** Returns whether a newer version has been found. */
    public boolean isUpdateAvailable() {
        return newVersion != null;
    }

    /** Sends the current update notice to a player when notifications are enabled. */
    public void sendUpdateMessage(Player player) {
        String version = newVersion;
        if (version == null || !notifyEnabled) return;

        player.spigot().sendMessage(buildMessage(version));
    }

    private void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (notifyPermission != null ? !player.hasPermission(notifyPermission) : !player.isOp()) return;

        Tasks.later(() -> {
            if (player.isOnline()) {
                sendUpdateMessage(player);
            }
        }, 20L);
    }

    private void check() {
        Log.debug("Checking for updates...");

        HttpUtil.get(url).thenAccept(response -> {
            if (!response.success()) {
                Log.warn("Failed to check for updates. HTTP status: {}", response.code());
                return;
            }

            String latest = response.body() == null ? "" : response.body().trim();

            if (latest.isEmpty() || latest.equals(currentVersion)) return;

            String previous = newVersion;
            newVersion = latest;
            if (!latest.equals(previous)) {
                Log.info("There is a new update available: {}", latest);
            }
        }).exceptionally(error -> {
            Log.warn("Failed to check for updates: {}", error.toString());
            return null;
        });
    }

    private TextComponent buildMessage(String version) {
        String pluginName = XUtils.getPlugin().getName();

        TextComponent message = new TextComponent(TextUtil.color(
                SEPARATOR + "\n"
                        + "&7Update available for &f" + pluginName + " &7(&e" + version + "&7)"
        ));

        if (!links.isEmpty()) {
            message.addExtra(TextUtil.color("\n&7Download: "));
        }

        for (int i = 0; i < links.size(); i++) {
            DownloadLink link = links.get(i);
            if (i > 0) {
                message.addExtra(TextUtil.color("&7 | "));
            }

            TextComponent clickable = new TextComponent(TextUtil.color("&f" + link.name()));
            clickable.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, link.url()));
            clickable.setHoverEvent(new HoverEvent(
                    HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder(TextUtil.color("&8Click to open!")).create()
            ));

            message.addExtra(clickable);
        }

        message.addExtra(TextUtil.color("\n" + SEPARATOR));
        return message;
    }

    /** Supported public update endpoints. */
    @RequiredArgsConstructor
    public enum Source {
        SPIGOT("https://api.spigotmc.org/legacy/update.php?resource=%s"),
        POLYMART("https://api.polymart.org/v1/getResourceInfoSimple/?resource_id=%s&key=version");

        private final String url;
    }

    private record DownloadLink(String name, String url) {}

}
