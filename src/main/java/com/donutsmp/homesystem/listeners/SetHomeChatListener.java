package com.donutsmp.homesystem.listeners;

import com.donutsmp.homesystem.HomeSystem;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SetHomeChatListener implements Listener {

    private final HomeSystem plugin;
    private final Map<UUID, String> pendingHomeSetups = new HashMap<>();

    public SetHomeChatListener(HomeSystem plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        String message = event.getMessage().trim();
        UUID playerId = player.getUniqueId();

        if (!pendingHomeSetups.containsKey(playerId)) {
            return;
        }

        String homeName = pendingHomeSetups.get(playerId);

        // Handle cancellation (including ESC key)
        if (message.equalsIgnoreCase("cancel") || message.equals("escape")) {
            pendingHomeSetups.remove(playerId);
            player.sendMessage(ChatColor.YELLOW + "Home setup cancelled.");
            event.setCancelled(true); // Don't process the chat message
            return;
        }

        // For GUI-created homes, always use "home" as name
        if (homeName.equals("gui_home")) {
            homeName = "home";
        }

        // Validate home name
        if (homeName.length() > 16) {
            player.sendMessage(ChatColor.RED + "Home names cannot be longer than 16 characters!");
            pendingHomeSetups.remove(playerId);
            event.setCancelled(true);
            return;
        }

        if (homeName.matches("[^a-zA-Z0-9_-]")) {
            player.sendMessage(ChatColor.RED + "Home names can only contain letters, numbers, underscores, and hyphens!");
            pendingHomeSetups.remove(playerId);
            event.setCancelled(true);
            return;
        }

        // Check if home already exists
        if (plugin.getDatabaseManager().homeExists(playerId, homeName)) {
            player.sendMessage(ChatColor.RED + "You already have a home named '" + homeName + "'!");
            pendingHomeSetups.remove(playerId);
            event.setCancelled(true);
            return;
        }

        // Check home limit
        int maxHomes = getMaxHomes(player);
        int currentHomes = plugin.getDatabaseManager().getHomeCount(playerId);
        if (currentHomes >= maxHomes) {
            player.sendMessage(ChatColor.RED + "You created all your possible Homes!");
            pendingHomeSetups.remove(playerId);
            event.setCancelled(true);
            return;
        }

        // Set home
        if (plugin.getDatabaseManager().createHome(playerId, homeName, player.getLocation())) {
            player.sendMessage(ChatColor.GREEN + "Home created!");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to set home. Please try again later.");
        }

        // Remove from pending after processing
        pendingHomeSetups.remove(playerId);
        event.setCancelled(true); // Don't process the chat message
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up pending home setups when player quits
        pendingHomeSetups.remove(event.getPlayer().getUniqueId());
    }

    // Method to trigger GUI home creation
    public void startGUIHomeCreation(Player player) {
        pendingHomeSetups.put(player.getUniqueId(), "gui_home");
        player.sendMessage(ChatColor.YELLOW + "Please enter a name for your new home in chat:");
        player.sendMessage(ChatColor.GRAY + "Type 'cancel' or press ESC to cancel this operation.");
        player.sendMessage(ChatColor.GOLD + "Home name: ");
    }

    private int getMaxHomes(Player player) {
        // 2 free homes, 5 with permission
        if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        }
        return 2;
    }
}
