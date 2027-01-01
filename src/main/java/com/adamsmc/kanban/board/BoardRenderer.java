package com.adamsmc.kanban.board;

import com.adamsmc.kanban.AdamsKanbanPlugin;
import com.adamsmc.kanban.Settings;
import com.adamsmc.kanban.model.KanbanTask;
import com.adamsmc.kanban.model.TaskStatus;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.List;

public class BoardRenderer {
    private final AdamsKanbanPlugin plugin;
    private final NamespacedKey boardEntityKey;

    public BoardRenderer(AdamsKanbanPlugin plugin) {
        this.plugin = plugin;
        this.boardEntityKey = new NamespacedKey(plugin, "kanban_board_entity");
    }

    public void setBoardLocation(Location loc, BlockFace facing) {
        // Clear the old board first, otherwise moving it far away leaves it behind
        Location previous = getBoardLocation();
        if (previous != null) {
            clearExistingEntities(previous);
        }
        plugin.getConfig().set("board.world", loc.getWorld().getName());
        plugin.getConfig().set("board.x", loc.getX());
        plugin.getConfig().set("board.y", loc.getY());
        plugin.getConfig().set("board.z", loc.getZ());
        plugin.getConfig().set("board.facing", facing.name());
        plugin.getConfig().set("board.placed", true);
        plugin.saveConfig();
        render();
    }

    public void removeBoard() {
        Location center = getBoardLocation();
        if (center != null && center.getWorld() != null) {
            clearExistingEntities(center);
        }
        plugin.getConfig().set("board.placed", false);
        plugin.saveConfig();
    }

