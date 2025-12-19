package com.donutsmp.homesystem;

import com.donutsmp.homesystem.commands.HomeCommand;
import com.donutsmp.homesystem.commands.HomeGuiCommand;
import com.donutsmp.homesystem.commands.DelHomeCommand;
import com.donutsmp.homesystem.commands.SetHomeCommand;
import com.donutsmp.homesystem.database.DatabaseManager;
import com.donutsmp.homesystem.listeners.JoinListener;
import com.donutsmp.homesystem.listeners.InventoryClickListener;
import com.donutsmp.homesystem.listeners.SetHomeChatListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class HomeSystem extends JavaPlugin {

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        saveDefaultConfig();

        // Initialize database
        this.databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        // Register commands
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("homes").setExecutor(new HomeCommand(this));
        getCommand("homegui").setExecutor(new HomeGuiCommand(this));
        getCommand("team").setExecutor((sender, command, label, args) -> {
            sender.sendMessage("Feature not available yet");
            return true;
        });

        // Register listeners
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(this), this);
        getServer().getPluginManager().registerEvents(new SetHomeChatListener(this), this);

        getLogger().info("HomeSystem has been enabled!");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("HomeSystem has been disabled!");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}
