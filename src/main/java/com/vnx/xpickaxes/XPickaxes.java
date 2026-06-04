package com.vnx.xpickaxes;

import com.vnx.xpickaxes.commands.PickaxeCommand;
import com.vnx.xpickaxes.listeners.PickaxeInteractListener;
import com.vnx.xpickaxes.listeners.PickaxeMineListener;
import com.vnx.xpickaxes.listeners.GuiListener;
import com.vnx.xpickaxes.managers.ConfigManager;
import com.vnx.xpickaxes.managers.PickaxeManager;
import com.vnx.xpickaxes.managers.PlayerDataManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class XPickaxes extends JavaPlugin {

    private static XPickaxes instance;
    private ConfigManager configManager;
    private PickaxeManager pickaxeManager;
    private PlayerDataManager playerDataManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        configManager = new ConfigManager(this);
        configManager.load();

        pickaxeManager = new PickaxeManager(this);
        pickaxeManager.load();

        playerDataManager = new PlayerDataManager(this);

        PickaxeCommand pickaxeCommand = new PickaxeCommand(this);
        getCommand("xpickaxe").setExecutor(pickaxeCommand);
        getCommand("xpickaxe").setTabCompleter(pickaxeCommand);

        getServer().getPluginManager().registerEvents(new PickaxeMineListener(this), this);
        getServer().getPluginManager().registerEvents(new PickaxeInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        log(Level.INFO, "&aSuccessfully enabled xPickaxes v" + getDescription().getVersion());
        log(Level.INFO, "&7Loaded &e" + pickaxeManager.getPickaxeCount() + " &7custom pickaxe types.");
    }

    @Override
    public void onDisable() {
        playerDataManager.saveAll();
        log(Level.INFO, "&cxPickaxes disabled.");
    }

    public void reload() {
        reloadConfig();
        configManager.load();
        pickaxeManager.load();
    }

    public static XPickaxes getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PickaxeManager getPickaxeManager() {
        return pickaxeManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public void log(Level level, String message) {
        getLogger().log(level, colorize(message));
    }

    public static String colorize(String text) {
        return text.replace("&", "§");
    }
}
