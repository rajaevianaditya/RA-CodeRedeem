package com.rajaaditya.coderedeem.gui;

import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class EditCodeGUI {
    
    public static void open(Player player, String codeName, GUIManager guiManager) {
        Inventory gui = Bukkit.createInventory(null, 27, 
            guiManager.getConfigManager().getGUIText("main.title").replace("%code%", codeName));
        
        guiManager.setEditSession(player.getUniqueId(), codeName);
        
        int duration = guiManager.getCodeManager().getDuration(codeName);
        String expiresText = (duration == 0) ? "§cUNLIMITED" : duration + " hours";
        
        int maxPlayers = guiManager.getCodeManager().getMaxPlayers(codeName);
        String playersText = (maxPlayers == 0) ? "§cUNLIMITED" : String.valueOf(maxPlayers);
        
        ItemStack commandsItem = guiManager.getGUIItem("commands");
        gui.setItem(11, commandsItem);
        
        ItemStack expiresItem = guiManager.getGUIItem("expires", "%hours%", expiresText);
        gui.setItem(13, expiresItem);
        
        ItemStack maxPlayersItem = guiManager.getGUIItem("max-players", "%count%", playersText);
        gui.setItem(15, maxPlayersItem);
        
        ItemStack saveItem = guiManager.getGUIItem("save");
        gui.setItem(22, saveItem);
        
        ItemStack cancelItem = guiManager.getGUIItem("cancel");
        gui.setItem(26, cancelItem);
        
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
        }
        
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
        
        player.openInventory(gui);
    }
}