package com.donutsmp.homesystem.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SignInputGUI implements Listener {

    private final Player player;
    private final String title;
    private final Consumer<String> onComplete;
    private final Runnable onCancel;
    private final Plugin plugin;
    private Inventory inventory;
    private String[] lines = {"", "", "", ""};
    private boolean isEnteringText = false;
    private int currentLine = 0;

    public SignInputGUI(Player player, String title, Consumer<String> onComplete, Runnable onCancel, Plugin plugin) {
        this.player = player;
        this.title = title;
        this.onComplete = onComplete;
        this.onCancel = onCancel;
        this.plugin = plugin;
    }

    public void open() {
        inventory = Bukkit.createInventory(null, 27, title);

        // Create sign display
        ItemStack sign = createSignDisplay();
        inventory.setItem(13, sign);

        // Navigation items
        ItemStack confirm = createItem(Material.LIME_CONCRETE, "§a§lBestätigen",
            "§7Klicke zum Speichern");
        inventory.setItem(15, confirm);

        ItemStack cancel = createItem(Material.RED_CONCRETE, "§c§lAbbrechen",
            "§7Klicke zum Abbrechen");
        inventory.setItem(11, cancel);

        // Line selectors
        updateLineSelectors();

        // Fill empty slots
        fillEmptySlots();

        player.openInventory(inventory);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private ItemStack createSignDisplay() {
        ItemStack sign = new ItemStack(Material.OAK_SIGN);
        ItemMeta meta = sign.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§6Schild-Eingabe");
            List<String> lore = new ArrayList<>();
            lore.add("§7Texteingabe:");
            for (int i = 0; i < 4; i++) {
                String line = lines[i].isEmpty() ? "§8..." : "§f" + lines[i];
                lore.add((i == currentLine ? "§e> " : "§7  ") + line);
            }
            lore.add("");
            lore.add("§7Klicke auf eine Zeile zum Bearbeiten");
            lore.add("§7oder schreibe in den Chat");
            meta.setLore(lore);
            sign.setItemMeta(meta);
        }
        return sign;
    }

    private void updateLineSelectors() {
        for (int i = 0; i < 4; i++) {
            Material material = i == currentLine ? Material.LIME_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE;
            String name = i == currentLine ? "§eZeile " + (i + 1) + " §7(Aktiv)" : "§7Zeile " + (i + 1);
            String lineText = lines[i].isEmpty() ? "§8Leer" : "§f" + lines[i];
            ItemStack selector = createItem(material, name, lineText);

            int slot;
            switch (i) {
                case 0: slot = 9; break;
                case 1: slot = 10; break;
                case 2: slot = 18; break;
                case 3: slot = 19; break;
                default: slot = 9;
            }
            inventory.setItem(slot, selector);
        }
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> loreList = new ArrayList<>();
            for (String line : lore) {
                loreList.add(line);
            }
            meta.setLore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void fillEmptySlots() {
        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
    }

    private void updateDisplay() {
        inventory.setItem(13, createSignDisplay());
        updateLineSelectors();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory() != inventory) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        event.setCancelled(true);
        Player clicker = (Player) event.getWhoClicked();
        if (!clicker.equals(player)) return;

        int slot = event.getSlot();

        // Line selectors
        if (slot == 9 || slot == 10 || slot == 18 || slot == 19) {
            int lineIndex = slot == 9 ? 0 : slot == 10 ? 1 : slot == 18 ? 2 : 3;
            currentLine = lineIndex;
            updateDisplay();
            clicker.sendMessage("§6Zeile " + (lineIndex + 1) + " ausgewählt. Schreibe nun in den Chat.");
            isEnteringText = true;
        }

        // Confirm button
        else if (slot == 15) {
            String result = String.join(" ", lines).trim();
            if (!result.isEmpty()) {
                onComplete.accept(result);
            } else {
                clicker.sendMessage("§cBitte gib einen Text ein!");
                return;
            }
            cleanup();
        }

        // Cancel button
        else if (slot == 11) {
            onCancel.run();
            cleanup();
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory() != inventory) return;
        if (!event.getPlayer().equals(player)) return;

        // Don't cleanup if player is confirming/cancelling through inventory
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && !player.getOpenInventory().getTopInventory().equals(inventory)) {
                onCancel.run();
                cleanup();
            }
        }, 1L);
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!event.getPlayer().equals(player) || !isEnteringText) return;

        event.setCancelled(true);

        String message = event.getMessage();
        if (message.equalsIgnoreCase("cancel")) {
            onCancel.run();
            cleanup();
            return;
        }

        // Update current line
        lines[currentLine] = message;

        // Auto-advance to next line or complete
        if (currentLine < 3) {
            currentLine++;
            Bukkit.getScheduler().runTask(plugin, () -> {
                updateDisplay();
                player.sendMessage("§6Zeile " + (currentLine + 1) + " ausgewählt. Schreibe nun in den Chat.");
            });
        } else {
            // Auto-complete when all lines are filled
            String result = String.join(" ", lines).trim();
            if (!result.isEmpty()) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    onComplete.accept(result);
                    cleanup();
                });
            }
        }
    }

    private void cleanup() {
        HandlerList.unregisterAll(this);
        isEnteringText = false;
        if (player.isOnline()) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.getOpenInventory().getTopInventory().equals(inventory)) {
                    player.closeInventory();
                }
            });
        }
    }
}
