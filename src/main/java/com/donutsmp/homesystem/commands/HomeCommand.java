package com.donutsmp.homesystem.commands;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.models.Home;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.List;

public class HomeCommand implements CommandExecutor {

    private final HomeSystem plugin;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");

    public HomeCommand(HomeSystem plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("homesystem.use")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to use homes!");
            return true;
        }

        // Always open GUI instead of showing chat output
        com.donutsmp.homesystem.gui.HomeGUI homeGUI = new com.donutsmp.homesystem.gui.HomeGUI(plugin, player);
        homeGUI.open();

        return true;
    }

    private void showHomeList(Player player) {
        List<Home> homes = plugin.getDatabaseManager().getHomes(player.getUniqueId());

        if (homes.isEmpty()) {
            player.sendMessage(ChatColor.YELLOW + "You don't have any homes set yet!");
            player.sendMessage(ChatColor.GRAY + "Use " + ChatColor.WHITE + "/sethome [name]" + ChatColor.GRAY + " to set your first home.");
            return;
        }

        int maxHomes = getMaxHomes(player);
        player.sendMessage(ChatColor.GREEN + "=== Your Homes (" + homes.size() + "/" + maxHomes + ") ===");

        for (Home home : homes) {
            String worldName = home.getWorldName();
            String dateStr = dateFormat.format(home.getCreatedAt());

            player.sendMessage(ChatColor.YELLOW + "• " + ChatColor.WHITE + home.getName() +
                             ChatColor.GRAY + " (" + worldName + ") " +
                             ChatColor.DARK_GRAY + "- " + dateStr);
            player.sendMessage(ChatColor.GRAY + "  Location: " +
                             String.format("%.1f, %.1f, %.1f", home.getX(), home.getY(), home.getZ()));
        }

        player.sendMessage(ChatColor.GRAY + "Use " + ChatColor.WHITE + "/home <name>" + ChatColor.GRAY + " to teleport to a home.");
    }

    private void teleportToHome(Player player, String homeName) {
        if (!player.hasPermission("homesystem.tp")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to teleport to homes!");
            return;
        }

        Home home = plugin.getDatabaseManager().getHome(player.getUniqueId(), homeName);

        if (home == null) {
            player.sendMessage(ChatColor.RED + "You don't have a home named '" + homeName + "'!");
            return;
        }

        if (home.getLocation() == null) {
            player.sendMessage(ChatColor.RED + "The world '" + home.getWorldName() + "' is not loaded!");
            return;
        }

        player.sendMessage(ChatColor.GREEN + "Teleporting to home '" + ChatColor.YELLOW + homeName + ChatColor.GREEN + "'...");
        player.teleport(home.getLocation());
        player.sendMessage(ChatColor.AQUA + "Welcome home!");
    }

    private int getMaxHomes(Player player) {
        // Always return 5 as requested
        return 5;
    }
}