    public Location getBoardLocation() {
        if (!plugin.getConfig().getBoolean("board.placed", false)) {
            return null;
        }
        String worldName = plugin.getConfig().getString("board.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().warning("World \"" + worldName + "\" from config.yml is not loaded, so the Kanban board cannot be shown.");
            return null;
        }
        double x = plugin.getConfig().getDouble("board.x");
        double y = plugin.getConfig().getDouble("board.y");
        double z = plugin.getConfig().getDouble("board.z");
        return new Location(world, x, y, z);
    }

    public void render() {
        Location base = getBoardLocation();
        if (base == null || base.getWorld() == null) {
            return;
        }

        clearExistingEntities(base);

        BlockFace facing;
        try {
            facing = BlockFace.valueOf(plugin.getConfig().getString("board.facing", "NORTH").trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            facing = BlockFace.NORTH;
        }

        float yaw = switch (facing) {
            case SOUTH -> 0f;
            case WEST -> 90f;
            case NORTH -> 180f;
            case EAST -> -90f;
            default -> 180f;
        };

        // Right vector relative to board facing
        double rightX = Math.cos(Math.toRadians(yaw));
        double rightZ = Math.sin(Math.toRadians(yaw));

        Settings settings = plugin.getSettings();
        int maxCards = settings.integer("board.max-cards-per-column", 7, 1, 20);
        double scale = settings.decimal("board.scale", 1.0, 0.5, 2.0);
        double spacing = settings.decimal("board.column-spacing", 3.2, 2.0, 6.0);
        int columnWidth = settings.integer("board.column-width", 130, 60, 240);

        List<KanbanTask> todo = plugin.getTaskManager().getTasksByStatus(TaskStatus.TODO);
        List<KanbanTask> inProgress = plugin.getTaskManager().getTasksByStatus(TaskStatus.IN_PROGRESS);
        List<KanbanTask> done = plugin.getTaskManager().getTasksByStatus(TaskStatus.DONE);

        // 1. Top Header Bar (centered above the columns)
        Location headerLoc = base.clone().add(0, 8.6 * scale, 0);
        headerLoc.setYaw(yaw);
        headerLoc.setPitch(0f);

        Component headerText = Component.text(settings.text("board.title", "{server} — KANBAN BOARD"),
                settings.color("board.title-color", NamedTextColor.GOLD), TextDecoration.BOLD);
        if (settings.flag("board.show-totals", true)) {
            headerText = headerText
                    .append(Component.newline())
                    .append(total(TaskStatus.TODO, todo.size()))
                    .append(Component.text("   |   ", NamedTextColor.GRAY))
                    .append(total(TaskStatus.IN_PROGRESS, inProgress.size()))
                    .append(Component.text("   |   ", NamedTextColor.GRAY))
                    .append(total(TaskStatus.DONE, done.size()));
        }

        spawnPanel(headerLoc, headerText, (float) (1.35 * scale), 340, settings.background("board.header-background", 0x16171C));

        // 2. Three columns, left to right
        double[] offsets = {-spacing * scale, 0.0, spacing * scale};
        TaskStatus[] statuses = {TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.DONE};
        List<List<KanbanTask>> columns = List.of(todo, inProgress, done);

        boolean hasDetails = settings.flag("board.show-assignee", true) || settings.flag("board.show-task-id", true);
        int linesPerCard = hasDetails ? 3 : 2;

        for (int i = 0; i < 3; i++) {
            List<KanbanTask> colTasks = columns.get(i);
            int shown = Math.min(colTasks.size(), maxCards);
            int totalLines = colTasks.isEmpty() ? 3 : (2 + shown * linesPerCard + (colTasks.size() > maxCards ? 1 : 0));
            double colY = (7.2 - totalLines * 0.25) * scale;

            Location colLoc = base.clone().add(rightX * offsets[i], colY, rightZ * offsets[i]);
            colLoc.setYaw(yaw);
            colLoc.setPitch(0f);

            Component colText = buildColumnText(statuses[i], colTasks, maxCards);
            spawnPanel(colLoc, colText, (float) scale, columnWidth, settings.background("board.column-background", 0x1E2028));
        }
    }

    private Component total(TaskStatus status, int count) {
        Settings settings = plugin.getSettings();
        return Component.text(settings.columnName(status) + ": " + count, settings.columnColor(status));
    }

    private Component buildColumnText(TaskStatus status, List<KanbanTask> tasks, int maxCards) {
        Settings settings = plugin.getSettings();
        TextColor headerColor = settings.columnColor(status);
        boolean showAssignee = settings.flag("board.show-assignee", true);
        boolean showId = settings.flag("board.show-task-id", true);

        Component comp = Component.text("━━ " + settings.columnName(status) + " (" + tasks.size() + ") ━━\n\n", headerColor, TextDecoration.BOLD);

        if (tasks.isEmpty()) {
            return comp.append(Component.text(settings.text("board.empty-text", "No tasks yet"), NamedTextColor.DARK_GRAY, TextDecoration.ITALIC));
        }

        int shown = Math.min(tasks.size(), maxCards);
        for (int i = 0; i < shown; i++) {
            KanbanTask task = tasks.get(i);
            String details = (showAssignee ? "@" + task.getAssignee() : "")
                    + (showAssignee && showId ? " • " : "")
                    + (showId ? "#" + task.getId() : "");
            comp = comp.append(Component.text("▪ " + task.getTitle() + "\n", NamedTextColor.WHITE))
                    .append(Component.text((details.isEmpty() ? "" : "   " + details + "\n") + "\n", NamedTextColor.GRAY));
        }

        if (tasks.size() > maxCards) {
            comp = comp.append(Component.text("+" + (tasks.size() - maxCards) + " more...", NamedTextColor.DARK_GRAY));
        }
        return comp;
    }

    private void spawnPanel(Location loc, Component text, float scale, int lineWidth, Color bgColor) {
        loc.getWorld().spawn(loc, TextDisplay.class, display -> {
            display.text(text);
            display.setAlignment(TextDisplay.TextAlignment.CENTER);
            display.setBillboard(Display.Billboard.FIXED);
            display.setLineWidth(lineWidth);
            display.setBackgroundColor(bgColor);
            display.setShadowed(true);
            display.setSeeThrough(false);
            display.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 0, 1),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0, 0, 0, 1)
            ));
            display.getPersistentDataContainer().set(boardEntityKey, PersistentDataType.BYTE, (byte) 1);
        });
    }

    /** Removes this plugin's panels from the chunks around the board, loading them if needed. */
    private void clearExistingEntities(Location center) {
        World world = center.getWorld();
        int chunkX = center.getBlockX() >> 4;
        int chunkZ = center.getBlockZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (Entity entity : world.getChunkAt(chunkX + dx, chunkZ + dz).getEntities()) {
                    if (entity instanceof TextDisplay && entity.getPersistentDataContainer().has(boardEntityKey, PersistentDataType.BYTE)) {
                        entity.remove();
                    }
                }
            }
        }
    }
}
