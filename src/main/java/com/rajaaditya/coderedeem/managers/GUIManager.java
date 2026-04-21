package com.rajaaditya.coderedeem.managers;

import com.rajaaditya.coderedeem.CodeRedeem;
import com.rajaaditya.coderedeem.gui.CommandsGUI;
import com.rajaaditya.coderedeem.gui.EditCodeGUI;
import com.rajaaditya.coderedeem.gui.ExpiresGUI;
import com.rajaaditya.coderedeem.gui.MaxPlayersGUI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GUIManager {
    
    private final CodeRedeem plugin;
    private final ConfigManager configManager;
    private final CodeManager codeManager;
    private final Map<UUID, String> pendingInputs;
    private final Map<UUID, String> editSessions;
    
    public GUIManager(CodeRedeem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.codeManager = plugin.getCodeManager();
        this.pendingInputs = new HashMap<>();
        this.editSessions = new HashMap<>();
    }
    
    public void openEditGUI(Player player, String codeName) {
        EditCodeGUI.open(player, codeName, this);
    }
    
    public void openCommandsGUI(Player player, String codeName) {
        CommandsGUI.open(player, codeName, this);
    }
    
    public void openExpiresGUI(Player player, String codeName) {
        ExpiresGUI.open(player, codeName, this);
    }
    
    public void openMaxPlayersGUI(Player player, String codeName) {
        MaxPlayersGUI.open(player, codeName, this);
    }
    
    public ItemStack getGUIItem(String itemKey, String... replacements) {
        String material = configManager.getGUIItemConfig(itemKey, "material");
        String name = configManager.getGUIItemConfig(itemKey, "name");
        List<String> lore = configManager.getGUIItemLore(itemKey);
        
        if (material.isEmpty()) material = "STONE";
        if (name.isEmpty()) name = "Item";
        
        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                String placeholder = replacements[i];
                String value = replacements[i + 1];
                name = name.replace(placeholder, value);
                for (int j = 0; j < lore.size(); j++) {
                    lore.set(j, lore.get(j).replace(placeholder, value));
                }
            }
        }
        
        return createGUIItem(material, name, lore);
    }
    
    public ItemStack createGUIItem(String material, String name, List<String> lore) {
        try {
            ItemStack item = new ItemStack(Material.valueOf(material));
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(name.replace("&", "§"));
                if (lore != null) {
                    for (int i = 0; i < lore.size(); i++) {
                        lore.set(i, lore.get(i).replace("&", "§"));
                    }
                    meta.setLore(lore);
                }
                item.setItemMeta(meta);
            }
            return item;
        } catch (IllegalArgumentException e) {
            ItemStack stone = new ItemStack(Material.STONE);
            ItemMeta meta = stone.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("§cInvalid Material: " + material);
                stone.setItemMeta(meta);
            }
            return stone;
        }
    }
    
    public void setPendingInput(UUID playerId, String type) {
        pendingInputs.put(playerId, type);
    }
    
    public String getPendingInput(UUID playerId) {
        return pendingInputs.get(playerId);
    }
    
    public void removePendingInput(UUID playerId) {
        pendingInputs.remove(playerId);
    }
    
    public void setEditSession(UUID playerId, String codeName) {
        editSessions.put(playerId, codeName);
    }
    
    public String getEditSession(UUID playerId) {
        return editSessions.get(playerId);
    }
    
    public void removeEditSession(UUID playerId) {
        editSessions.remove(playerId);
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public CodeManager getCodeManager() {
        return codeManager;
    }
}