package com.donutsmp.homesystem.gui;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.models.Home;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.UUID;

public class DeleteConfirmationGUI {

    private final HomeSystem plugin;
    private final Player player;
    private final String homeName;
    private final Home home;

    public DeleteConfirmationGUI(HomeSystem plugin, Player player, String homeName, Home home) {
        this.plugin = plugin;
        this.player = player;
        this.homeName = homeName;
        this.home = home;
    }

    public void open() {
        Inventory inventory = Bukkit.createInventory(null, 27,
                ChatColor.RED + "Delete Home: " + homeName);

        // Confirmation items
        ItemStack confirmItem = createConfirmItem();
        ItemStack cancelItem = createCancelItem();

        // Layout: [empty] [empty] [confirm] [empty] [empty] [empty] [empty] [empty] [empty] [empty] [empty] [empty] [empty] [empty]
        inventory.setItem(11, confirmItem); // Center
        inventory.setItem(15, cancelItem); // Bottom center

        player.openInventory(inventory);
    }

    private ItemStack createConfirmItem() {
        ItemStack item = new ItemStack(Material.GREEN_WOOL);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GREEN + "Confirm Delete");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Click to confirm deletion",
                    ChatColor.GRAY + "of home: " + ChatColor.WHITE + homeName,
                    "",
                    ChatColor.YELLOW + "This action cannot be undone!"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createCancelItem() {
        ItemStack item = new ItemStack(Material.RED_WOOL);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "Cancel");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Click to cancel deletion",
                    ChatColor.GRAY + "and keep your home"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    // Register the events for this GUI
    public void registerEvents() {
        Bukkit.getPluginManager().registerEvents(new DeleteConfirmationListener(), plugin);
    }

    private class DeleteConfirmationListener implements org.bukkit.event.Listener {

        @EventHandler
        public void onInventoryClick(InventoryClickEvent event) {
            if (!(event.getWhoClicked() instanceof Player)) {
                return;
            }

            Player player = (Player) event.getWhoClicked();
            String title = event.getView().getTitle();

            if (!title.equals(ChatColor.RED + "Delete Home: " + homeName)) {
                return;
            }

            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() == Material.AIR) {
                return;
            }

            if (event.getSlot() == 11) { // Confirm
                player.closeInventory();

                // Delete the home
                if (plugin.getDatabaseManager().deleteHome(player.getUniqueId(), homeName)) {
                    player.sendMessage(ChatColor.GREEN + "Home deleted!");
                } else {
                    player.sendMessage(ChatColor.RED + "Failed to delete home. Please try again.");
                }

            } else if (event.getSlot() == 15) { // Cancel
                player.closeInventory();
            }
        }
    }
}
