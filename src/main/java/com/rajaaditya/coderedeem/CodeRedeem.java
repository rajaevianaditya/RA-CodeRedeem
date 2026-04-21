package com.rajaaditya.coderedeem;

import com.rajaaditya.coderedeem.commands.RedeemCommand;
import com.rajaaditya.coderedeem.commands.RedeemTabCompleter;
import com.rajaaditya.coderedeem.managers.CodeManager;
import com.rajaaditya.coderedeem.managers.ConfigManager;
import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class CodeRedeem extends JavaPlugin {
    
    private ConfigManager configManager;
    private CodeManager codeManager;
    private GUIManager guiManager;
    
    @Override
    public void onEnable() {
        // Initialize managers
        this.configManager = new ConfigManager(this);
        this.codeManager = new CodeManager(this);
        this.guiManager = new GUIManager(this);
        
        // Register commands
        this.getCommand("redeem").setExecutor(new RedeemCommand(this));
        this.getCommand("redeem").setTabCompleter(new RedeemTabCompleter(this));
        
        // Register event listener for GUI
        Bukkit.getPluginManager().registerEvents(new GUIListener(this), this);
        
        // Auto cleanup task
        if (configManager.isAutoCleanup()) {
            Bukkit.getScheduler().runTaskTimer(this, () -> {
                codeManager.cleanupExpiredCodes();
            }, 0L, configManager.getCleanupInterval() * 1200L);
        }
        
        getLogger().info("CodeRedeem v1.0 by RajaAditya enabled!");
    }
    
    @Override 
    public void onDisable() {
        if (codeManager != null) {
            codeManager.saveCodes();
        }
        getLogger().info("CodeRedeem v1.0 by RajaAditya disabled!");
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public CodeManager getCodeManager() {
        return codeManager;
    }
    
    public GUIManager getGuiManager() {
        return guiManager;
    }
}