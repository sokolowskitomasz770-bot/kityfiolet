package pl.purplekits;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class PurpleKits extends JavaPlugin {
    private KitManager kits;
    private CooldownManager cooldowns;
    private GuiManager gui;
    private KitService service;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        kits = new KitManager(this);
        cooldowns = new CooldownManager(this);
        gui = new GuiManager(this);
        service = new KitService(this);
        kits.load();
        cooldowns.load();

        Objects.requireNonNull(getCommand("kit")).setExecutor(new KitCommand(this));
        AdminKitCommand admin = new AdminKitCommand(this);
        Objects.requireNonNull(getCommand("akit")).setExecutor(admin);
        Objects.requireNonNull(getCommand("akit")).setTabCompleter(admin);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        // odświeża licznik cooldownu w otwartym menu co sekundę
        getServer().getScheduler().runTaskTimer(this, gui::refreshMainMenus, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (gui != null) gui.closeAll();
    }

    public void reload() {
        gui.closeAll();
        reloadConfig();
        kits.load();
        cooldowns.load();
    }

    public void message(CommandSender to, String key, String... placeholders) {
        String text = getConfig().getString("messages." + key, key);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        send(to, text);
    }

    public void send(CommandSender to, String text) {
        to.sendMessage(Text.color(getConfig().getString("messages.prefix", "") + text));
    }

    public KitManager kits() { return kits; }
    public CooldownManager cooldowns() { return cooldowns; }
    public GuiManager gui() { return gui; }
    public KitService service() { return service; }
}
