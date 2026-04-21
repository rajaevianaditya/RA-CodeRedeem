package com.rajaaditya.coderedeem.gui;

import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ExpiresGUI {
    
    public static void open(Player player, String codeName, GUIManager guiManager) {
        Inventory gui = Bukkit.createInventory(null, 27, 
            guiManager.getConfigManager().getGUIText("expires.title"));
        
        guiManager.setEditSession(player.getUniqueId(), codeName);
        
        ItemStack hour1 = guiManager.getGUIItem("expires-1h");
        gui.setItem(10, hour1);
        
        ItemStack hour6 = guiManager.getGUIItem("expires-6h");
        gui.setItem(11, hour6);
        
        ItemStack hour12 = guiManager.getGUIItem("expires-12h");
        gui.setItem(12, hour12);
        
        ItemStack hour24 = guiManager.getGUIItem("expires-24h");
        gui.setItem(13, hour24);
        
        ItemStack custom = guiManager.getGUIItem("expires-custom");
        gui.setItem(14, custom);
        
        ItemStack unlimited = new ItemStack(Material.BARRIER);
        ItemMeta unlimitedMeta = unlimited.getItemMeta();
        unlimitedMeta.setDisplayName("§cUnlimited");
        unlimitedMeta.setLore(Arrays.asList("§7Never expire", "§7Click to set unlimited duration"));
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