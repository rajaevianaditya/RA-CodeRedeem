package com.rajaaditya.coderedeem.gui;

import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class MaxPlayersGUI {
    
    public static void open(Player player, String codeName, GUIManager guiManager) {
        Inventory gui = Bukkit.createInventory(null, 27, 
            guiManager.getConfigManager().getGUIText("max-players.title"));
        
        guiManager.setEditSession(player.getUniqueId(), codeName);
        
        ItemStack players10 = guiManager.getGUIItem("maxplayers-10");
        gui.setItem(10, players10);
        
        ItemStack players25 = guiManager.getGUIItem("maxplayers-25");
        gui.setItem(11, players25);
        
        ItemStack players50 = guiManager.getGUIItem("maxplayers-50");
        gui.setItem(12, players50);
        
        ItemStack players100 = guiManager.getGUIItem("maxplayers-100");
        gui.setItem(13, players100);
        
        ItemStack custom = guiManager.getGUIItem("maxplayers-custom");
        gui.setItem(14, custom);
        
        ItemStack unlimited = new ItemStack(Material.BARRIER);
        ItemMeta unlimitedMeta = unlimited.getItemMeta();
        unlimitedMeta.setDisplayName("§cUnlimited");
        unlimitedMeta.setLore(Arrays.asList("§7No player limit", "§7Click to set unlimited players"));
        unlimited.setItemMeta(unlimitedMeta);
        gui.setItem(15, unlimited);
        
        ItemStack backItem = guiManager.getGUIItem("back");
        gui.setItem(26, backItem);
        
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
        
        player.openInventory(gui);
    }
}