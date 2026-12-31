package com.notpatch.nlib.util;

import com.notpatch.nlib.NLib;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.util.logging.Level;
import java.util.logging.Logger;

public class NLogger {

    public static void info(String message) {
        log(Level.INFO, ChatColor.GREEN, message);
    }

    public static void warn(String message) {
        log(Level.WARNING, ChatColor.YELLOW, message);
    }

    public static void error(String message) {
        log(Level.SEVERE, ChatColor.RED, message);
    }

    private static void log(Level level, ChatColor color, String message) {
        String name = NLib.isInitialized() ? NLib.getInstance().getPluginName() : "NLib";

        // A Paper PluginLoader runs before the server object exists, so there is no console sender yet.
        if (Bukkit.getServer() == null) {
            Logger.getLogger(name).log(level, ChatColor.stripColor(message));
            return;
        }

        Bukkit.getConsoleSender().sendMessage("§7[§f" + name + "§7] " + color + message);
    }

}
