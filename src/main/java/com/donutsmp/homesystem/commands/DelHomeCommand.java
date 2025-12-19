package com.donutsmp.homesystem.commands;

import com.donutsmp.homesystem.HomeSystem;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelHomeCommand implements CommandExecutor {

    private final HomeSystem plugin;

    public DelHomeCommand(HomeSystem plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("homesystem.delete")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to delete homes!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /delhome <name>");
            return true;
        }

        String homeName = args[0];

        if (!plugin.getDatabaseManager().homeExists(player.getUniqueId(), homeName)) {
            player.sendMessage(ChatColor.RED + "You don't have a home named '" + homeName + "'!");
            return true;
        }

        if (plugin.getDatabaseManager().deleteHome(player.getUniqueId(), homeName)) {
            player.sendMessage(ChatColor.GREEN + "Home '" + ChatColor.YELLOW + homeName + ChatColor.GREEN + "' has been deleted!");

            int currentHomes = plugin.getDatabaseManager().getHomeCount(player.getUniqueId());
            int maxHomes = getMaxHomes(player);
            player.sendMessage(ChatColor.GRAY + "You now have " + currentHomes + "/" + maxHomes + " homes.");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to delete home. Please try again later.");
        }

        return true;
    }

    private int getMaxHomes(Player player) {
        if (player.hasPermission("homesystem.limit.unlimited")) {
            return Integer.MAX_VALUE;
        } else if (player.hasPermission("homesystem.limit.10")) {
            return 10;
        } else if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        } else {
            return 5; // Default limit
        }
    }
}
