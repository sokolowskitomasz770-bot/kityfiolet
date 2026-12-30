package pl.purplekits;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class KitService {
    private final PurpleKits plugin;

    public KitService(PurpleKits plugin) {
        this.plugin = plugin;
    }

    public boolean claim(Player player, Kit kit) {
        if (!player.hasPermission(kit.permission())) {
            return fail(player, "no-permission", "%kit%", kit.getName());
        }
        long left = plugin.cooldowns().remaining(player, kit);
        if (left > 0) {
            plugin.message(player, "cooldown", "%kit%", kit.getName(), "%time%", Text.time(left));
            deny(player);
            return false;
        }
        if (kit.getItems().isEmpty()) return fail(player, "empty-kit", "%kit%", kit.getName());

        PlayerInventory inv = player.getInventory();
        if (!plugin.getConfig().getBoolean("drop-if-full", true)) {
            long free = Arrays.stream(inv.getStorageContents()).filter(Objects::isNull).count();
            if (free < kit.getItems().size()) {
                return fail(player, "no-space", "%slots%", String.valueOf(kit.getItems().size()));
            }
        }

        // cooldown startuje przed wydaniem itemów, aby nie dało się odebrać dwa razy
        plugin.cooldowns().start(player, kit);

        List<ItemStack> rest = new ArrayList<>();
        for (ItemStack original : kit.getItems().values()) {
            ItemStack item = original.clone();
            if (!equip(inv, item)) rest.add(item);
        }
        inv.addItem(rest.toArray(new ItemStack[0])).values()
                .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));

        plugin.message(player, "claimed", "%kit%", kit.getName());
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.4f);
        return true;
    }

    private boolean equip(PlayerInventory inv, ItemStack item) {
        if (!plugin.getConfig().getBoolean("auto-equip-armor", true) || item.getAmount() != 1) return false;
        String type = item.getType().name();
        EquipmentSlot slot;
        if (type.endsWith("_HELMET")) slot = EquipmentSlot.HEAD;
        else if (type.endsWith("_CHESTPLATE") || type.equals("ELYTRA")) slot = EquipmentSlot.CHEST;
        else if (type.endsWith("_LEGGINGS")) slot = EquipmentSlot.LEGS;
        else if (type.endsWith("_BOOTS")) slot = EquipmentSlot.FEET;
        else return false;

        ItemStack current = inv.getItem(slot);
        if (current != null && !current.getType().isAir()) return false;
        inv.setItem(slot, item);
        return true;
    }

    private boolean fail(Player player, String key, String... placeholders) {
        plugin.message(player, key, placeholders);
        deny(player);
        return false;
    }

    private void deny(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1f);
    }
}
