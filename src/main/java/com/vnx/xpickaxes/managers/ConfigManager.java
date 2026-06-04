package com.vnx.xpickaxes.managers;

import com.vnx.xpickaxes.XPickaxes;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class ConfigManager {

    private final XPickaxes plugin;
    private FileConfiguration config;

    private boolean soundsEnabled;
    private boolean particlesEnabled;
    private boolean respectWorldGuard;
    private boolean debugMode;

    private Set<Material> blacklistedBlocks;
    private Map<Material, Material> smeltMap;

    private String prefix;
    private Map<String, String> messages;

    public ConfigManager(XPickaxes plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        config = plugin.getConfig();

        soundsEnabled = config.getBoolean("settings.sounds", true);
        particlesEnabled = config.getBoolean("settings.particles", true);
        respectWorldGuard = config.getBoolean("settings.respect-worldguard", true);
        debugMode = config.getBoolean("settings.debug", false);

        blacklistedBlocks = new java.util.HashSet<>();
        List<String> blacklist = config.getStringList("blacklisted-blocks");
        for (String s : blacklist) {
            Material m = Material.getMaterial(s.toUpperCase());
            if (m != null) blacklistedBlocks.add(m);
        }

        smeltMap = new HashMap<>();
        if (config.isConfigurationSection("smelt-map")) {
            for (String key : config.getConfigurationSection("smelt-map").getKeys(false)) {
                Material input = Material.getMaterial(key.toUpperCase());
                Material output = Material.getMaterial(config.getString("smelt-map." + key, "").toUpperCase());
                if (input != null && output != null) {
                    smeltMap.put(input, output);
                }
            }
        }

        prefix = colorize(config.getString("messages.prefix", "&8[&bxPickaxes&8] "));
        messages = new HashMap<>();
        if (config.isConfigurationSection("messages")) {
            for (String key : config.getConfigurationSection("messages").getKeys(false)) {
                messages.put(key, colorize(config.getString("messages." + key, "")));
            }
        }
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, prefix + "&cMissing message: " + key);
    }

    public String getMessage(String key, String... replacements) {
        String msg = getMessage(key);
        for (int i = 0; i < replacements.length - 1; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }
        return msg;
    }

    public String getPrefix() { return prefix; }
    public boolean isSoundsEnabled() { return soundsEnabled; }
    public boolean isParticlesEnabled() { return particlesEnabled; }
    public boolean isRespectWorldGuard() { return respectWorldGuard; }
    public boolean isDebugMode() { return debugMode; }
    public Set<Material> getBlacklistedBlocks() { return blacklistedBlocks; }
    public Map<Material, Material> getSmeltMap() { return smeltMap; }

    private String colorize(String text) {
        return text.replace("&", "§");
    }
}
