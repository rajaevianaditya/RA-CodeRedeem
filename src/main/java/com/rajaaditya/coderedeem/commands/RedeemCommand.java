package com.rajaaditya.coderedeem.commands;

import com.rajaaditya.coderedeem.CodeRedeem;
import com.rajaaditya.coderedeem.managers.CodeManager;
import com.rajaaditya.coderedeem.managers.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class RedeemCommand implements CommandExecutor {
    private final CodeRedeem plugin;
    private final ConfigManager configManager;
    private final CodeManager codeManager;
    
    public RedeemCommand(CodeRedeem plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.codeManager = plugin.getCodeManager();
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player) {
                sender.sendMessage(configManager.getPrefix() + " §cUsage: /redeem <code>");
            } else {
                sender.sendMessage("§cUsage: /redeem <code>");
            }
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "create":
                return createCode(sender, args);
            case "delete":
                return deleteCode(sender, args);
            case "edit":
                return editCode(sender, args);
            case "list":
                return listCodes(sender, args);
            case "reload":
                return reloadPlugin(sender, args);
            default:
                return redeemCode(sender, args[0]);
        }
    }
    
    private boolean createCode(CommandSender sender, String[] args) {
        if (!sender.hasPermission("coderedeem.admin")) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("no-permission"));
            return true;
        }
        
        if (args.length < 4) {
            sender.sendMessage(configManager.getPrefix() + " §cUsage: /redeem create <code> <hours> <maxPlayers>");
            return true;
        }
        
        String codeName = args[1].toUpperCase();
        int hours, maxPlayers;
        
        try {
            hours = Integer.parseInt(args[2]);
            maxPlayers = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage(configManager.getPrefix() + " §cHours and maxPlayers must be numbers!");
            return true;
        }
        
        if (codeManager.createCode(codeName, hours, maxPlayers)) {
            sender.sendMessage(configManager.getPrefix() + " " + 
                configManager.getMessage("code-created").replace("%code%", codeName));
            sender.sendMessage(configManager.getPrefix() + " " + 
                configManager.getMessage("code-info")
                    .replace("%duration%", String.valueOf(hours))
                    .replace("%max_players%", String.valueOf(maxPlayers)));
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("edit-reward-info"));
        } else {
            sender.sendMessage(configManager.getPrefix() + " §cCode already exists!");
        }
        
        return true;
    }
    
    private boolean deleteCode(CommandSender sender, String[] args) {
        if (!sender.hasPermission("coderedeem.admin")) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("no-permission"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(configManager.getPrefix() + " §cUsage: /redeem delete <code>");
            return true;
        }
        
        String codeName = args[1].toUpperCase();
        
        if (codeManager.deleteCode(codeName)) {
            sender.sendMessage(configManager.getPrefix() + " " + 
                configManager.getMessage("code-deleted").replace("%code%", codeName));
        } else {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("code-not-found"));
        }
        
        return true;
    }
    
    private boolean editCode(CommandSender sender, String[] args) {
        if (!sender.hasPermission("coderedeem.edit")) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("no-permission"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(configManager.getPrefix() + " §cUsage: /redeem edit <code>");
            return true;
        }
        
        String codeName = args[1].toUpperCase();
        
        if (!codeManager.getActiveCodes().contains(codeName)) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("code-not-found"));
            return true;
        }
        
        if (sender instanceof Player) {
            plugin.getGuiManager().openEditGUI((Player) sender, codeName);
        } else {
            sender.sendMessage("§cThis command can only be used by players!");
        }
        
        return true;
    }
    
    private boolean listCodes(CommandSender sender, String[] args) {
        if (!sender.hasPermission("coderedeem.admin")) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("no-permission"));
            return true;
        }
        
        List<String> activeCodes = codeManager.getActiveCodes();
        if (activeCodes.isEmpty()) {
            sender.sendMessage(configManager.getPrefix() + " §eNo active codes found.");
        } else {
            sender.sendMessage(configManager.getPrefix() + " " + 
                configManager.getMessage("code-list").replace("%codes%", String.join("§6, §e", activeCodes)));
            
            for (String code : activeCodes) {
                int duration = codeManager.getDuration(code);
                int maxPlayers = codeManager.getMaxPlayers(code);
                int usedCount = codeManager.getActiveCodes().size();
                String remaining = codeManager.getRemainingTime(code);
                
                sender.sendMessage("§8- §6" + code + " §7| §e" + (duration == 0 ? "∞" : duration + "h") + 
                    " §7| §a" + usedCount + "/" + (maxPlayers == 0 ? "∞" : maxPlayers) + " §7| §b" + remaining);
            }
        }
        
        return true;
    }
    
    private boolean reloadPlugin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("coderedeem.admin")) {
            sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("no-permission"));
            return true;
        }
        
        configManager.reloadConfig();
        codeManager.loadCodes();
        sender.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("config-reloaded"));
        
        return true;
    }
    
    private boolean redeemCode(CommandSender sender, String code) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        String codeName = code.toUpperCase();
        
        if (!codeManager.canUseCode(codeName, player.getUniqueId())) {
            if (codeManager.isCodeExpired(codeName)) {
                player.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("code-expired"));
            } else if (codeManager.getActiveCodes().contains(codeName)) {
                player.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("already-redeemed"));
            } else {
                player.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("code-not-found"));
            }
            return true;
        }
        
        List<String> rewards = codeManager.getRewards(codeName);
        for (String reward : rewards) {
            String formattedReward = reward.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formattedReward);
        }
        
        codeManager.redeemCode(codeName, player.getUniqueId());
        
        player.sendMessage(configManager.getPrefix() + " " + configManager.getMessage("redeem-success"));
        return true;
    }
}