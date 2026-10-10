package dev.pixelstudios.xutils.player;

import com.google.gson.JsonObject;
import dev.pixelstudios.xutils.HttpUtil;
import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Fetches and caches player skin textures from MineSkin. */
@UtilityClass
public class SkinUtil {

    private static final String MINESKIN_URL = "https://api.mineskin.org/generate/url";
    private static final Map<String, SkinProperties> CACHE = new ConcurrentHashMap<>();

    /** Contains the signed texture properties required to apply a player skin. */
    public record SkinProperties(UUID uuid, String value, String signature) {}

    /**
     * Fetches and caches the signed skin properties associated with a texture URL.
     *
     * @return a future that completes with {@code null} when the service returns an unsuccessful response
     */
    public static CompletableFuture<SkinProperties> fetchSkin(String url) {
        if (CACHE.containsKey(url)) {
            return CompletableFuture.completedFuture(CACHE.get(url));
        }

        JsonObject request = new JsonObject();
        request.addProperty("variant", "classic");
        request.addProperty("name", "");
        request.addProperty("visibility", "0");
        request.addProperty("url", url);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        return HttpUtil.post(MINESKIN_URL, request, headers).thenApply(response -> {
            if (!response.success()) {
                return null;
            }
            JsonObject data = response.json().getAsJsonObject("data");
            JsonObject texture = data.getAsJsonObject("texture");

            SkinProperties properties = new SkinProperties(
                    UUID.fromString(data.get("uuid").getAsString()),
                    texture.get("value").getAsString(),
                    texture.get("signature").getAsString()
            );

            CACHE.put(url, properties);
            return properties;
        });
    }

}
