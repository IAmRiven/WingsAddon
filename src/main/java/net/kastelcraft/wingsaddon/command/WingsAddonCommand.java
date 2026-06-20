package net.kastelcraft.wingsaddon.command;

import net.kastelcraft.wingsaddon.flight.FlightController;
import net.kastelcraft.wingsaddon.message.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class WingsAddonCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final FlightController flightController;
    private final MessageManager messageManager;

    public WingsAddonCommand(JavaPlugin plugin, FlightController flightController, MessageManager messageManager) {
        this.plugin = plugin;
        this.flightController = flightController;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            messageManager.reload();
            flightController.reload();
            messageManager.send(sender, "reloaded");
            return true;
        }

        messageManager.send(sender, "usage", Map.of("label", label));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase())) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }
}
