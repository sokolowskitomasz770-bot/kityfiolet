package pl.purplekits;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** Holder rozpoznaje nasze GUI pewniej niż porównywanie tytułów. */
public class Menu implements InventoryHolder {
    public enum Type { MAIN, PREVIEW, EDIT }

    private final Type type;
    private final String kit;
    private Inventory inventory;
    /** Kopia ekwipunku admina z chwili otwarcia edytora. */
    ItemStack[] snapshot;

    public Menu(Type type, String kit) {
        this.type = type;
        this.kit = kit;
    }

    public Type type() { return type; }
    public String kit() { return kit; }
    void setInventory(Inventory inventory) { this.inventory = inventory; }

    @Override
    public Inventory getInventory() { return inventory; }
}
