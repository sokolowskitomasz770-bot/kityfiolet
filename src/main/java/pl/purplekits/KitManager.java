package pl.purplekits;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.regex.Pattern;

public class KitManager {
    public static final int CLOSE_SLOT = 49;
    public static final int ITEM_SLOTS = 45;
    private static final Pattern NAME = Pattern.compile("[a-z0-9_-]{1,32}");

    private final YamlFile file;
    private final Map<String, Kit> kits = new LinkedHashMap<>();

    public KitManager(PurpleKits plugin) {
        this.file = new YamlFile(plugin, "kits.yml");
    }

    public void load() {
        kits.clear();
        YamlConfiguration yaml = file.load();
        ConfigurationSection root = yaml.getConfigurationSection("kits");
        if (root == null) return;
        for (String key : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(key);
            String name = key.toLowerCase(Locale.ROOT);
            if (s == null || !NAME.matcher(name).matches()) continue;

            int slot = s.getInt("slot", -1);
            if (!isValidSlot(slot) || bySlot(slot) != null) slot = freeSlot();
            Kit kit = new Kit(name, slot);
            kit.setCooldown(s.getLong("cooldown"));
            ItemStack icon = s.getItemStack("icon");
            if (icon != null && !icon.getType().isAir()) kit.setIcon(icon);

            ConfigurationSection items = s.getConfigurationSection("items");
            if (items != null) {
                for (String index : items.getKeys(false)) {
                    try {
                        int i = Integer.parseInt(index);
                        ItemStack item = items.getItemStack(index);
                        if (i >= 0 && i < ITEM_SLOTS && item != null) kit.getItems().put(i, item);
                    } catch (NumberFormatException ignored) {
                        // pomijamy błędny klucz
                    }
                }
            }
            kits.put(name, kit);
            registerPermission(kit);
        }
    }

    public boolean save() {
        YamlConfiguration yaml = file.get();
        yaml.set("kits", null);
        yaml.createSection("kits");
        for (Kit kit : kits.values()) {
            String path = "kits." + kit.getName();
            yaml.set(path + ".slot", kit.getSlot());
            yaml.set(path + ".cooldown", kit.getCooldown());
            yaml.set(path + ".icon", kit.getIcon());
            kit.getItems().forEach((i, item) -> yaml.set(path + ".items." + i, item));
        }
        return file.save();
    }

    public boolean isWritable() { return file.isWritable(); }
    public static boolean isValidName(String name) { return NAME.matcher(name.toLowerCase(Locale.ROOT)).matches(); }
    public static boolean isValidSlot(int slot) { return slot >= 0 && slot < 54 && slot != CLOSE_SLOT; }
    public Kit get(String name) { return kits.get(name.toLowerCase(Locale.ROOT)); }
    public Collection<Kit> all() { return kits.values(); }

    public Kit bySlot(int slot) {
        return kits.values().stream().filter(k -> k.getSlot() == slot).findFirst().orElse(null);
    }

    /** Najpierw wnętrze ramki, potem sama ramka. Zwraca -1, gdy menu jest pełne. */
    public int freeSlot() {
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 7; col++) {
                if (bySlot(row * 9 + col) == null) return row * 9 + col;
            }
        }
        for (int i = 0; i < 54; i++) {
            if (isValidSlot(i) && bySlot(i) == null) return i;
        }
        return -1;
    }

    public Kit create(String name) {
        int slot = freeSlot();
        if (slot < 0) return null;
        Kit kit = new Kit(name.toLowerCase(Locale.ROOT), slot);
        kits.put(kit.getName(), kit);
        registerPermission(kit);
        save();
        return kit;
    }

    public void delete(Kit kit) {
        kits.remove(kit.getName());
        save();
    }

    /** Rejestracja sprawia, że uprawnienia są widoczne dla LuckPerms (np. w podpowiedziach). */
    private void registerPermission(Kit kit) {
        PluginManager pm = Bukkit.getPluginManager();
        if (pm.getPermission(kit.permission()) == null) {
            pm.addPermission(new Permission(kit.permission(), "Kit " + kit.getName(), PermissionDefault.OP));
        }
        Permission all = pm.getPermission("purplekits.kit.*");
        if (all == null) {
            all = new Permission("purplekits.kit.*", "Wszystkie kity", PermissionDefault.OP);
            pm.addPermission(all);
        }
        all.getChildren().put(kit.permission(), true);
        all.recalculatePermissibles();
    }
}
