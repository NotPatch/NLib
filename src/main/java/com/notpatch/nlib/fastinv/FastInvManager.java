package com.notpatch.nlib.fastinv;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.plugin.Plugin;
import space.arim.morepaperlib.MorePaperLib;

import java.util.Objects;

/**
 * Manager for FastInv listeners.
 *
 * @author MrMicky
 */
public final class FastInvManager {

    private static InventoryListener registeredListener;

    private FastInvManager() {
        throw new UnsupportedOperationException();
    }

    /**
     * Register listeners for FastInv.
     *
     * @param plugin plugin to register
     * @throws NullPointerException  if plugin is null
     * @throws IllegalStateException if FastInv is already registered
     */
    public static synchronized void register(Plugin plugin) {
        Objects.requireNonNull(plugin, "plugin");

        if (isRegistered()) {
            throw new IllegalStateException("FastInv is already registered");
        }

        InventoryListener listener = new InventoryListener(plugin);
        Bukkit.getPluginManager().registerEvents(listener, plugin);
        registeredListener = listener;
    }

    /**
     * Return if the FastInv listeners are active. They no longer are once their plugin was disabled.
     */
    public static synchronized boolean isRegistered() {
        InventoryListener listener = registeredListener;
        return listener != null && HandlerList.getRegisteredListeners(listener.plugin).stream()
                .anyMatch(registered -> registered.getListener() == listener);
    }

    public static final class InventoryListener implements Listener {

        private final Plugin plugin;
        private final MorePaperLib morePaperLib;

        public InventoryListener(Plugin plugin) {
            this.plugin = plugin;
            this.morePaperLib = new MorePaperLib(plugin);
        }

        @EventHandler
        public void onInventoryClick(InventoryClickEvent e) {
            if (e.getInventory().getHolder() instanceof FastInv && e.getClickedInventory() != null) {
                FastInv inv = (FastInv) e.getInventory().getHolder();

                boolean wasCancelled = e.isCancelled();
                e.setCancelled(true);

                inv.handleClick(e);

                // This prevents uncanceling the event if another plugin canceled it before
                if (wasCancelled) {
                    e.setCancelled(true);
                }
            }
        }

        @EventHandler
        public void onInventoryDrag(InventoryDragEvent e) {
            if (e.getInventory().getHolder() instanceof FastInv) {
                FastInv inv = (FastInv) e.getInventory().getHolder();

                boolean wasCancelled = e.isCancelled();
                e.setCancelled(true);

                inv.handleDrag(e);

                // This prevents uncanceling the event if another plugin canceled it before
                if (wasCancelled) {
                    e.setCancelled(true);
                }
            }
        }

        @EventHandler
        public void onInventoryOpen(InventoryOpenEvent e) {
            if (e.getInventory().getHolder() instanceof FastInv) {
                FastInv inv = (FastInv) e.getInventory().getHolder();

                inv.handleOpen(e);
            }
        }

        @EventHandler
        public void onInventoryClose(InventoryCloseEvent e) {
            if (e.getInventory().getHolder() instanceof FastInv) {
                FastInv inv = (FastInv) e.getInventory().getHolder();

                if (inv.handleClose(e)) {
                    Player player = (Player) e.getPlayer();
                    this.morePaperLib.scheduling().entitySpecificScheduler(player).run(() -> {
                        if (player.isOnline()) {
                            inv.open(player);
                        }
                    }, () -> {});
                }
            }
        }
    }
}