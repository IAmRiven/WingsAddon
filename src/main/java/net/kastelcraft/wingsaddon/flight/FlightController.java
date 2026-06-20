package net.kastelcraft.wingsaddon.flight;

import net.kastelcraft.wingsaddon.enchant.WingsEnchantDetector;
import net.kastelcraft.wingsaddon.message.MessageManager;
import net.kastelcraft.wingsaddon.region.ProtectionStonesRegionChecker;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FlightController {

    private final JavaPlugin plugin;
    private final WingsEnchantDetector enchantDetector;
    private final ProtectionStonesRegionChecker regionChecker;
    private final MessageManager messageManager;
    private final Map<UUID, PreviousFlightState> enabledByPlugin = new HashMap<>();
    private BukkitTask task;

    public FlightController(JavaPlugin plugin, WingsEnchantDetector enchantDetector, ProtectionStonesRegionChecker regionChecker, MessageManager messageManager) {
        this.plugin = plugin;
        this.enchantDetector = enchantDetector;
        this.regionChecker = regionChecker;
        this.messageManager = messageManager;
    }

    public void startTask() {
        stopTask();
        long interval = Math.max(1L, plugin.getConfig().getLong("check-interval-ticks", 20L));
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, interval, interval);
    }

    public void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void reload() {
        enchantDetector.reload();
        startTask();
        updateAll();
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player, false);
        }
    }

    public void updateLater(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> update(player, false));
    }

    public void update(Player player, boolean forceDisable) {
        if (!player.isOnline()) {
            return;
        }

        if (isNaturallyAllowedToFly(player) || forceDisable) {
            disable(player, false);
            return;
        }

        boolean shouldFly = enchantDetector.hasWings(player) && regionChecker.canUseWings(player);
        if (shouldFly) {
            enable(player);
        } else {
            disable(player, true);
        }
    }

    public void disableAll() {
        stopTask();
        for (Player player : Bukkit.getOnlinePlayers()) {
            disable(player, false);
        }
        enabledByPlugin.clear();
    }

    private void enable(Player player) {
        UUID uuid = player.getUniqueId();
        if (!enabledByPlugin.containsKey(uuid)) {
            enabledByPlugin.put(uuid, new PreviousFlightState(player.getAllowFlight(), player.isFlying()));
            player.setAllowFlight(true);
            messageManager.sendIfEnabled(player, "flight-enabled", "settings.send-flight-enabled");
        }
    }

    public void disable(Player player, boolean notify) {
        PreviousFlightState previous = enabledByPlugin.remove(player.getUniqueId());
        if (previous == null) {
            return;
        }

        if (!isNaturallyAllowedToFly(player)) {
            player.setFlying(false);
            player.setAllowFlight(previous.allowFlight());
            if (previous.allowFlight()) {
                player.setFlying(previous.flying());
            }
        }

        if (notify) {
            messageManager.sendIfEnabled(player, "flight-disabled", "settings.send-flight-disabled");
        }
    }

    private boolean isNaturallyAllowedToFly(Player player) {
        GameMode gameMode = player.getGameMode();
        return gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR;
    }

    private record PreviousFlightState(boolean allowFlight, boolean flying) {
    }
}
