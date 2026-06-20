package net.kastelcraft.wingsaddon.message;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Map;

public final class MessageManager {

    private final JavaPlugin plugin;
    private File file;
    private FileConfiguration messages;

    public MessageManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        if (file == null) {
            file = new File(plugin.getDataFolder(), "messages.yml");
        }

        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(file);
    }

    public void send(Player player, String path) {
        send((CommandSender) player, path, Map.of());
    }

    public void sendIfEnabled(Player player, String path, String enabledPath) {
        if (messages.getBoolean(enabledPath, true)) {
            send(player, path);
        }
    }

    public void send(CommandSender sender, String path) {
        send(sender, path, Map.of());
    }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        String message = get(path, placeholders);
        if (!message.isBlank()) {
            sender.sendMessage(message);
        }
    }

    public String get(String path, Map<String, String> placeholders) {
        String message = messages.getString("messages." + path, "");
        if (message == null || message.isBlank()) {
            return "";
        }

        String prefix = messages.getString("prefix", "");
        String formatted = prefix + message;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            formatted = formatted.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return color(formatted);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}