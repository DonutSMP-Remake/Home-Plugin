package com.donutsmp.homesystem.commands;

import com.donutsmp.homesystem.HomeSystem;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetHomeCommand implements CommandExecutor {

    private final HomeSystem plugin;

    public SetHomeCommand(HomeSystem plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("homesystem.set")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to set homes!");
            return true;
        }

        String homeName = args.length > 0 ? args[0] : "home";

        if (homeName.length() > 16) {
            player.sendMessage(ChatColor.RED + "Home names cannot be longer than 16 characters!");
            return true;
        }

        if (homeName.matches("[^a-zA-Z0-9_-]")) {
            player.sendMessage(ChatColor.RED + "Home names can only contain letters, numbers, underscores, and hyphens!");
            return true;
        }

        if (plugin.getDatabaseManager().homeExists(player.getUniqueId(), homeName)) {
            player.sendMessage(ChatColor.RED + "You already have a home named '" + homeName + "'!");
            return true;
        }

        int maxHomes = getMaxHomes(player);
        int currentHomes = plugin.getDatabaseManager().getHomeCount(player.getUniqueId());

        if (currentHomes >= maxHomes) {
            player.sendMessage(ChatColor.RED + "You have reached your maximum home limit of " + maxHomes + "!");
            return true;
        }

        if (plugin.getDatabaseManager().createHome(player.getUniqueId(), homeName, player.getLocation())) {
            player.sendMessage(ChatColor.GREEN + "Home '" + ChatColor.YELLOW + homeName + ChatColor.GREEN + "' has been set!");
            player.sendMessage(ChatColor.GRAY + "You now have " + (currentHomes + 1) + "/" + maxHomes + " homes.");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to set home. Please try again later.");
        }

        return true;
    }

    private int getMaxHomes(Player player) {
        // Always return 5 as requested
        return 5;
    }
}
