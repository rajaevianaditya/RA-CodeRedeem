package com.rajaaditya.coderedeem;

import com.rajaaditya.coderedeem.managers.GUIManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GUIListener implements Listener {
    
    private final CodeRedeem plugin;
    private final GUIManager guiManager;
    
    public GUIListener(CodeRedeem plugin) {
        this.plugin = plugin;
        this.guiManager = plugin.getGuiManager();
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getInventory();
        String title = event.getView().getTitle();
        
        boolean isPluginGUI = title.contains("Edit Code:") || 
                             title.contains("Commands") || 
                             title.contains("Edit Expires") || 
                             title.contains("Edit Max Players");
        
        if (!isPluginGUI) {
            return;
        }
        
        event.setCancelled(true);
        
        if (event.getCurrentItem() == null) return;
        
        int slot = event.getSlot();
        
        if (title.contains("Edit Code:")) {
            handleMainGUI(player, slot);
        }
        else if (title.contains("Commands")) {
            handleCommandsGUI(player, slot, inventory);
        }
        else if (title.contains("Edit Expires")) {
            handleExpiresGUI(player, slot);
        }
        else if (title.contains("Edit Max Players")) {
            handleMaxPlayersGUI(player, slot);
        }
    }
    
    private void handleMainGUI(Player player, int slot) {
        String codeName = guiManager.getEditSession(player.getUniqueId());
        if (codeName == null) return;
        
        switch (slot) {
            case 11:
                guiManager.openCommandsGUI(player, codeName);
                break;
            case 13:
                guiManager.openExpiresGUI(player, codeName);
                break;
            case 15:
                guiManager.openMaxPlayersGUI(player, codeName);
                break;
            case 22:
                player.closeInventory();
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aChanges saved!");
                guiManager.removeEditSession(player.getUniqueId());
                break;
            case 26:
                player.closeInventory();
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cEdit cancelled.");
                guiManager.removeEditSession(player.getUniqueId());
                break;
        }
    }
    
    private void handleCommandsGUI(Player player, int slot, Inventory inventory) {
        String codeName = guiManager.getEditSession(player.getUniqueId());
        if (codeName == null) return;
        
        ItemStack clickedItem = inventory.getItem(slot);
        if (clickedItem == null) return;
        
        if (slot == 49 && clickedItem.getType() == Material.EMERALD) {
            player.closeInventory();
            player.sendMessage(guiManager.getConfigManager().getPrefix() + " §eEnter new command in chat (type 'cancel' to cancel):");
            guiManager.setPendingInput(player.getUniqueId(), "add_command");
            return;
        }
        
        if (slot == 45 && clickedItem.getType() == Material.ARROW) {
            guiManager.openEditGUI(player, codeName);
            return;
        }
        
        if (slot >= 0 && slot < 27 && clickedItem.getType() == Material.BOOK) {
            List<String> rewards = guiManager.getCodeManager().getRewards(codeName);
            if (slot < rewards.size()) {
                player.closeInventory();
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §eCurrent: §f" + rewards.get(slot));
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §7Enter new command (type 'cancel' to cancel):");
                guiManager.setPendingInput(player.getUniqueId(), "edit_command:" + slot);
            }
            return;
        }
        
        if (slot >= 27 && slot < 36 && clickedItem.getType() == Material.BARRIER) {
            int commandIndex = slot - 27;
            List<String> rewards = guiManager.getCodeManager().getRewards(codeName);
            if (commandIndex < rewards.size()) {
                rewards.remove(commandIndex);
                guiManager.getCodeManager().setRewards(codeName, rewards);
                guiManager.openCommandsGUI(player, codeName);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aCommand deleted!");
            }
            return;
        }
    }
    
    private void handleExpiresGUI(Player player, int slot) {
        String codeName = guiManager.getEditSession(player.getUniqueId());
        if (codeName == null) return;
        
        switch (slot) {
            case 10:
                guiManager.getCodeManager().setDuration(codeName, 1);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to 1 hour!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 11:
                guiManager.getCodeManager().setDuration(codeName, 6);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to 6 hours!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 12:
                guiManager.getCodeManager().setDuration(codeName, 12);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to 12 hours!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 13:
                guiManager.getCodeManager().setDuration(codeName, 24);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to 24 hours!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 14:
                player.closeInventory();
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §eEnter custom hours (type 'cancel' to cancel):");
                guiManager.setPendingInput(player.getUniqueId(), "custom_hours");
                break;
            case 15:
                guiManager.getCodeManager().setDuration(codeName, 0);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to §cUNLIMITED§a!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 26:
                guiManager.openEditGUI(player, codeName);
                break;
        }
    }
    
    private void handleMaxPlayersGUI(Player player, int slot) {
        String codeName = guiManager.getEditSession(player.getUniqueId());
        if (codeName == null) return;
        
        switch (slot) {
            case 10:
                guiManager.getCodeManager().setMaxPlayers(codeName, 10);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to 10!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 11:
                guiManager.getCodeManager().setMaxPlayers(codeName, 25);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to 25!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 12:
                guiManager.getCodeManager().setMaxPlayers(codeName, 50);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to 50!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 13:
                guiManager.getCodeManager().setMaxPlayers(codeName, 100);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to 100!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 14:
                player.closeInventory();
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §eEnter custom player limit (type 'cancel' to cancel):");
                guiManager.setPendingInput(player.getUniqueId(), "custom_maxplayers");
                break;
            case 15:
                guiManager.getCodeManager().setMaxPlayers(codeName, 0);
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to §cUNLIMITED§a!");
                guiManager.openEditGUI(player, codeName);
                break;
            case 26:
                guiManager.openEditGUI(player, codeName);
                break;
        }
    }
    
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        String pendingInput = guiManager.getPendingInput(player.getUniqueId());
        
        if (pendingInput != null) {
            event.setCancelled(true);
            
            if (message.equalsIgnoreCase("cancel")) {
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cInput cancelled.");
                guiManager.removePendingInput(player.getUniqueId());
                String codeName = guiManager.getEditSession(player.getUniqueId());
                if (codeName != null) {
                    player.getServer().getScheduler().runTask(plugin, () -> {
                        guiManager.openEditGUI(player, codeName);
                    });
                }
                return;
            }
            
            String codeName = guiManager.getEditSession(player.getUniqueId());
            if (codeName == null) {
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cEdit session expired.");
                guiManager.removePendingInput(player.getUniqueId());
                return;
            }
            
            player.getServer().getScheduler().runTask(plugin, () -> {
                handleChatInput(player, message, pendingInput, codeName);
            });
        }
    }
    
    private void handleChatInput(Player player, String message, String pendingInput, String codeName) {
        if (pendingInput.equals("custom_hours")) {
            try {
                int hours = Integer.parseInt(message);
                if (hours > 0) {
                    guiManager.getCodeManager().setDuration(codeName, hours);
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aExpiration set to " + hours + " hours!");
                    guiManager.openEditGUI(player, codeName);
                } else {
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cHours must be greater than 0!");
                    guiManager.openEditGUI(player, codeName);
                }
            } catch (NumberFormatException e) {
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cPlease enter a valid number!");
                guiManager.openEditGUI(player, codeName);
            }
        }
        else if (pendingInput.equals("custom_maxplayers")) {
            try {
                int maxPlayers = Integer.parseInt(message);
                if (maxPlayers > 0) {
                    guiManager.getCodeManager().setMaxPlayers(codeName, maxPlayers);
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aMax players set to " + maxPlayers + "!");
                    guiManager.openEditGUI(player, codeName);
                } else {
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cMax players must be greater than 0!");
                    guiManager.openEditGUI(player, codeName);
                }
            } catch (NumberFormatException e) {
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cPlease enter a valid number!");
                guiManager.openEditGUI(player, codeName);
            }
        }
        else if (pendingInput.equals("add_command")) {
            List<String> rewards = guiManager.getCodeManager().getRewards(codeName);
            rewards.add(message);
            guiManager.getCodeManager().setRewards(codeName, rewards);
            player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aCommand added!");
            guiManager.openCommandsGUI(player, codeName);
        }
        else if (pendingInput.startsWith("edit_command:")) {
            try {
                int commandIndex = Integer.parseInt(pendingInput.split(":")[1]);
                List<String> rewards = guiManager.getCodeManager().getRewards(codeName);
                if (commandIndex >= 0 && commandIndex < rewards.size()) {
                    rewards.set(commandIndex, message);
                    guiManager.getCodeManager().setRewards(codeName, rewards);
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §aCommand updated!");
                    guiManager.openCommandsGUI(player, codeName);
                } else {
                    player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cInvalid command index!");
                    guiManager.openCommandsGUI(player, codeName);
                }
            } catch (NumberFormatException e) {
                player.sendMessage(guiManager.getConfigManager().getPrefix() + " §cError updating command!");
                guiManager.openCommandsGUI(player, codeName);
            }
        }
        
        guiManager.removePendingInput(player.getUniqueId());
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            String title = event.getView().getTitle();
            
            if (title.contains("Edit Code:") && !isSwitchingGUI(title)) {
                guiManager.removeEditSession(player.getUniqueId());
                guiManager.removePendingInput(player.getUniqueId());
            }
        }
    }
    
    private boolean isSwitchingGUI(String title) {
        return title.contains("Commands") || title.contains("Edit Expires") || title.contains("Edit Max Players");
    }
}