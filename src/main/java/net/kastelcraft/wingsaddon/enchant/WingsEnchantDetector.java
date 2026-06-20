package net.kastelcraft.wingsaddon.enchant;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class WingsEnchantDetector {

    private final JavaPlugin plugin;
    private String enchantmentName;
    private boolean requireArmor;
    private List<ArmorSlot> armorSlots;

    public WingsEnchantDetector(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();
        this.enchantmentName = config.getString("enchantment-name", "Wings");
        this.requireArmor = config.getBoolean("require-armor", true);
        this.armorSlots = new ArrayList<>();

        for (String slotName : config.getStringList("armor-slots")) {
            try {
                armorSlots.add(ArmorSlot.valueOf(slotName.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Armor slot inválido en config.yml: " + slotName);
            }
        }

        if (armorSlots.isEmpty()) {
            armorSlots.add(ArmorSlot.BOOTS);
            armorSlots.add(ArmorSlot.LEGGINGS);
            armorSlots.add(ArmorSlot.CHESTPLATE);
            armorSlots.add(ArmorSlot.HELMET);
        }
    }

    public boolean hasWings(Player player) {
        if (!requireArmor) {
            return true;
        }

        PlayerInventory inventory = player.getInventory();
        for (ArmorSlot slot : armorSlots) {
            if (hasWings(inventory, slot)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasWings(PlayerInventory inventory, ArmorSlot slot) {
        ItemStack item = switch (slot) {
            case BOOTS -> inventory.getBoots();
            case LEGGINGS -> inventory.getLeggings();
            case CHESTPLATE -> inventory.getChestplate();
            case HELMET -> inventory.getHelmet();
        };

        return getAdvancedEnchantLevel(item) >= 1 || hasLoreFallback(item);
    }

    private int getAdvancedEnchantLevel(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return 0;
        }

        try {
            Class<?> aeApi = Class.forName("net.advancedplugins.ae.api.AEAPI");
            for (Method method : aeApi.getMethods()) {
                if (!Modifier.isStatic(method.getModifiers())) {
                    continue;
                }

                Class<?>[] params = method.getParameterTypes();
                if (params.length != 2) {
                    continue;
                }

                Object result = null;
                if (params[0] == String.class && ItemStack.class.isAssignableFrom(params[1])) {
                    result = method.invoke(null, enchantmentName, item);
                } else if (ItemStack.class.isAssignableFrom(params[0]) && params[1] == String.class) {
                    result = method.invoke(null, item, enchantmentName);
                }

                int level = parseLevel(result);
                if (level > 0) {
                    return level;
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // AdvancedEnchantments no está cargado o la API cambió. Se usa fallback por lore.
        }

        return 0;
    }

    private int parseLevel(Object result) {
        if (result instanceof Number number) {
            return number.intValue();
        }
        if (result instanceof Boolean bool) {
            return bool ? 1 : 0;
        }
        return 0;
    }

    private boolean hasLoreFallback(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore() || meta.getLore() == null) {
            return false;
        }

        String target = ChatColor.stripColor(enchantmentName).toLowerCase(Locale.ROOT);
        for (String line : meta.getLore()) {
            String clean = ChatColor.stripColor(line).toLowerCase(Locale.ROOT);
            if (clean.contains(target)) {
                return true;
            }
        }
        return false;
    }

    private enum ArmorSlot {
        BOOTS,
        LEGGINGS,
        CHESTPLATE,
        HELMET
    }
}
