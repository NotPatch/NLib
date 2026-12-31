package com.notpatch.nlib.manager;

import com.notpatch.nlib.NLib;
import com.notpatch.nlib.builder.WarmupBuilder;
import org.bukkit.entity.Player;
import space.arim.morepaperlib.scheduling.ScheduledTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WarmupManager {

    private static final WarmupManager INSTANCE = new WarmupManager();
    private final Map<UUID, ActiveWarmup> activeWarmups = new ConcurrentHashMap<>();

    private WarmupManager() {}

    public static WarmupManager getInstance() {
        return INSTANCE;
    }

    public void startWarmup(WarmupBuilder builder) {
        Player player = builder.getPlayer();
        UUID playerUUID = player.getUniqueId();

        cancelWarmup(player, true);

        if (builder.getOnStart() != null) {
            builder.getOnStart().accept(player);
        }

        // Rounded up, so that a duration below one second still waits
        long ticks = Math.max(1L, (builder.getTimeUnit().toMillis(builder.getDuration()) + 49L) / 50L);

        ActiveWarmup warmup = new ActiveWarmup(builder);
        activeWarmups.put(playerUUID, warmup);

        // The warmup is removed before the callback runs: the callback may throw or start a new warmup
        warmup.task = NLib.getMorePaperLib().scheduling().entitySpecificScheduler(player).runDelayed(() -> {
            if (activeWarmups.remove(playerUUID, warmup)) {
                builder.getOnSuccess().run();
            }
        }, () -> activeWarmups.remove(playerUUID, warmup), ticks);
    }

    public void cancelWarmup(Player player, boolean silent) {
        ActiveWarmup warmup = activeWarmups.remove(player.getUniqueId());
        if (warmup == null) {
            return;
        }

        warmup.cancelTask();

        if (!silent && warmup.builder.getOnCancel() != null) {
            warmup.builder.getOnCancel().accept(player);
        }
    }

    public boolean isWarmingUp(Player player) {
        return activeWarmups.containsKey(player.getUniqueId());
    }

    /**
     * Cancel every running warmup without calling the cancel callbacks.
     */
    public void cancelAll() {
        activeWarmups.values().forEach(ActiveWarmup::cancelTask);
        activeWarmups.clear();
    }

    private static class ActiveWarmup {
        private final WarmupBuilder builder;
        private volatile ScheduledTask task;

        private ActiveWarmup(WarmupBuilder builder) {
            this.builder = builder;
        }

        private void cancelTask() {
            if (task != null) {
                task.cancel();
            }
        }
    }
}
