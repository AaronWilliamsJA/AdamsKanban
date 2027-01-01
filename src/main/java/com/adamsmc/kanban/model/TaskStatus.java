package com.adamsmc.kanban.model;

import net.kyori.adventure.text.format.NamedTextColor;

public enum TaskStatus {
    TODO("TO DO", "todo", NamedTextColor.GOLD),
    IN_PROGRESS("IN PROGRESS", "in-progress", NamedTextColor.AQUA),
    DONE("DONE", "done", NamedTextColor.GREEN);

    private final String displayName;
    private final String configKey;
    private final NamedTextColor defaultColor;

    TaskStatus(String displayName, String configKey, NamedTextColor defaultColor) {
        this.displayName = displayName;
        this.configKey = configKey;
        this.defaultColor = defaultColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getConfigKey() {
        return configKey;
    }

    public NamedTextColor getDefaultColor() {
        return defaultColor;
    }

    public TaskStatus next() {
        return switch (this) {
            case TODO -> IN_PROGRESS;
            case IN_PROGRESS, DONE -> DONE;
        };
    }

    public TaskStatus previous() {
        return switch (this) {
            case TODO, IN_PROGRESS -> TODO;
            case DONE -> IN_PROGRESS;
        };
    }
}
