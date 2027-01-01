package com.adamsmc.kanban.gui;

import com.adamsmc.kanban.AdamsKanbanPlugin;
import com.adamsmc.kanban.Settings;
import com.adamsmc.kanban.model.KanbanTask;
import com.adamsmc.kanban.model.TaskStatus;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class KanbanGUI implements Listener {
    /** Marks our menu, so it is recognised whatever title is configured. */
    private static final class MenuHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private final AdamsKanbanPlugin plugin;
    private final NamespacedKey taskIdKey;

    public KanbanGUI(AdamsKanbanPlugin plugin) {
        this.plugin = plugin;
        this.taskIdKey = new NamespacedKey(plugin, "kanban_task_id");
    }

    public void open(Player player) {
        if (!player.isOp() && !player.hasPermission("kanban.admin")) {
            player.sendMessage(Component.text("Only server OPs can manage the Kanban board.", NamedTextColor.RED));
            return;
        }

        MenuHolder holder = new MenuHolder();
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text(plugin.getSettings().text("menu.title", "{server} - Kanban")));
        holder.inventory = inv;

        // Column headers in top row
        inv.setItem(1, createHeader(Material.GOLD_BLOCK, columnTitle(TaskStatus.TODO)));
        inv.setItem(4, createHeader(Material.DIAMOND_BLOCK, columnTitle(TaskStatus.IN_PROGRESS)));
        inv.setItem(7, createHeader(Material.EMERALD_BLOCK, columnTitle(TaskStatus.DONE)));

        // Dividers in columns 3 and 6
        ItemStack divider = createHeader(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int row = 0; row < 6; row++) {
            inv.setItem(row * 9 + 3, divider);
            inv.setItem(row * 9 + 6, divider);
        }

        populateColumn(inv, TaskStatus.TODO, 0);
        populateColumn(inv, TaskStatus.IN_PROGRESS, 4);
        populateColumn(inv, TaskStatus.DONE, 7);

        player.openInventory(inv);
    }

    private void populateColumn(Inventory inv, TaskStatus status, int startCol) {
        List<KanbanTask> tasks = plugin.getTaskManager().getTasksByStatus(status);
        int slotIndex = 0;
        for (int row = 1; row < 6; row++) {
            for (int colOffset = 0; colOffset < 2; colOffset++) {
                if (slotIndex >= tasks.size()) return;
                int slot = row * 9 + startCol + colOffset;
                inv.setItem(slot, createTaskItem(tasks.get(slotIndex++)));
            }
        }
    }

    private Component columnTitle(TaskStatus status) {
        Settings settings = plugin.getSettings();
        return Component.text(settings.columnName(status), settings.columnColor(status), TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false);
    }

    private ItemStack createHeader(Material mat, Component name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createTaskItem(KanbanTask task) {
        Material mat = switch (task.getStatus()) {
            case TODO -> Material.PAPER;
            case IN_PROGRESS -> Material.WRITABLE_BOOK;
            case DONE -> Material.FILLED_MAP;
        };
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(task.getTitle(), plugin.getSettings().columnColor(task.getStatus()))
                .decoration(TextDecoration.ITALIC, false));
        List<Component> lore = new ArrayList<>(List.of(
                Component.text("ID: #" + task.getId(), NamedTextColor.DARK_GRAY),
                Component.text("Assignee: @" + task.getAssignee(), NamedTextColor.GRAY),
                Component.empty(),
                Component.text("Left-Click: Move Forward →", NamedTextColor.GREEN),
                Component.text("Right-Click: Move Back ←", NamedTextColor.YELLOW)
        ));
        if (plugin.getSettings().flag("menu.allow-delete", true)) {
            lore.add(Component.text("Shift+Click: Delete Task", NamedTextColor.RED));
        }
        meta.lore(lore);
        meta.getPersistentDataContainer().set(taskIdKey, PersistentDataType.STRING, task.getId());
        item.setItemMeta(meta);
        return item;
    }

    private void playSound(Player player, Sound sound, float volume, float pitch) {
        if (plugin.getSettings().flag("menu.sounds", true)) {
            player.playSound(player.getLocation(), sound, volume, pitch);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!player.isOp() && !player.hasPermission("kanban.admin")) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String taskId = clicked.getItemMeta().getPersistentDataContainer().get(taskIdKey, PersistentDataType.STRING);
        if (taskId == null) return;

        plugin.getTaskManager().getTask(taskId).ifPresent(task -> {
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                if (!plugin.getSettings().flag("menu.allow-delete", true)) return;
                plugin.getTaskManager().removeTask(taskId);
                playSound(player, Sound.ENTITY_ITEM_BREAK, 0.7f, 1.0f);
            } else if (event.isLeftClick()) {
                task.setStatus(task.getStatus().next());
                plugin.getTaskManager().save();
                playSound(player, Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.8f, 1.2f);
            } else if (event.isRightClick()) {
                task.setStatus(task.getStatus().previous());
                plugin.getTaskManager().save();
                playSound(player, Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.8f, 0.8f);
            }
            plugin.getBoardRenderer().render();
            open(player);
        });
    }
}
