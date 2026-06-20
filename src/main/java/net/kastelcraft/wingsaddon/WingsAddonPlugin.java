package net.kastelcraft.wingsaddon;

import net.kastelcraft.wingsaddon.command.WingsAddonCommand;
import net.kastelcraft.wingsaddon.enchant.WingsEnchantDetector;
import net.kastelcraft.wingsaddon.flight.FlightController;
import net.kastelcraft.wingsaddon.listener.PlayerStateListener;
import net.kastelcraft.wingsaddon.message.MessageManager;
import net.kastelcraft.wingsaddon.region.ProtectionStonesRegionChecker;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class WingsAddonPlugin extends JavaPlugin {

    private FlightController flightController;
    private MessageManager messageManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        migrateOldConfigMessages();
        this.messageManager = new MessageManager(this);

        WingsEnchantDetector enchantDetector = new WingsEnchantDetector(this);
        ProtectionStonesRegionChecker regionChecker = new ProtectionStonesRegionChecker();
        this.flightController = new FlightController(this, enchantDetector, regionChecker, messageManager);

        Bukkit.getPluginManager().registerEvents(new PlayerStateListener(flightController), this);

        PluginCommand command = getCommand("wingsaddon");
        if (command != null) {
            WingsAddonCommand executor = new WingsAddonCommand(this, flightController, messageManager);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        flightController.startTask();
        getLogger().info("WingsAddon activado.");
    }

    @Override
    public void onDisable() {
        if (flightController != null) {
            flightController.disableAll();
        }
    }

    private void migrateOldConfigMessages() {
        if (getConfig().isConfigurationSection("messages")) {
            getConfig().set("messages", null);
            saveConfig();
            getLogger().info("Se ha eliminado la sección antigua 'messages' de config.yml. Ahora los mensajes se configuran en messages.yml.");
        }
    }
}
