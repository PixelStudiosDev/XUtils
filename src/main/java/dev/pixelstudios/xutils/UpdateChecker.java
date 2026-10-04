package dev.pixelstudios.xutils;

import dev.pixelstudios.xutils.io.HttpUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public class UpdateChecker {

    private final String url;
    private final String currentVersion;

    private boolean updateAvailable;
    private String latestVersion;

    public UpdateChecker(Source source, int resourceId, int checkEveryXSeconds) {
        this.url = String.format(source.url, resourceId);
        this.currentVersion = XUtils.getPlugin().getDescription().getVersion();

        Tasks.repeatAsync(this::check, 0, checkEveryXSeconds * 20L);
    }

    public void check() {
        Log.info("Checking for updates...");

        HttpUtil.get(url).thenAccept(response -> {
            if (!response.success()) {
                Log.warn("Failed to check for updates.");
                return;
            }

            String latest = response.body();
            if (latest.equals(currentVersion)) return;

            this.updateAvailable = true;
            this.latestVersion = latest;

            Log.info("There is a new update available: {}", latest);
        }).exceptionally(error -> {
            Log.warn("Failed to check for updates: {}", error.getMessage());
            return null;
        });
    }

    @RequiredArgsConstructor
    public enum Source {
        SPIGOT("https://api.spigotmc.org/legacy/update.php?resource=%s"),
        POLYMART("https://api.polymart.org/v1/getResourceInfoSimple/?resource_id=%s&key=version");

        private final String url;
    }

}
