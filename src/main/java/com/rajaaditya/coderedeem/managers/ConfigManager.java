package com.rajaaditya.coderedeem.managers;

import com.rajaaditya.coderedeem.CodeRedeem;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.List;

public class ConfigManager {
    
    private final CodeRedeem plugin;
    private FileConfiguration config;
    
    public ConfigManager(CodeRedeem plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        config = plugin.getConfig();
    }
    
    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }
    
    public String getMessage(String path) {
        return config.getString("messages." + path, "Message not found: " + path)
                .replace("&", "§");
    }
    
    public String getPrefix() {
        return config.getString("prefix", "§8[§6CodeRedeem§8]").replace("&", "§");
    }
    
    public List<String> getDefaultRewards() {
        return config.getStringList("default-rewards");
    }
    
    public boolean isAutoCleanup() {
        return config.getBoolean("settings.auto-cleanup", true);
    }
    
    public int getCleanupInterval() {
        return config.getInt("settings.cleanup-interval", 10);
    }
    
    public String getGUIText(String path) {
        return config.getString("gui." + path, "GUI Text not found").replace("&", "§");
    }
    
    public String getGUIItemConfig(String itemKey, String type) {
        return config.getString("gui-items." + itemKey + "." + type, "");
    }
    
    public List<String> getGUIItemLore(String itemKey) {
        return config.getStringList("gui-items." + itemKey + ".lore");
    }
}