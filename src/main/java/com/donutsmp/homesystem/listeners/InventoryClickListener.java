package com.donutsmp.homesystem.listeners;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.gui.HomeGUI;
import com.donutsmp.homesystem.gui.DeleteConfirmationGUI;
import com.donutsmp.homesystem.models.Home;
import com.donutsmp.homesystem.listeners.SetHomeChatListener;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.inventory.ItemStack;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InventoryClickListener implements Listener {

    private final HomeSystem plugin;
    private final Map<UUID, BukkitTask> teleportTasks = new HashMap<>();
    private final Map<UUID, Location> startLocations = new HashMap<>();
    private SetHomeChatListener chatListener;

    public InventoryClickListener(HomeSystem plugin) {
        this.plugin = plugin;
        this.chatListener = new SetHomeChatListener(plugin);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        if (!title.equals(ChatColor.GRAY + "Home")) {
            return;
        }

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }

        int slot = event.getSlot();

        // Handle home items and empty slots
        if (clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasDisplayName()) {
            String displayName = clickedItem.getItemMeta().getDisplayName();

            // Handle blue beds (existing homes) - teleport with 5 second delay
            if (clickedItem.getType() == Material.BLUE_BED && displayName.startsWith(ChatColor.BLUE.toString())) {
                String homeName = ChatColor.stripColor(displayName);
                Home home = plugin.getDatabaseManager().getHome(player.getUniqueId(), homeName);

                if (home != null) {
                    if (player.hasPermission("homesystem.tp")) {
                        if (home.getLocation() != null) {
                            player.closeInventory();
                            startTeleportDelay(player, home, homeName);
                        } else {
                            player.sendMessage(ChatColor.RED + "The world '" + home.getWorldName() + "' is not loaded!");
                        }
                    } else {
                        player.sendMessage(ChatColor.RED + "You don't have permission to teleport to homes!");
                    }
                }
            }
            // Handle red beds (empty slots) - no action, only red dye works
            else if (clickedItem.getType() == Material.RED_BED) {
                // Do nothing - only red dye should work for creating homes
                return;
            }
            // Handle red dye (create new home)
            else if (clickedItem.getType() == Material.RED_DYE && displayName.equals(ChatColor.RED + "Create Home")) {
                // Create home with default name "Home" or "Home2", "Home3", etc.
                if (player.hasPermission("homesystem.create")) {
                    int maxHomes = getMaxHomes(player);
                    int currentHomes = plugin.getDatabaseManager().getHomeCount(player.getUniqueId());
                    
                    if (currentHomes >= maxHomes) {
                        player.sendMessage(ChatColor.RED + "You created all your possible Homes!");
                        return;
                    }
                    
                    // Find a unique home name
                    String homeName = "Home";
                    int counter = 2;
                    while (plugin.getDatabaseManager().homeExists(player.getUniqueId(), homeName)) {
                        homeName = "Home" + counter;
                        counter++;
                    }
                    
                    // Create the home
                    if (plugin.getDatabaseManager().createHome(player.getUniqueId(), homeName, player.getLocation())) {
                        player.sendMessage(ChatColor.GREEN + "Home created!");
                        // Refresh GUI
                        new HomeGUI(plugin, player).open();
                    } else {
                        player.sendMessage(ChatColor.RED + "Failed to set home. Please try again later.");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "You don't have permission to create homes!");
                }
            }
            // Handle lapis lazuli (delete existing home)
            else if (clickedItem.getType() == Material.LAPIS_LAZULI && displayName.equals(ChatColor.BLUE + "Delete Home")) {
                // Find the corresponding home above this lapis (9 slots above)
                int homeSlot = slot - 9;
                ItemStack homeItem = event.getInventory().getItem(homeSlot);
                if (homeItem != null && homeItem.hasItemMeta() && homeItem.getItemMeta().hasDisplayName()) {
                    String homeName = ChatColor.stripColor(homeItem.getItemMeta().getDisplayName());
                    Home home = plugin.getDatabaseManager().getHome(player.getUniqueId(), homeName);

                    if (home != null) {
                        if (player.hasPermission("homesystem.delete")) {
                            // Create confirmation GUI
                            DeleteConfirmationGUI confirmGUI = new DeleteConfirmationGUI(plugin, player, homeName, home);
                            confirmGUI.open();
                            confirmGUI.registerEvents();
                        } else {
                            player.sendMessage(ChatColor.RED + "You don't have permission to delete homes!");
                        }
                    }
                }
            }
        }
    }

    private void startTeleportDelay(Player player, Home home, String homeName) {
        UUID playerId = player.getUniqueId();

        // Cancel any existing teleport task for this player
        if (teleportTasks.containsKey(playerId)) {
            teleportTasks.get(playerId).cancel();
        }

        // Store starting location
        startLocations.put(playerId, player.getLocation());

        // Create countdown task
        BukkitTask task = new BukkitRunnable() {
            int countdown = 5;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    this.cancel();
                    teleportTasks.remove(playerId);
                    startLocations.remove(playerId);
                    return;
                }

                if (countdown > 0) {
                    // Show countdown above hotbar
                    player.sendActionBar(ChatColor.YELLOW + "Teleporting to " + ChatColor.WHITE + homeName +
                                      ChatColor.YELLOW + " in " + ChatColor.RED + countdown +
                                      ChatColor.YELLOW + " seconds... Don't move!");
                    countdown--;
                } else {
                    // Teleport the player
                    if (home.getLocation() != null) {
                        player.teleport(home.getLocation());
                        player.sendActionBar(ChatColor.GREEN + "Welcome home!");
                    }

                    // Clean up
                    this.cancel();
                    teleportTasks.remove(playerId);
                    startLocations.remove(playerId);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // Run every second (20 ticks)

        teleportTasks.put(playerId, task);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        // Check if Player has a teleport task
        if (teleportTasks.containsKey(playerId)) {
            Location from = event.getFrom();
            Location to = event.getTo();

            // Check if player moved significantly (changed position, not just head rotation)
            // Allow small movements (0.1 blocks) for natural movement
            if (Math.abs(from.getX() - to.getX()) > 0.1 || 
                Math.abs(from.getY() - to.getY()) > 0.1 || 
                Math.abs(from.getZ() - to.getZ()) > 0.1) {
                
                // Cancel teleport
                teleportTasks.get(playerId).cancel();
                teleportTasks.remove(playerId);
                startLocations.remove(playerId);

                player.sendActionBar(ChatColor.RED + "Teleport cancelled! You moved.");
                event.setCancelled(true);
            }
        }
    }

    private int getMaxHomes(Player player) {
        // 2 free homes, 5 with permission
        if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        }
        return 2;
    }
}
