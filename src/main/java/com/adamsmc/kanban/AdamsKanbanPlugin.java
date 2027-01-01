package com.adamsmc.kanban;

import com.adamsmc.kanban.board.BoardRenderer;
import com.adamsmc.kanban.command.KanbanCommand;
import com.adamsmc.kanban.gui.KanbanGUI;
import com.adamsmc.kanban.storage.TaskManager;
import org.bukkit.plugin.java.JavaPlugin;

public class AdamsKanbanPlugin extends JavaPlugin {
    private Settings settings;
    private TaskManager taskManager;
    private BoardRenderer boardRenderer;
    private KanbanGUI kanbanGUI;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.settings = new Settings(this);
        this.taskManager = new TaskManager(this);
        this.boardRenderer = new BoardRenderer(this);
        this.kanbanGUI = new KanbanGUI(this);

        if (getCommand("kanban") != null) {
            getCommand("kanban").setExecutor(new KanbanCommand(this));
        }
        getServer().getPluginManager().registerEvents(kanbanGUI, this);

        // Render the board on startup if already placed
        getServer().getScheduler().runTaskLater(this, () -> boardRenderer.render(), 20L);
        getLogger().info("AdamsKanban enabled for " + getConfig().getString("server-name", "My Server"));
    }

    public Settings getSettings() {
        return settings;
    }

    public TaskManager getTaskManager() {
        return taskManager;
    }

    public BoardRenderer getBoardRenderer() {
        return boardRenderer;
    }

    public KanbanGUI getKanbanGUI() {
        return kanbanGUI;
    }
}
