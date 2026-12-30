package pl.purplekits;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/** W pliku trzymamy czas ostatniego odbioru, więc zmiana cooldownu działa od razu. */
public class CooldownManager {
    private final YamlFile file;

    public CooldownManager(PurpleKits plugin) {
        this.file = new YamlFile(plugin, "cooldowns.yml");
    }

    public void load() { file.load(); }
    public boolean isWritable() { return file.isWritable(); }

    public long remaining(Player player, Kit kit) {
        if (kit.getCooldown() <= 0 || player.hasPermission("purplekits.cooldown.bypass")) return 0;
        long last = file.get().getLong(path(player, kit), 0);
        if (last <= 0) return 0;
        long left = kit.getCooldown() * 1000L - (System.currentTimeMillis() - last);
        return left <= 0 ? 0 : (left + 999) / 1000;
    }

    public void start(Player player, Kit kit) {
        if (kit.getCooldown() <= 0) return;
        file.get().set(path(player, kit), System.currentTimeMillis());
        file.save();
    }

    public void removeKit(String kit) {
        for (String uuid : file.get().getKeys(false)) {
            ConfigurationSection s = file.get().getConfigurationSection(uuid);
            if (s != null) s.set(kit, null);
        }
        file.save();
    }

    private String path(Player player, Kit kit) {
        return player.getUniqueId() + "." + kit.getName();
    }
}
