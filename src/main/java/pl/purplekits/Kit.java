package pl.purplekits;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.TreeMap;

public class Kit {
    private final String name;
    private int slot;
    private long cooldown;
    private ItemStack icon = new ItemStack(Material.CHEST);
    /** Klucz: slot w edytorze (0-44). */
    private final Map<Integer, ItemStack> items = new TreeMap<>();

    public Kit(String name, int slot) {
        this.name = name;
        this.slot = slot;
    }

    public String getName() { return name; }
    public String permission() { return "purplekits.kit." + name; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public long getCooldown() { return cooldown; }
    public void setCooldown(long cooldown) { this.cooldown = Math.max(0, cooldown); }
    public ItemStack getIcon() { return icon.clone(); }
    public void setIcon(ItemStack icon) { this.icon = icon.clone(); }
    public Map<Integer, ItemStack> getItems() { return items; }
}
