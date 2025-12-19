package com.donutsmp.homesystem.listeners;

import com.donutsmp.homesystem.HomeSystem;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final HomeSystem plugin;

    public JoinListener(HomeSystem plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Player join event - currently no messages shown
    }
}
