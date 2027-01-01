package com.adamsmc.kanban;

import com.adamsmc.kanban.model.TaskStatus;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Locale;

/** Reads config.yml, falling back to safe values when a setting is missing or invalid. */
public class Settings {
    private final AdamsKanbanPlugin plugin;

    public Settings(AdamsKanbanPlugin plugin) {
        this.plugin = plugin;
    }

    private FileConfiguration config() {
        return plugin.getConfig();
    }

    /** Text setting with {server} filled in. */
    public String text(String path, String fallback) {
        String server = config().getString("server-name", "My Server");
        return config().getString(path, fallback).replace("{server}", server);
    }

    public boolean flag(String path, boolean fallback) {
        return config().getBoolean(path, fallback);
    }

    public int integer(String path, int fallback, int min, int max) {
        return Math.max(min, Math.min(max, config().getInt(path, fallback)));
    }

    public double decimal(String path, double fallback, double min, double max) {
        return Math.max(min, Math.min(max, config().getDouble(path, fallback)));
    }

    public TextColor color(String path, TextColor fallback) {
        String raw = config().getString(path);
        if (raw == null) return fallback;
        String value = raw.trim().toLowerCase(Locale.ROOT);
        TextColor color = value.startsWith("#")
                ? TextColor.fromHexString(value)
                : NamedTextColor.NAMES.value(value);
        if (color == null) {
            plugin.getLogger().warning("Unknown color \"" + raw + "\" at " + path + " in config.yml, using the default.");
            return fallback;
        }
        return color;
    }

    public Color background(String path, int fallbackRgb) {
        int rgb = color(path, TextColor.color(fallbackRgb)).value();
        int opacity = integer("board.background-opacity", 230, 0, 255);
        return Color.fromARGB(opacity, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
    }

    public String columnName(TaskStatus status) {
        return text("columns." + status.getConfigKey() + ".name", status.getDisplayName());
    }

    public TextColor columnColor(TaskStatus status) {
        return color("columns." + status.getConfigKey() + ".color", status.getDefaultColor());
    }
}
