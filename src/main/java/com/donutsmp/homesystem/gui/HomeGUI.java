package com.donutsmp.homesystem.gui;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.models.Home;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class HomeGUI {

    private final HomeSystem plugin;
    private final Player player;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");

    public HomeGUI(HomeSystem plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void open() {
        List<Home> homes = plugin.getDatabaseManager().getHomes(player.getUniqueId());
        int maxHomes = getMaxHomes(player);

        // Fixed 9x4 inventory (36 slots)
        int size = 36;

        Inventory inventory = Bukkit.createInventory(null, size,
                ChatColor.GRAY + "Home");

        // Add header banner
        addHeaderBanner(inventory);

        // Add home items in simplified layout
        addHomeItems(inventory, homes, maxHomes);

        player.openInventory(inventory);
    }

    private void addHeaderBanner(Inventory inventory) {
        // White banner on same row as beds, to the left (slot 10)
        ItemStack banner = new ItemStack(Material.WHITE_BANNER);
        ItemMeta bannerMeta = banner.getItemMeta();
        if (bannerMeta != null) {
            bannerMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.WHITE + "HOME SYSTEM");
            banner.setItemMeta(bannerMeta);
        }
        inventory.setItem(10, banner);
    }

    private void addHomeItems(Inventory inventory, List<Home> homes, int maxHomes) {
        // Start beds at row 2, one more position to the right (slots 12-16)
        int startSlot = 12;

        // Add existing homes (max 5)
        for (int i = 0; i < Math.min(homes.size(), 5); i++) {
            Home home = homes.get(i);
            ItemStack homeItem = createHomeItem(home);
            inventory.setItem(startSlot + i, homeItem);

            // Add lapis lazuli below existing home (row 3) - delete home
            ItemStack lapis = new ItemStack(Material.LAPIS_LAZULI);
            ItemMeta lapisMeta = lapis.getItemMeta();
            if (lapisMeta != null) {
                lapisMeta.setDisplayName(ChatColor.BLUE + "Delete Home");
                lapis.setItemMeta(lapisMeta);
            }
            inventory.setItem(startSlot + i + 9, lapis);
        }

        // Add empty slots for all remaining slots up to 5 (always show 5 slots)
        for (int i = homes.size(); i < 5; i++) {
            ItemStack emptyBed = createEmptyBed();
            inventory.setItem(startSlot + i, emptyBed);

            // Add red dye or gray dye below empty slot (row 3)
            // Only show red dye (Create Home) if player hasn't reached their limit
            if (i < maxHomes) {
                ItemStack redDye = new ItemStack(Material.RED_DYE);
                ItemMeta redMeta = redDye.getItemMeta();
                if (redMeta != null) {
                    redMeta.setDisplayName(ChatColor.RED + "Create Home");
                    redDye.setItemMeta(redMeta);
                }
                inventory.setItem(startSlot + i + 9, redDye);
            } else {
                // Show gray dye for slots beyond the limit
                ItemStack grayDye = new ItemStack(Material.GRAY_DYE);
                ItemMeta grayMeta = grayDye.getItemMeta();
                if (grayMeta != null) {
                    grayMeta.setDisplayName(ChatColor.GRAY + "Limit Reached");
                    grayMeta.setLore(java.util.Arrays.asList(
                            ChatColor.GRAY + "You have reached your home limit",
                            ChatColor.GRAY + "Maximum: " + maxHomes
                    ));
                    grayDye.setItemMeta(grayMeta);
                }
                inventory.setItem(startSlot + i + 9, grayDye);
            }
        }
    }

    // Help button removed as requested

    private ItemStack createHomeItem(Home home) {
        ItemStack item = new ItemStack(Material.BLUE_BED);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.BLUE + home.getName());
            // No lore - only show name when hovering as requested
            item.setItemMeta(meta);
        }

        return item;
    }

    private ItemStack createEmptyBed() {
        ItemStack item = new ItemStack(Material.RED_BED);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "Empty Home Slot");
            // No lore - only show name when hovering as requested
            item.setItemMeta(meta);
        }

        return item;
    }

    private int getMaxHomes(Player player) {
        // 2 free homes, 5 with permission
        if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        }
        return 2;
    }
}
