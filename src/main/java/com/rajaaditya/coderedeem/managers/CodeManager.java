package com.rajaaditya.coderedeem.managers;

import com.rajaaditya.coderedeem.CodeRedeem;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CodeManager {
    
    private final CodeRedeem plugin;
    private FileConfiguration codesConfig;
    private File codesFile;
    
    public CodeManager(CodeRedeem plugin) {
        this.plugin = plugin;
        loadCodes();
    }
    
    public void loadCodes() {
        codesFile = new File(plugin.getDataFolder(), "codes.yml");
        if (!codesFile.exists()) {
            try {
                codesFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create codes.yml: " + e.getMessage());
            }
        }
        codesConfig = YamlConfiguration.loadConfiguration(codesFile);
    }
    
    public void saveCodes() {
        try {
            codesConfig.save(codesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save codes.yml: " + e.getMessage());
        }
    }
    
    public boolean createCode(String codeName, int hours, int maxPlayers) {
        if (codesConfig.contains(codeName)) {
            return false;
        }
        
        long created = System.currentTimeMillis();
        
        codesConfig.set(codeName + ".created", created);
        codesConfig.set(codeName + ".duration", hours);
        codesConfig.set(codeName + ".max-players", maxPlayers);
        codesConfig.set(codeName + ".rewards", plugin.getConfigManager().getDefaultRewards());
        codesConfig.set(codeName + ".used-by", new ArrayList<String>());
        codesConfig.set(codeName + ".used-count", 0);
        
        saveCodes();
        return true;
    }
    
    public boolean deleteCode(String codeName) {
        if (!codesConfig.contains(codeName)) {
            return false;
        }
        
        codesConfig.set(codeName, null);
        saveCodes();
        return true;
    }
    
    public List<String> getActiveCodes() {
        List<String> activeCodes = new ArrayList<>();
        for (String code : codesConfig.getKeys(false)) {
            if (!isCodeExpired(code)) {
                activeCodes.add(code);
            }
        }
        return activeCodes;
    }
    
    public boolean isCodeExpired(String codeName) {
        if (!codesConfig.contains(codeName)) {
            return true;
        }
        
        long created = codesConfig.getLong(codeName + ".created");
        int durationHours = codesConfig.getInt(codeName + ".duration");
        
        if (durationHours == 0) {
            return false;
        }
        
        long expires = created + (durationHours * 3600000L);
        return System.currentTimeMillis() > expires;
    }
    
    public boolean canUseCode(String codeName, UUID playerId) {
        if (!codesConfig.contains(codeName) || isCodeExpired(codeName)) {
            return false;
        }
        
        List<String> usedBy = codesConfig.getStringList(codeName + ".used-by");
        int maxPlayers = codesConfig.getInt(codeName + ".max-players");
        int usedCount = codesConfig.getInt(codeName + ".used-count");
        
        boolean withinPlayerLimit = (maxPlayers == 0) || (usedCount < maxPlayers);
        
        return !usedBy.contains(playerId.toString()) && withinPlayerLimit;
    }
    
    public boolean redeemCode(String codeName, UUID playerId) {
        if (!canUseCode(codeName, playerId)) {
            return false;
        }
        
        List<String> usedBy = codesConfig.getStringList(codeName + ".used-by");
        usedBy.add(playerId.toString());
        
        int usedCount = codesConfig.getInt(codeName + ".used-count") + 1;
        
        codesConfig.set(codeName + ".used-by", usedBy);
        codesConfig.set(codeName + ".used-count", usedCount);
        
        saveCodes();
        return true;
    }
    
    public List<String> getRewards(String codeName) {
        return codesConfig.getStringList(codeName + ".rewards");
    }
    
    public void setRewards(String codeName, List<String> rewards) {
        codesConfig.set(codeName + ".rewards", rewards);
        saveCodes();
    }
    
    public int getDuration(String codeName) {
        return codesConfig.getInt(codeName + ".duration");
    }
    
    public void setDuration(String codeName, int duration) {
        codesConfig.set(codeName + ".duration", duration);
        saveCodes();
    }
    
    public int getMaxPlayers(String codeName) {
        return codesConfig.getInt(codeName + ".max-players");
    }
    
    public void setMaxPlayers(String codeName, int maxPlayers) {
        codesConfig.set(codeName + ".max-players", maxPlayers);
        saveCodes();
    }
    
    public void cleanupExpiredCodes() {
        List<String> toRemove = new ArrayList<>();
        for (String code : codesConfig.getKeys(false)) {
            if (isCodeExpired(code)) {
                toRemove.add(code);
            }
        }
        
        for (String code : toRemove) {
            codesConfig.set(code, null);
        }
        
        if (!toRemove.isEmpty()) {
            saveCodes();
        }
    }
    
    public String getRemainingTime(String codeName) {
        if (!codesConfig.contains(codeName)) {
            return "Expired";
        }
        
        long created = codesConfig.getLong(codeName + ".created");
        int durationHours = codesConfig.getInt(codeName + ".duration");
        
        if (durationHours == 0) {
            return "Never";
        }
        
        long expires = created + (durationHours * 3600000L);
        long remaining = expires - System.currentTimeMillis();
        
        if (remaining <= 0) return "Expired";
        
        long days = remaining / 86400000;
        long hours = (remaining % 86400000) / 3600000;
        long minutes = (remaining % 3600000) / 60000;
        
        if (days > 0) {
            return days + "d " + hours + "h";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else {
            return minutes + "m";
        }
    }
    
    public CodeRedeem getPlugin() {
        return plugin;
    }
}