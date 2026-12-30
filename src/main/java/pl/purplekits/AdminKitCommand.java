package pl.purplekits;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;

public class AdminKitCommand implements TabExecutor {
    private static final List<String> SUBS =
            List.of("create", "delete", "edit", "setcooldown", "setslot", "seticon", "reload");

    private final PurpleKits plugin;

    public AdminKitCommand(PurpleKits plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("purplekits.admin")) return true;
        if (args.length == 0) return usage(sender);
        String sub = args[0].toLowerCase(Locale.ROOT);

        if (sub.equals("reload")) {
            plugin.reload();
            return reply(sender, plugin.kits().isWritable() && plugin.cooldowns().isWritable()
                    ? "&#C77DFFPrzeładowano PurpleKits."
                    : "&#FF70C0Błąd w pliku YAML, sprawdź konsolę.");
        }
        if (!SUBS.contains(sub) || args.length < 2) return usage(sender);
        if (!plugin.kits().isWritable()) {
            return reply(sender, "&#FF70C0kits.yml jest uszkodzony. Popraw go i użyj /akit reload.");
        }

        String name = args[1].toLowerCase(Locale.ROOT);
        if (sub.equals("create")) {
            if (!KitManager.isValidName(name)) return reply(sender, "&#FF70C0Nazwa: a-z, 0-9, _ i - (max 32).");
            if (plugin.kits().get(name) != null) return reply(sender, "&#FF70C0Taki kit już istnieje.");
            if (plugin.kits().create(name) == null) return reply(sender, "&#FF70C0Menu jest pełne (53 kity).");
            return reply(sender, "&#C77DFFUtworzono kit &f" + name + "&#C77DFF. Dodaj itemy: &f/akit edit " + name);
        }

        Kit kit = plugin.kits().get(name);
        if (kit == null) return reply(sender, "&#FF70C0Nie ma takiego kitu.");

        switch (sub) {
            case "delete" -> {
                plugin.gui().closeAll();
                plugin.kits().delete(kit);
                plugin.cooldowns().removeKit(kit.getName());
                return reply(sender, "&#C77DFFUsunięto kit &f" + name + "&#C77DFF.");
            }
            case "edit" -> {
                if (!(sender instanceof Player player)) return playersOnly(sender);
                plugin.gui().openEditor(player, kit);
            }
            case "seticon" -> {
                if (!(sender instanceof Player player)) return playersOnly(sender);
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand.getType().isAir()) return reply(sender, "&#FF70C0Weź przedmiot do ręki.");
                kit.setIcon(hand);
                plugin.kits().save();
                return reply(sender, "&#C77DFFUstawiono ikonę kitu &f" + name + "&#C77DFF.");
            }
            case "setcooldown" -> {
                Integer seconds = number(args);
                if (seconds == null || seconds < 0) return reply(sender, "&#FF70C0Użycie: /akit setcooldown <nazwa> <sekundy>");
                kit.setCooldown(seconds);
                plugin.kits().save();
                return reply(sender, "&#C77DFFCooldown kitu &f" + name + "&#C77DFF: &f" + Text.time(seconds));
            }
            case "setslot" -> {
                Integer slot = number(args);
                if (slot == null || !KitManager.isValidSlot(slot)) {
                    return reply(sender, "&#FF70C0Slot: 0-53, oprócz 49 (przycisk zamknięcia).");
                }
                Kit other = plugin.kits().bySlot(slot);
                if (other != null && other != kit) {
                    return reply(sender, "&#FF70C0Slot zajmuje kit &f" + other.getName() + "&#FF70C0.");
                }
                kit.setSlot(slot);
                plugin.kits().save();
                return reply(sender, "&#C77DFFPrzeniesiono kit na slot &f" + slot + "&#C77DFF.");
            }
            default -> { return usage(sender); }
        }
        return true;
    }

    private Integer number(String[] args) {
        if (args.length < 3) return null;
        try {
            return Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean playersOnly(CommandSender sender) {
        plugin.message(sender, "players-only");
        return true;
    }

    private boolean usage(CommandSender sender) {
        return reply(sender, "&f/akit <create|delete|edit|seticon> <nazwa>&#C77DFF, "
                + "&f/akit <setcooldown|setslot> <nazwa> <liczba>&#C77DFF, &f/akit reload");
    }

    private boolean reply(CommandSender sender, String text) {
        plugin.send(sender, text);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("purplekits.admin")) return List.of();
        if (args.length == 1) return filter(SUBS, args[0]);
        if (args.length == 2 && !args[0].equalsIgnoreCase("create") && !args[0].equalsIgnoreCase("reload")) {
            return filter(plugin.kits().all().stream().map(Kit::getName).toList(), args[1]);
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream().filter(o -> o.startsWith(prefix.toLowerCase(Locale.ROOT))).toList();
    }
}
