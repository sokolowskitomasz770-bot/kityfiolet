package pl.purplekits;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GuiManager {
    public static final int SAVE_SLOT = 50;
    public static final int CANCEL_SLOT = 48;

    private final PurpleKits plugin;

    public GuiManager(PurpleKits plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Menu menu = create(Menu.Type.MAIN, null, plugin.getConfig().getString("titles.main"));
        renderMain(player, menu.getInventory());
        player.openInventory(menu.getInventory());
    }

    public void renderMain(Player player, Inventory inv) {
        ItemStack[] contents = new ItemStack[54];
        for (int i = 0; i < 54; i++) {
            int row = i / 9, col = i % 9;
            if (row == 0 || row == 5 || col == 0 || col == 8) contents[i] = pane(i);
        }
        contents[KitManager.CLOSE_SLOT] = button(Material.BARRIER, "&#FF70C0&lZamknij");
        for (Kit kit : plugin.kits().all()) {
            if (KitManager.isValidSlot(kit.getSlot())) contents[kit.getSlot()] = kitIcon(player, kit);
        }
        inv.setContents(contents);
    }

    public void openPreview(Player player, Kit kit) {
        Menu menu = create(Menu.Type.PREVIEW, kit.getName(), title("titles.preview", kit));
        Inventory inv = menu.getInventory();
        kit.getItems().forEach((i, item) -> inv.setItem(i, item.clone()));
        for (int i = KitManager.ITEM_SLOTS; i < 54; i++) inv.setItem(i, pane(i));
        inv.setItem(49, button(Material.ARROW, "&#C77DFF&l« Powrót"));
        player.openInventory(inv);
    }

    public void openEditor(Player player, Kit kit) {
        player.closeInventory();
        Menu menu = create(Menu.Type.EDIT, kit.getName(), title("titles.edit", kit));
        Inventory inv = menu.getInventory();
        kit.getItems().forEach((i, item) -> inv.setItem(i, item.clone()));
        for (int i = KitManager.ITEM_SLOTS; i < 54; i++) inv.setItem(i, pane(i));
        inv.setItem(CANCEL_SLOT, button(Material.RED_DYE, "&#FF70C0&lAnuluj"));
        inv.setItem(SAVE_SLOT, button(Material.LIME_DYE, "&#C77DFF&lZapisz kit",
                "&fItemy z górnych 5 rzędów", "&fzostaną zapisane w kicie."));

        menu.snapshot = clone(player.getInventory().getContents());
        player.openInventory(inv);
    }

    /** Przywraca ekwipunek admina: edytor kopiuje itemy, a nie je zabiera. */
    public void restore(Player player, Menu menu) {
        if (menu.type() != Menu.Type.EDIT || menu.snapshot == null) return;
        player.setItemOnCursor(null);
        player.getInventory().setContents(menu.snapshot);
        menu.snapshot = null;
    }

    public void closeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu) {
                restore(player, menu);
                player.closeInventory();
            }
        }
    }

    public void refreshMainMenus() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top.getHolder() instanceof Menu menu && menu.type() == Menu.Type.MAIN) {
                renderMain(player, top);
            }
        }
    }

    private Menu create(Menu.Type type, String kit, String title) {
        Menu menu = new Menu(type, kit);
        menu.setInventory(Bukkit.createInventory(menu, 54, Text.color(title)));
        return menu;
    }

    private String title(String path, Kit kit) {
        return plugin.getConfig().getString(path, "%kit%").replace("%kit%", kit.getName());
    }

    private ItemStack kitIcon(Player player, Kit kit) {
        List<String> lore = new ArrayList<>();
        lore.add("&8&m------------------------");
        lore.add("&#C77DFFItemów: &f" + kit.getItems().size());
        lore.add("&#C77DFFCooldown: &f" + (kit.getCooldown() == 0 ? "brak" : Text.time(kit.getCooldown())));
        long left = plugin.cooldowns().remaining(player, kit);
        if (!player.hasPermission(kit.permission())) {
            lore.add("&#FF70C0✖ Brak dostępu");
        } else if (left > 0) {
            lore.add("&#FF70C0⌛ Dostępny za: &f" + Text.time(left));
        } else {
            lore.add("&#E0AAFF✔ Gotowy do odbioru");
        }
        lore.add("");
        lore.add("&#9D4EDDLPM &8» &fodbierz");
        lore.add("&#FF70C0PPM &8» &fpodgląd");

        ItemStack icon = kit.getIcon();
        icon.setAmount(1);
        decorate(icon, "&#C77DFF&lKit " + kit.getName(), lore);
        return icon;
    }

    private static ItemStack pane(int slot) {
        // szachownica po (wiersz + kolumna), żeby boki też były naprzemienne
        boolean purple = (slot / 9 + slot % 9) % 2 == 0;
        return button(purple ? Material.PURPLE_STAINED_GLASS_PANE : Material.MAGENTA_STAINED_GLASS_PANE, "&0 ");
    }

    private static ItemStack button(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        decorate(item, name, Arrays.asList(lore));
        return item;
    }

    private static void decorate(ItemStack item, String name, List<String> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.setDisplayName(Text.color(name));
        meta.setLore(lore.stream().map(Text::color).toList());
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
    }

    private static ItemStack[] clone(ItemStack[] source) {
        ItemStack[] copy = new ItemStack[source.length];
        for (int i = 0; i < source.length; i++) {
            if (source[i] != null) copy[i] = source[i].clone();
        }
        return copy;
    }
}
