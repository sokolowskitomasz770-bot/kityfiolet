package pl.purplekits;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;

public class GuiListener implements Listener {
    private final PurpleKits plugin;

    public GuiListener(PurpleKits plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        if (!(e.getWhoClicked() instanceof Player player)) return;
        int slot = e.getRawSlot();

        if (menu.type() == Menu.Type.EDIT) {
            handleEditor(e, player, menu, slot);
            return;
        }

        e.setCancelled(true);
        if (slot < 0 || slot >= 54) return;

        if (menu.type() == Menu.Type.PREVIEW) {
            if (slot == 49) later(() -> plugin.gui().openMain(player));
            return;
        }

        Kit kit = plugin.kits().bySlot(slot);
        if (kit == null) {
            if (slot == KitManager.CLOSE_SLOT) later(player::closeInventory);
            return;
        }
        if (e.getClick() == ClickType.LEFT || e.getClick() == ClickType.SHIFT_LEFT) {
            if (plugin.service().claim(player, kit)) later(player::closeInventory);
        } else if (e.getClick() == ClickType.RIGHT || e.getClick() == ClickType.SHIFT_RIGHT) {
            later(() -> plugin.gui().openPreview(player, kit));
        }
    }

    private void handleEditor(InventoryClickEvent e, Player player, Menu menu, int slot) {
        // blokada wyrzucania itemów oraz zbierania szyb podwójnym kliknięciem
        if (slot < 0 || e.getClick() == ClickType.DROP || e.getClick() == ClickType.CONTROL_DROP
                || e.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
            e.setCancelled(true);
            return;
        }
        if (slot < KitManager.ITEM_SLOTS || slot >= 54) return;

        e.setCancelled(true);
        if (slot == GuiManager.SAVE_SLOT) {
            save(player, menu);
            later(player::closeInventory);
        } else if (slot == GuiManager.CANCEL_SLOT) {
            later(player::closeInventory);
        }
    }

    private void save(Player player, Menu menu) {
        Kit kit = plugin.kits().get(menu.kit());
        if (kit == null) {
            plugin.send(player, "&#FF70C0Ten kit już nie istnieje.");
            return;
        }
        kit.getItems().clear();
        for (int i = 0; i < KitManager.ITEM_SLOTS; i++) {
            var item = menu.getInventory().getItem(i);
            if (item != null && !item.getType().isAir()) kit.getItems().put(i, item.clone());
        }
        plugin.send(player, plugin.kits().save()
                ? "&#C77DFFZapisano kit &f" + kit.getName() + "&#C77DFF."
                : "&#FF70C0Błąd zapisu, sprawdź konsolę.");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        boolean blocked = menu.type() != Menu.Type.EDIT
                || e.getRawSlots().stream().anyMatch(s -> s >= KitManager.ITEM_SLOTS && s < 54);
        if (blocked) e.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof Menu menu && e.getPlayer() instanceof Player player) {
            plugin.gui().restore(player, menu);
        }
    }

    // Ochrona przed utratą lub duplikacją itemów w trakcie edycji
    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player p && editing(p)) e.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (editing(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p && editing(p)) e.setCancelled(true);
    }

    private boolean editing(Player player) {
        return player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu
                && menu.type() == Menu.Type.EDIT && menu.snapshot != null;
    }

    private void later(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }
}
