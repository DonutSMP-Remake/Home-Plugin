package com.donutsmp.homesystem.commands;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.gui.HomeGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomeGuiCommand implements CommandExecutor {

    private final HomeSystem plugin;

    public HomeGuiCommand(HomeSystem plugin) {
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

        HomeGUI homeGUI = new HomeGUI(plugin, player);
        homeGUI.open();

        return true;
    }
}
