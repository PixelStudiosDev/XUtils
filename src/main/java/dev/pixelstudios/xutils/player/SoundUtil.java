package dev.pixelstudios.xutils.player;

import com.cryptomorin.xseries.XSound;
import lombok.experimental.UtilityClass;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.List;

@UtilityClass
public class SoundUtil {

    public static void play(List<Player> players, String sound) {
        XSound.play(sound, x -> x.forPlayers(players));
    }

    public static void play(Player player, String sound) {
        XSound.play(sound, x -> x.forPlayers(player));
    }

    public static void play(Player player, Sound sound) {
        player.playSound(player, sound, 1, 1);
    }

    public static void play(Player player, Sound sound, float volume, float pitch) {
        player.playSound(player, sound, volume, pitch);
    }

    public static void play(List<Player> players, Sound sound) {
        players.forEach(player -> play(player, sound));
    }

    public static void play(List<Player> players, Sound sound, float volume, float pitch) {
        players.forEach(player -> play(player, sound, volume, pitch));
    }

    public static void play(Player player, ConfigurationSection config, String path) {
        if (player == null || config == null || path == null) return;

        if (config.isList(path)) {
            for (String sound : config.getStringList(path)) {
                play(player, sound);
            }
        } else if (config.isString(path)) {
            play(player, config.getString(path));
        }
    }

    public static void play(List<Player> players, ConfigurationSection config, String path) {
        if (players == null || players.isEmpty() || config == null || path == null) return;

        if (config.isList(path)) {
            for (String sound : config.getStringList(path)) {
                play(players, sound);
            }
        } else if (config.isString(path)) {
            play(players, config.getString(path));
        }
    }

}
