package dev.pixelstudios.xutils.player;

import com.cryptomorin.xseries.XSound;
import lombok.experimental.UtilityClass;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.List;

/** Plays sounds for players using Bukkit sounds, XSeries names, or configuration values. */
@UtilityClass
public class SoundUtil {

    /** Plays a version-independent sound identifier for several players. */
    public static void play(List<Player> players, String sound) {
        XSound.play(sound, x -> x.forPlayers(players));
    }

    /** Plays a version-independent sound identifier for one player. */
    public static void play(Player player, String sound) {
        XSound.play(sound, x -> x.forPlayers(player));
    }

    /** Plays a Bukkit sound for a player at default volume and pitch. */
    public static void play(Player player, Sound sound) {
        player.playSound(player, sound, 1, 1);
    }

    /** Plays a Bukkit sound for a player with the specified volume and pitch. */
    public static void play(Player player, Sound sound, float volume, float pitch) {
        player.playSound(player, sound, volume, pitch);
    }

    /** Plays a Bukkit sound for several players at default volume and pitch. */
    public static void play(List<Player> players, Sound sound) {
        players.forEach(player -> play(player, sound));
    }

    /** Plays a Bukkit sound for several players with the specified volume and pitch. */
    public static void play(List<Player> players, Sound sound, float volume, float pitch) {
        players.forEach(player -> play(player, sound, volume, pitch));
    }

    /** Plays the sound or sounds configured at a path for one player. */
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

    /** Plays the sound or sounds configured at a path for several players. */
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
