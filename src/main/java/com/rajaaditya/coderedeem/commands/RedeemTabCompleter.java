package com.rajaaditya.coderedeem.commands;

import com.rajaaditya.coderedeem.CodeRedeem;
import com.rajaaditya.coderedeem.managers.CodeManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class RedeemTabCompleter implements TabCompleter {
    private final CodeRedeem plugin;
    private final CodeManager codeManager;
    
    public RedeemTabCompleter(CodeRedeem plugin) {
        this.plugin = plugin;
        this.codeManager = plugin.getCodeManager();
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        
        if (args.length == 1) {
            if (sender.hasPermission("coderedeem.admin")) {
                suggestions.add("create");
                suggestions.add("delete");
                suggestions.add("edit");
                suggestions.add("list");
                suggestions.add("reload");
            }
        }
        
        if (args.length == 2 && sender.hasPermission("coderedeem.admin")) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("edit") || subCommand.equals("delete")) {
                suggestions.addAll(codeManager.getActiveCodes());
            }
        }
        
        return suggestions;
    }
}