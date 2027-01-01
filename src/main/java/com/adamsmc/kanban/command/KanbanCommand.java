package com.adamsmc.kanban.command;

import com.adamsmc.kanban.AdamsKanbanPlugin;
import com.adamsmc.kanban.model.KanbanTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class KanbanCommand implements CommandExecutor {
    private final AdamsKanbanPlugin plugin;

    public KanbanCommand(AdamsKanbanPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.isOp() && !sender.hasPermission("kanban.admin")) {
            sender.sendMessage(Component.text("Only server OPs can manage the Kanban board.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            if (sender instanceof Player player) {
                plugin.getKanbanGUI().open(player);
            } else {
                sender.sendMessage("Usage: /kanban <add|setboard|removeboard|reload>");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "add" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /kanban add <task title>", NamedTextColor.RED));
                    return true;
                }
                String title = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                String assignee = sender instanceof Player p ? p.getName() : "Console";
                KanbanTask task = plugin.getTaskManager().addTask(title, assignee);
                plugin.getBoardRenderer().render();
                sender.sendMessage(Component.text("Added task #" + task.getId() + ": " + title, NamedTextColor.GREEN));
            }
            case "setboard" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Run this in-game or edit config.yml.");
                    return true;
                }
                Location loc = player.getLocation();
                BlockFace facing = player.getFacing().getOppositeFace();
                if (args.length >= 5) {
                    try {
                        double x = Double.parseDouble(args[1]);
                        double y = Double.parseDouble(args[2]);
                        double z = Double.parseDouble(args[3]);
                        facing = BlockFace.valueOf(args[4].toUpperCase());
                        loc = new Location(player.getWorld(), x, y, z);
                    } catch (Exception e) {
                        player.sendMessage(Component.text("Usage: /kanban setboard [x y z NORTH|SOUTH|EAST|WEST]", NamedTextColor.RED));
                        return true;
                    }
                }
                plugin.getBoardRenderer().setBoardLocation(loc, facing);
                player.sendMessage(Component.text("Kanban board placed facing " + facing.name() + "!", NamedTextColor.GREEN));
            }
            case "removeboard" -> {
                plugin.getBoardRenderer().removeBoard();
                sender.sendMessage(Component.text("Kanban board removed from the world.", NamedTextColor.YELLOW));
            }
            case "reload" -> {
                plugin.reloadConfig();
                plugin.getTaskManager().load();
                plugin.getBoardRenderer().render();
                sender.sendMessage(Component.text("Kanban board reloaded.", NamedTextColor.GREEN));
            }
            default -> sender.sendMessage(Component.text("Unknown subcommand. Use /kanban [add|setboard|removeboard|reload]", NamedTextColor.RED));
        }
        return true;
    }
}
