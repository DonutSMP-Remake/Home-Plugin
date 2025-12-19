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

        if (clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasDisplayName()) {
            String displayName = clickedItem.getItemMeta().getDisplayName();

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
            else if (clickedItem.getType() == Material.RED_BED) {
                return;
            }
            else if (clickedItem.getType() == Material.RED_DYE && displayName.equals(ChatColor.RED + "Create Home")) {
                if (player.hasPermission("homesystem.create")) {
                    int maxHomes = getMaxHomes(player);
                    int currentHomes = plugin.getDatabaseManager().getHomeCount(player.getUniqueId());

                    if (currentHomes >= maxHomes) {
                        player.sendMessage(ChatColor.RED + "You created all your possible Homes!");
                        return;
                    }

                    String homeName = "Home";
                    int counter = 2;
                    while (plugin.getDatabaseManager().homeExists(player.getUniqueId(), homeName)) {
                        homeName = "Home" + counter;
                        counter++;
                    }

                    if (plugin.getDatabaseManager().createHome(player.getUniqueId(), homeName, player.getLocation())) {
                        player.sendMessage(ChatColor.GREEN + "Home created!");
                        new HomeGUI(plugin, player).open();
                    } else {
                        player.sendMessage(ChatColor.RED + "Failed to set home. Please try again later.");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "You don't have permission to create homes!");
                }
            }
            else if (clickedItem.getType() == Material.LAPIS_LAZULI && displayName.equals(ChatColor.BLUE + "Delete Home")) {
                int homeSlot = slot - 9;
                ItemStack homeItem = event.getInventory().getItem(homeSlot);
                if (homeItem != null && homeItem.hasItemMeta() && homeItem.getItemMeta().hasDisplayName()) {
                    String homeName = ChatColor.stripColor(homeItem.getItemMeta().getDisplayName());
                    Home home = plugin.getDatabaseManager().getHome(player.getUniqueId(), homeName);

                    if (home != null) {
                        if (player.hasPermission("homesystem.delete")) {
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

        if (teleportTasks.containsKey(playerId)) {
            teleportTasks.get(playerId).cancel();
        }

        startLocations.put(playerId, player.getLocation());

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
                    player.sendActionBar(ChatColor.YELLOW + "Teleporting to " + ChatColor.WHITE + homeName +
                                      ChatColor.YELLOW + " in " + ChatColor.RED + countdown +
                                      ChatColor.YELLOW + " seconds... Don't move!");
                    countdown--;
                } else {
                    if (home.getLocation() != null) {
                        player.teleport(home.getLocation());
                        player.sendActionBar(ChatColor.GREEN + "Welcome home!");
                    }

                    this.cancel();
                    teleportTasks.remove(playerId);
                    startLocations.remove(playerId);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);

        teleportTasks.put(playerId, task);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        if (teleportTasks.containsKey(playerId)) {
            Location from = event.getFrom();
            Location to = event.getTo();

            if (Math.abs(from.getX() - to.getX()) > 0.1 ||
                Math.abs(from.getY() - to.getY()) > 0.1 ||
                Math.abs(from.getZ() - to.getZ()) > 0.1) {

                teleportTasks.get(playerId).cancel();
                teleportTasks.remove(playerId);
                startLocations.remove(playerId);

                player.sendActionBar(ChatColor.RED + "Teleport cancelled! You moved.");
                event.setCancelled(true);
            }
        }
    }

    private int getMaxHomes(Player player) {
        if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        }
        return 2;
    }
}
