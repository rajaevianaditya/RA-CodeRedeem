package com.rajaaditya.coderedeem.gui;

import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class CommandsGUI {
    
    public static void open(Player player, String codeName, GUIManager guiManager) {
        Inventory gui = Bukkit.createInventory(null, 54, "Commands " + codeName);
        
        guiManager.setEditSession(player.getUniqueId(), codeName);
        
        ItemStack addButton = new ItemStack(Material.EMERALD);
        ItemMeta addMeta = addButton.getItemMeta();
        addMeta.setDisplayName("§aAdd Command");
        addMeta.setLore(Arrays.asList("§7Click to add new command"));
        addButton.setItemMeta(addMeta);
        gui.setItem(49, addButton);
        
        ItemStack backButton = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backButton.getItemMeta();
        backMeta.setDisplayName("§7Back");
        backMeta.setLore(Arrays.asList("§7Return to previous menu"));
        backButton.setItemMeta(backMeta);
        gui.setItem(45, backButton);
        
        java.util.List<String> rewards = guiManager.getCodeManager().getRewards(codeName);
        
        for (int i = 0; i < Math.min(rewards.size(), 27); i++) {
            ItemStack book = new ItemStack(Material.BOOK);
            ItemMeta bookMeta = book.getItemMeta();
            bookMeta.setDisplayName("§eCommand " + (i + 1));
            bookMeta.setLore(Arrays.asList(
                "§7Command: §f" + rewards.get(i),
                "§eClick to edit this command"
            ));
            book.setItemMeta(bookMeta);
            gui.setItem(i, book);
        }
        
        for (int i = 0; i < Math.min(rewards.size(), 9); i++) {
            ItemStack barrier = new ItemStack(Material.BARRIER);
            ItemMeta barrierMeta = barrier.getItemMeta();
            barrierMeta.setDisplayName("§cDelete Command " + (i + 1));
            barrierMeta.setLore(Arrays.asList("§7Click to delete this command"));
            barrier.setItemMeta(barrierMeta);
            gui.setItem(27 + i, barrier);
        }
        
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