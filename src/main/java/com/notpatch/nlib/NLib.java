package com.notpatch.nlib;

import com.notpatch.nlib.fastinv.FastInvManager;
import com.notpatch.nlib.listener.PlayerMoveListener;
import com.notpatch.nlib.manager.CooldownManager;
import com.notpatch.nlib.manager.WarmupManager;
import com.notpatch.nlib.util.NLogger;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import space.arim.morepaperlib.MorePaperLib;

public class NLib {

    private static NLib instance;

    @Getter
    private JavaPlugin plugin;
    @Getter
    private String pluginName;

    private boolean initialized = false;

    @Getter
    private static CooldownManager cooldownManager;

    @Getter
    private static MorePaperLib morePaperLib;

    private NLib() {}

    public static NLib initialize(JavaPlugin plugin) {
        // Bukkit drops all listeners when the plugin is disabled, so they are registered again after that
        if (instance != null && instance.initialized && FastInvManager.isRegistered()) {
            return instance;
        }

        if (instance == null) {
            instance = new NLib();
        }

        instance.pluginName = plugin.getName();
        instance.plugin = plugin;

        morePaperLib = new MorePaperLib(plugin);
        FastInvManager.register(plugin);

        cooldownManager = CooldownManager.getInstance();

        // Left over from before the plugin was disabled
        cooldownManager.cancelNotificationTasks();
        WarmupManager.getInstance().cancelAll();

        plugin.getServer().getPluginManager().registerEvents(new PlayerMoveListener(), plugin);

        instance.initialized = true;

        NLogger.info("NLib initialized.");

        return instance;
    }

    public static NLib getInstance() {
        if (instance == null || !instance.initialized) {
            throw new IllegalStateException("NLib is not initialized! Call NLib.initialize() first.");
        }
        return instance;
    }

    public static boolean isInitialized() {
        return instance != null && instance.initialized;
    }

}
