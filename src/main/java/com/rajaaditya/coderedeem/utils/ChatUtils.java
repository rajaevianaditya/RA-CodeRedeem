package com.rajaaditya.coderedeem.utils;

import org.bukkit.ChatColor;

public class ChatUtils {
    
    public static String format(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    public static String format(String message, Object... replacements) {
        String formatted = format(message);
        for (int i = 0; i < replacements.length; i++) {
            formatted = formatted.replace("{" + i + "}", String.valueOf(replacements[i]));
        }
        return formatted;
    }
}