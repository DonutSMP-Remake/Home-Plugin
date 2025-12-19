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

        int size = 36;

        Inventory inventory = Bukkit.createInventory(null, size,
                ChatColor.GRAY + "Home");

        addHeaderBanner(inventory);

        addHomeItems(inventory, homes, maxHomes);

        player.openInventory(inventory);
    }

    private void addHeaderBanner(Inventory inventory) {
        ItemStack banner = new ItemStack(Material.WHITE_BANNER);
        ItemMeta bannerMeta = banner.getItemMeta();
        if (bannerMeta != null) {
            bannerMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.WHITE + "HOME SYSTEM");
            banner.setItemMeta(bannerMeta);
        }
        inventory.setItem(10, banner);
    }

    private void addHomeItems(Inventory inventory, List<Home> homes, int maxHomes) {
        int startSlot = 12;

        for (int i = 0; i < Math.min(homes.size(), 5); i++) {
            Home home = homes.get(i);
            ItemStack homeItem = createHomeItem(home);
            inventory.setItem(startSlot + i, homeItem);

            ItemStack lapis = new ItemStack(Material.LAPIS_LAZULI);
            ItemMeta lapisMeta = lapis.getItemMeta();
            if (lapisMeta != null) {
                lapisMeta.setDisplayName(ChatColor.BLUE + "Delete Home");
                lapis.setItemMeta(lapisMeta);
            }
            inventory.setItem(startSlot + i + 9, lapis);
        }

        for (int i = homes.size(); i < 5; i++) {
            ItemStack emptyBed = createEmptyBed();
            inventory.setItem(startSlot + i, emptyBed);

            if (i < maxHomes) {
                ItemStack redDye = new ItemStack(Material.RED_DYE);
                ItemMeta redMeta = redDye.getItemMeta();
                if (redMeta != null) {
                    redMeta.setDisplayName(ChatColor.RED + "Create Home");
                    redDye.setItemMeta(redMeta);
                }
                inventory.setItem(startSlot + i + 9, redDye);
            } else {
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

    private ItemStack createHomeItem(Home home) {
        ItemStack item = new ItemStack(Material.BLUE_BED);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.BLUE + home.getName());
            item.setItemMeta(meta);
        }

        return item;
    }

    private ItemStack createEmptyBed() {
        ItemStack item = new ItemStack(Material.RED_BED);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "Empty Home Slot");
            item.setItemMeta(meta);
        }

        return item;
    }

    private int getMaxHomes(Player player) {
        if (player.hasPermission("homesystem.limit.5")) {
            return 5;
        }
        return 2;
    }
}
