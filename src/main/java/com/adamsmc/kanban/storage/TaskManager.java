package com.adamsmc.kanban.storage;

import com.adamsmc.kanban.AdamsKanbanPlugin;
import com.adamsmc.kanban.model.KanbanTask;
import com.adamsmc.kanban.model.TaskStatus;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskManager {
    private final AdamsKanbanPlugin plugin;
    private final File tasksFile;
    private final List<KanbanTask> tasks = new ArrayList<>();

    public TaskManager(AdamsKanbanPlugin plugin) {
        this.plugin = plugin;
        this.tasksFile = new File(plugin.getDataFolder(), "tasks.yml");
        load();
    }

    public void load() {
        tasks.clear();
        if (!tasksFile.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(tasksFile);
        ConfigurationSection section = config.getConfigurationSection("tasks");
        if (section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(id);
            if (item == null) continue;
            String title = item.getString("title", "Untitled");
            String assignee = item.getString("assignee", "Server");
            TaskStatus status;
            try {
                status = TaskStatus.valueOf(item.getString("status", "TODO"));
            } catch (IllegalArgumentException e) {
                status = TaskStatus.TODO;
            }
            long createdAt = item.getLong("createdAt", System.currentTimeMillis());
            tasks.add(new KanbanTask(id, title, assignee, status, createdAt));
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (KanbanTask task : tasks) {
            String path = "tasks." + task.getId();
            config.set(path + ".title", task.getTitle());
            config.set(path + ".assignee", task.getAssignee());
            config.set(path + ".status", task.getStatus().name());
            config.set(path + ".createdAt", task.getCreatedAt());
        }
        try {
            config.save(tasksFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save tasks.yml: " + e.getMessage());
        }
    }

    public KanbanTask addTask(String title, String assignee) {
        KanbanTask task = KanbanTask.create(title, assignee);
        tasks.add(task);
        save();
        return task;
    }

    public boolean removeTask(String id) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(id));
        if (removed) {
            save();
        }
        return removed;
    }

    public Optional<KanbanTask> getTask(String id) {
        return tasks.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public List<KanbanTask> getTasksByStatus(TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<KanbanTask> getAllTasks() {
        return new ArrayList<>(tasks);
    }
}
